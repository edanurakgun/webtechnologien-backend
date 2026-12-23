package htw.berlin.webtech.urlaubsplaner;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Prüft die CORS-Freigaben: Welche Webseiten dürfen unser Backend im Browser benutzen?
@SpringBootTest
@AutoConfigureMockMvc
class WebConfigTest {

    @Autowired
    private MockMvc mockMvc;

    // Mit so einer Anfrage fragt der Browser vorher nach, ob die Webseite (origin) das darf
    private ResultActions askForPermission(String origin, String method) throws Exception {
        return mockMvc.perform(options("/travellings")
                .header("Origin", origin)
                .header("Access-Control-Request-Method", method));
    }

    @Test
    @DisplayName("should allow requests from our frontends")
    void testOurFrontends() throws Exception {
        List<String> frontends = List.of(
                "http://localhost:5173",
                "https://webtechnologien-frontend-561z.onrender.com",
                "https://webtechnologien-frontend.onrender.com");

        for (String frontend : frontends) {
            askForPermission(frontend, "GET")
                    .andExpect(status().isOk())
                    .andExpect(header().string("Access-Control-Allow-Origin", frontend));
        }
    }

    @Test
    @DisplayName("should allow GET, POST, PUT and DELETE")
    void testAllowedMethods() throws Exception {
        for (String method : List.of("GET", "POST", "PUT", "DELETE")) {
            askForPermission("http://localhost:5173", method)
                    .andExpect(status().isOk());
        }
    }

    @Test
    @DisplayName("should reject requests from other websites")
    void testOtherWebsite() throws Exception {
        askForPermission("https://andere-seite.example.com", "GET")
                .andExpect(status().isForbidden());
    }
}
