package htw.berlin.webtech.urlaubsplaner;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;

@SpringBootTest
public class WetterServiceTest {

    @Autowired
    private WetterService service;

    // Ersetzt die externe API: Der Test legt fest, was Open-Meteo "zurückgibt"
    @MockitoBean
    private OpenMeteoClient client;

    @Test
    @DisplayName("should return the weather for a known place")
    void testGetWetter() {
        doReturn(Optional.of(new OpenMeteoClient.Ort("Wien", 48.2, 16.37))).when(client).findeOrt("Wien");
        doReturn(new OpenMeteoClient.Aktuell(4.5, 3)).when(client).aktuellesWetter(48.2, 16.37);

        Wetter wetter = service.getWetter("Wien");

        assertEquals("Wien", wetter.ort());
        assertEquals(4.5, wetter.temperatur());
        assertEquals("bewölkt", wetter.beschreibung());
    }

    @Test
    @DisplayName("should throw 404 if the place does not exist")
    void testGetWetterUnknown() {
        doReturn(Optional.empty()).when(client).findeOrt("Xyzabc");

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> service.getWetter("Xyzabc"));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    @DisplayName("should translate weather codes into text")
    void testBeschreibung() {
        assertEquals("klar", WetterService.beschreibung(0));
        assertEquals("Regen", WetterService.beschreibung(61));
        assertEquals("Schnee", WetterService.beschreibung(73));
        assertEquals("Gewitter", WetterService.beschreibung(95));
    }
}