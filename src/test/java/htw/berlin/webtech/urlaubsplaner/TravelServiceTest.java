package htw.berlin.webtech.urlaubsplaner;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@SpringBootTest
public class TravelServiceTest {

    @Autowired
    private TravelService service;

    // Ersetzt die Datenbank: Der Test legt fest, was das Repository zurückgibt
    @MockitoBean
    private TravelRepository repository;

    private Travelling travelling(String ziel, String owner, boolean oeffentlich) {
        Travelling travelling = new Travelling(ziel, "01.10.2026", "15.10.2026", false, owner);
        travelling.setOeffentlich(oeffentlich);
        return travelling;
    }

    @Test
    @DisplayName("should find a travelling by its id")
    void testGet() {
        var t1 = travelling("Berlin", "eda@example.com", false);
        var t2 = travelling("Rom", "yuliya@example.com", true);
        doReturn(Optional.of(t1)).when(repository).findById(42L);
        doReturn(Optional.of(t2)).when(repository).findById(43L);

        Travelling actual = service.get(42L);

        assertEquals("Berlin", actual.getZiel());
    }

    @Test
    @DisplayName("should throw 404 if the travelling does not exist")
    void testGetUnknown() {
        doReturn(Optional.empty()).when(repository).findById(99L);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> service.get(99L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    @DisplayName("should return own and public travellings, but no private ones of others")
    void testGetAllVisibleFor() {
        doReturn(List.of(
                travelling("Berlin", "eda@example.com", false),
                travelling("Rom", "yuliya@example.com", true),
                travelling("Oslo", "yuliya@example.com", false))).when(repository).findAll();

        List<String> ziele = service.getAllVisibleFor("eda@example.com").stream().map(Travelling::getZiel).toList();

        assertEquals(List.of("Berlin", "Rom"), ziele);
    }

    @Test
    @DisplayName("should return travellings without owner only if the owner is empty")
    void testGetAllVisibleForWithoutOwner() {
        doReturn(List.of(travelling("Berlin", null, false))).when(repository).findAll();

        assertEquals(1, service.getAllVisibleFor("").size());
        assertEquals(0, service.getAllVisibleFor("eda@example.com").size());
    }

    @Test
    @DisplayName("should save a travelling via the repository")
    void testSave() {
        var t1 = travelling("Berlin", "eda@example.com", false);
        doReturn(t1).when(repository).save(t1);

        assertSame(t1, service.save(t1));
    }

    @Test
    @DisplayName("should delete only existing travellings")
    void testDelete() {
        doReturn(true).when(repository).existsById(1L);
        doReturn(false).when(repository).existsById(2L);

        assertTrue(service.delete(1L));
        assertFalse(service.delete(2L));

        verify(repository).deleteById(1L);
        verify(repository, never()).deleteById(2L);
    }
    @Test
    @DisplayName("should return a single travelling only if it is own or public")
    void testGetVisibleFor() {
        doReturn(Optional.of(travelling("Berlin", "eda@example.com", false))).when(repository).findById(1L);
        doReturn(Optional.of(travelling("Rom", "yuliya@example.com", true))).when(repository).findById(2L);
        doReturn(Optional.of(travelling("Oslo", "yuliya@example.com", false))).when(repository).findById(3L);

        assertEquals("Berlin", service.getVisibleFor(1L, "eda@example.com").getZiel());
        assertEquals("Rom", service.getVisibleFor(2L, "eda@example.com").getZiel());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.getVisibleFor(3L, "eda@example.com"));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
    @Test
    @DisplayName("should update an own travelling, but keep its owner")
    void testUpdate() {
        var alt = travelling("Instanbul", "eda@example.com", false);
        doReturn(Optional.of(alt)).when(repository).findById(1L);
        doReturn(alt).when(repository).save(alt);
        var neu = new Travelling("Istanbul", "02.10.2026", "16.10.2026", true, "fremd@example.com");
        neu.setOeffentlich(true);

        Travelling actual = service.update(1L, "eda@example.com", neu);

        assertEquals("Istanbul", actual.getZiel());
        assertEquals("02.10.2026", actual.getStartDatum());
        assertEquals("16.10.2026", actual.getEndDatum());
        assertTrue(actual.isStatus());
        assertTrue(actual.isOeffentlich());
        assertEquals("eda@example.com", actual.getOwner());
    }

    @Test
    @DisplayName("should not update a public travelling of someone else")
    void testUpdateOfOthers() {
        var rom = travelling("Rom", "yuliya@example.com", true);
        doReturn(Optional.of(rom)).when(repository).findById(2L);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.update(2L, "eda@example.com", travelling("Oslo", "eda@example.com", true)));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(repository, never()).save(rom);
    }

    @Test
    @DisplayName("should reject invalid travellings with 400")
    void testValidation() {
        var ungueltige = List.of(
                new Travelling(" ", "01.10.2026", "15.10.2026", false, "Eda"),
                new Travelling("Berlin", "bald", "15.10.2026", false, "Eda"),
                new Travelling("Berlin", "31.02.2026", "15.10.2026", false, "Eda"),
                new Travelling("Berlin", "01.10.2026", null, false, "Eda"),
                new Travelling("Berlin", "15.10.2026", "01.10.2026", false, "Eda"));

        for (Travelling travelling : ungueltige) {
            ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                    () -> service.save(travelling));
            assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        }
    }
    @Test
    @DisplayName("should rate an own finished travelling")
    void testBewerten() {
        var rom = new Travelling("Rom", "01.10.2026", "15.10.2026", true, "eda@example.com");
        var bewertung = new Bewertung(5, 4, 3, 4, 5);
        doReturn(Optional.of(rom)).when(repository).findById(1L);
        doReturn(rom).when(repository).save(rom);

        assertEquals(bewertung, service.bewerten(1L, "eda@example.com", bewertung).getBewertung());
    }

    @Test
    @DisplayName("should reject ratings of planned or foreign travellings and invalid stars")
    void testBewertenRejected() {
        var erledigt = new Travelling("Rom", "01.10.2026", "15.10.2026", true, "eda@example.com");
        var fremd = new Travelling("Paris", "01.10.2026", "15.10.2026", true, "yuliya@example.com");
        fremd.setOeffentlich(true);
        doReturn(Optional.of(erledigt)).when(repository).findById(1L);
        doReturn(Optional.of(travelling("Berlin", "eda@example.com", false))).when(repository).findById(2L);
        doReturn(Optional.of(fremd)).when(repository).findById(3L);
        var gueltig = new Bewertung(5, 4, 3, 4, 5);

        assertEquals(HttpStatus.BAD_REQUEST, fehlerBeimBewerten(1L, new Bewertung(6, 4, 3, 4, 5)));
        assertEquals(HttpStatus.BAD_REQUEST, fehlerBeimBewerten(1L, new Bewertung(5, null, 3, 4, 5)));
        assertEquals(HttpStatus.BAD_REQUEST, fehlerBeimBewerten(2L, gueltig));
        assertEquals(HttpStatus.FORBIDDEN, fehlerBeimBewerten(3L, gueltig));
    }

    private Object fehlerBeimBewerten(Long id, Bewertung bewertung) {
        return assertThrows(ResponseStatusException.class,
                () -> service.bewerten(id, "eda@example.com", bewertung)).getStatusCode();
    }
}
