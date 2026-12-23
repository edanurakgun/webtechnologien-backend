package htw.berlin.webtech.urlaubsplaner;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TravelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TravelRepository repository;

    @Test
    @DisplayName("should answer with a status message")
    void testIndexRoute() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string("Urlaubsplaner-Backend ist bereit"));
    }

    @Test
    @DisplayName("should return a travelling by its id")
    void testGetRoute() throws Exception {
        Travelling berlin = repository.save(new Travelling("Berlin", "01.10.2026", "15.10.2026", true, "Eda"));

        mockMvc.perform(get("/travellings/" + berlin.getId()).param("owner", "Eda"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ziel").value("Berlin"));
    }

    @Test
    @DisplayName("should return 404 for a private travelling of someone else")
    void testGetPrivateTravellingOfOthers() throws Exception {
        Travelling oslo = repository.save(new Travelling("Oslo", "01.10.2026", "15.10.2026", false, "Ali"));

        mockMvc.perform(get("/travellings/" + oslo.getId()).param("owner", "Eda"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("should return 404 if the travelling to read does not exist")
    void testGetUnknownTravelling() throws Exception {
        mockMvc.perform(get("/travellings/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("should return 400 if the id is not a number")
    void testGetWithInvalidId() throws Exception {
        mockMvc.perform(get("/travellings/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("should delete only the travelling with the given id")
    void testDeleteRoute() throws Exception {
        Travelling t1 = repository.save(new Travelling("Berlin", "01.10.2026", "15.10.2026", true, "Eda"));
        Travelling t2 = repository.save(new Travelling("Paris", "22.10.2026", "25.10.2026", false, "Eda"));

        mockMvc.perform(delete("/travellings/" + t1.getId()))
                .andExpect(status().isNoContent());

        assertFalse(repository.existsById(t1.getId()));
        assertTrue(repository.existsById(t2.getId()));
    }

    @Test
    @DisplayName("should return 404 if the travelling does not exist")
    void testDeleteUnknownTravelling() throws Exception {
        mockMvc.perform(delete("/travellings/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("should return own and public travellings, but no private ones of others")
    void testGetAllRoute() throws Exception {
        saveTravelling("Wien", "Lina", false);
        saveTravelling("Rom", "Ali", true);
        saveTravelling("Oslo", "Ali", false);

        mockMvc.perform(get("/travellings").param("owner", "Lina"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].ziel", containsInAnyOrder("Wien", "Rom")));
    }

    @Test
    @DisplayName("should save a travelling as private if oeffentlich is missing")
    void testPostIsPrivateByDefault() throws Exception {
        String body = """
                {"ziel": "Prag", "startDatum": "01.02.2027", "endDatum": "05.02.2027", "status": false, "owner": "Mia"}
                """;

        mockMvc.perform(post("/travellings").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.oeffentlich").value(false));
    }

    @Test
    @DisplayName("should save owner and owner name")
    void testPostKeepsOwnerName() throws Exception {
        String body = """
                {"ziel": "Prag", "startDatum": "01.02.2027", "endDatum": "05.02.2027", "status": false,
                 "owner": "mia@example.com", "ownerName": "Mia Muster"}
                """;

        mockMvc.perform(post("/travellings").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.owner").value("mia@example.com"))
                .andExpect(jsonPath("$.ownerName").value("Mia Muster"));
    }

    @Test
    @DisplayName("should save all fields of a travelling")
    void testPostSavesAllFields() throws Exception {
        String body = """
                {"ziel": "Prag", "startDatum": "01.02.2027", "endDatum": "05.02.2027", "status": true,
                 "owner": "mia@example.com", "ownerName": "Mia Muster", "oeffentlich": true}
                """;

        String saved = mockMvc.perform(post("/travellings").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(saved, "$.id");

        // Noch einmal lesen: Nur so ist sicher, dass die Werte wirklich in der Datenbank stehen
        ResultActions result = mockMvc.perform(get("/travellings/" + id));
        // Wieder löschen, weil die öffentliche Reise sonst in anderen Tests auftaucht
        repository.deleteById((long) id);

        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.ziel").value("Prag"))
                .andExpect(jsonPath("$.startDatum").value("01.02.2027"))
                .andExpect(jsonPath("$.endDatum").value("05.02.2027"))
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.oeffentlich").value(true));
    }
    @Test
    @DisplayName("should update a travelling")
    void testPutRoute() throws Exception {
        Travelling alt = repository.save(new Travelling("Instanbul", "01.10.2026", "15.10.2026", false, "Eda"));
        String body = """
                {"ziel": "Istanbul", "startDatum": "02.10.2026", "endDatum": "16.10.2026", "status": true}
                """;

        mockMvc.perform(put("/travellings/" + alt.getId()).param("owner", "Eda")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ziel").value("Istanbul"))
                .andExpect(jsonPath("$.owner").value("Eda"));
    }

    @Test
    @DisplayName("should return 400 if the end is before the start")
    void testPostWithInvalidDates() throws Exception {
        String body = """
                {"ziel": "Prag", "startDatum": "05.02.2027", "endDatum": "01.02.2027", "status": false, "owner": "Mia"}
                """;

        mockMvc.perform(post("/travellings").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }
    private void saveTravelling(String ziel, String owner, boolean oeffentlich) {
        Travelling travelling = new Travelling(ziel, "01.10.2026", "15.10.2026", false, owner);
        travelling.setOeffentlich(oeffentlich);
        repository.save(travelling);
    }
    @Test
    @DisplayName("should save the rating of a travelling")
    void testBewertungRoute() throws Exception {
        Travelling rom = repository.save(new Travelling("Rom", "01.10.2026", "15.10.2026", true, "Eda"));
        String body = """
                {"essen": 5, "sehenswuerdigkeiten": 4, "preisLeistung": 3, "unterkunft": 4, "atmosphaere": 5}
                """;

        mockMvc.perform(put("/travellings/" + rom.getId() + "/bewertung").param("owner", "Eda")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());

        // Neu laden, um zu prüfen, dass die Sterne wirklich in der Datenbank stehen
        mockMvc.perform(get("/travellings/" + rom.getId()).param("owner", "Eda"))
                .andExpect(jsonPath("$.bewertung.essen").value(5))
                .andExpect(jsonPath("$.bewertung.preisLeistung").value(3));
    }
}
