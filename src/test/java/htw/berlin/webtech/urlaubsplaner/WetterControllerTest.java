package htw.berlin.webtech.urlaubsplaner;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class WetterControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Ersetzt die externe API, damit der Test ohne Internet funktioniert
    @MockitoBean
    private OpenMeteoClient client;

    @Test
    @DisplayName("should return the weather as JSON")
    void testWetterRoute() throws Exception {
        doReturn(Optional.of(new OpenMeteoClient.Ort("Wien", 48.2, 16.37))).when(client).findeOrt("Wien");
        doReturn(new OpenMeteoClient.Aktuell(4.5, 0)).when(client).aktuellesWetter(48.2, 16.37);

        mockMvc.perform(get("/wetter").param("ort", "Wien"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ort").value("Wien"))
                .andExpect(jsonPath("$.temperatur").value(4.5))
                .andExpect(jsonPath("$.beschreibung").value("klar"));
    }

    @Test
    @DisplayName("should return 404 if the place does not exist")
    void testWetterUnknownPlace() throws Exception {
        doReturn(Optional.empty()).when(client).findeOrt("Xyzabc");

        mockMvc.perform(get("/wetter").param("ort", "Xyzabc"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("should return 400 if no place is given")
    void testWetterWithoutPlace() throws Exception {
        mockMvc.perform(get("/wetter"))
                .andExpect(status().isBadRequest());
    }
}