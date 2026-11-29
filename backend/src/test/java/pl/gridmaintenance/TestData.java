package pl.gridmaintenance;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public final class TestData {

    private static final ObjectMapper JSON = new ObjectMapper();

    private TestData() {
    }

    public static String siteJson(String code) {
        return """
                {"code": "%s", "name": "GPZ %s", "type": "MAIN_SUBSTATION", "voltageKv": 110, "address": "Kraków"}
                """.formatted(code, code);
    }

    public static String assetJson(String siteId, String serialNumber) {
        return """
                {"siteId": "%s", "serialNumber": "%s", "name": "Transformator T1",
                 "type": "TRANSFORMER", "status": "IN_SERVICE", "manufacturer": "ABB", "installedOn": "2020-05-01"}
                """.formatted(siteId, serialNumber);
    }

    public static String incidentJson(String assetId, String title) {
        return """
                {"assetId": "%s", "title": "%s", "description": "Trip on overcurrent protection",
                 "severity": "HIGH", "occurredAt": "2026-11-20T08:15:00Z"}
                """.formatted(assetId, title);
    }

    public static JsonNode createIncident(MockMvc mvc, String assetId, String title) throws Exception {
        return postJson(mvc, "/api/incidents", incidentJson(assetId, title));
    }

    public static JsonNode createSite(MockMvc mvc, String code) throws Exception {
        return postJson(mvc, "/api/sites", siteJson(code));
    }

    public static JsonNode createAsset(MockMvc mvc, String siteId, String serialNumber) throws Exception {
        return postJson(mvc, "/api/assets", assetJson(siteId, serialNumber));
    }

    private static JsonNode postJson(MockMvc mvc, String url, String body) throws Exception {
        String response = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JSON.readTree(response);
    }
}
