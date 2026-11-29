package pl.gridmaintenance.system;

import org.junit.jupiter.api.Test;
import pl.gridmaintenance.IntegrationTest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SystemInfoIntegrationTest extends IntegrationTest {

    @Test
    void returnsSystemInfoWithCurrentSchemaVersion() throws Exception {
        mvc.perform(get("/api/system/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("grid-maintenance"))
                .andExpect(jsonPath("$.schemaVersion").value("3"));
    }

    @Test
    void healthEndpointIsUp() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
