package pl.gridmaintenance.system;

import org.junit.jupiter.api.Test;
import pl.gridmaintenance.IntegrationTest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OpenApiIntegrationTest extends IntegrationTest {

    @Test
    void publishesOpenApiDocumentWithAllResources() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Grid Maintenance API"))
                .andExpect(jsonPath("$.paths['/api/sites']").exists())
                .andExpect(jsonPath("$.paths['/api/assets']").exists())
                .andExpect(jsonPath("$.paths['/api/incidents/{id}/status'].patch").exists());
    }

    @Test
    void servesSwaggerUi() throws Exception {
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }
}
