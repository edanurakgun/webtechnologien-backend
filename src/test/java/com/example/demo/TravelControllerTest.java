package com.example.demo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
}
