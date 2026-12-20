package com.example.demo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

    private void saveTravelling(String ziel, String owner, boolean oeffentlich) {
        Travelling travelling = new Travelling(ziel, "01.10.2026", "15.10.2026", false, owner);
        travelling.setOeffentlich(oeffentlich);
        repository.save(travelling);
    }
}
