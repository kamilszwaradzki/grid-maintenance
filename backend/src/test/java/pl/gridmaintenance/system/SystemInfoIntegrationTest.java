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
                .andExpect(jsonPath("$.schemaVersion").value("4"));
    }

    @Test
    void systemInfoIsPublic() throws Exception {
        anonymousMvc.perform(get("/api/system/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.demo").value(false));
    }

    @Test
    void healthEndpointIsPublicAndUp() throws Exception {
        anonymousMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
