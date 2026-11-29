package pl.gridmaintenance.incident;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import pl.gridmaintenance.IntegrationTest;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pl.gridmaintenance.TestData.createAsset;
import static pl.gridmaintenance.TestData.createIncident;
import static pl.gridmaintenance.TestData.createSite;
import static pl.gridmaintenance.TestData.incidentJson;

class IncidentApiIntegrationTest extends IntegrationTest {

    private String siteId;
    private String assetId;

    @BeforeEach
    void createAssetAtSite() throws Exception {
        siteId = createSite(mvc, "GPZ-KRK-01").get("id").asText();
        assetId = createAsset(mvc, siteId, "SN-001").get("id").asText();
    }

    @Test
    void reportsIncidentAsOpenWithAssetAndSite() throws Exception {
        mvc.perform(post("/api/incidents").contentType(MediaType.APPLICATION_JSON).content(incidentJson(assetId, "T1 tripped")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.asset.serialNumber").value("SN-001"))
                .andExpect(jsonPath("$.site.code").value("GPZ-KRK-01"))
                .andExpect(jsonPath("$.allowedTransitions", containsInAnyOrder("IN_PROGRESS", "CLOSED")))
                .andExpect(jsonPath("$.resolvedAt").value(nullValue()));
    }

    @Test
    void rejectsIncidentInTheFuture() throws Exception {
        String body = incidentJson(assetId, "Future").replace("2026-11-20T08:15:00Z", "2999-01-01T00:00:00Z");

        mvc.perform(post("/api/incidents").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("occurredAt"));
    }

    @Test
    void rejectsUnknownAssetWith422() throws Exception {
        mvc.perform(post("/api/incidents").contentType(MediaType.APPLICATION_JSON)
                        .content(incidentJson("8f14e45f-ceea-467f-a0e8-3f1d7b2b9c10", "Ghost")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errors[0].field").value("assetId"));
    }

    @Test
    void walksThroughTheLifecycle() throws Exception {
        String id = createIncident(mvc, assetId, "T1 tripped").get("id").asText();

        changeStatus(id, "IN_PROGRESS", 0).andExpect(status().isOk());
        changeStatus(id, "RESOLVED", 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resolvedAt").isNotEmpty());
        changeStatus(id, "IN_PROGRESS", 2)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resolvedAt").value(nullValue()));
        changeStatus(id, "RESOLVED", 3).andExpect(status().isOk());
        changeStatus(id, "CLOSED", 4)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.allowedTransitions", hasSize(0)));
    }

    @Test
    void rejectsTransitionOutsideTheLifecycle() throws Exception {
        String id = createIncident(mvc, assetId, "T1 tripped").get("id").asText();

        changeStatus(id, "RESOLVED", 0)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Cannot change incident status from OPEN to RESOLVED."));
    }

    @Test
    void rejectsStatusChangeWithStaleVersion() throws Exception {
        String id = createIncident(mvc, assetId, "T1 tripped").get("id").asText();
        changeStatus(id, "IN_PROGRESS", 0).andExpect(status().isOk());

        changeStatus(id, "RESOLVED", 0).andExpect(status().isConflict());
    }

    @Test
    void editsDetailsButNotOnceClosed() throws Exception {
        JsonNode incident = createIncident(mvc, assetId, "T1 tripped");
        String id = incident.get("id").asText();

        mvc.perform(put("/api/incidents/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(withVersion(incidentJson(assetId, "T1 tripped twice"), 0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("T1 tripped twice"));

        changeStatus(id, "CLOSED", 1).andExpect(status().isOk());

        mvc.perform(put("/api/incidents/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(withVersion(incidentJson(assetId, "Too late"), 2)))
                .andExpect(status().isConflict());
    }

    @Test
    void refusesToMoveIncidentToAnotherAsset() throws Exception {
        String otherAsset = createAsset(mvc, siteId, "SN-002").get("id").asText();
        String id = createIncident(mvc, assetId, "T1 tripped").get("id").asText();

        mvc.perform(put("/api/incidents/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(withVersion(incidentJson(otherAsset, "T1 tripped"), 0)))
                .andExpect(status().isConflict());
    }

    @Test
    void filtersBySiteStatusAndSeverity() throws Exception {
        String otherSite = createSite(mvc, "GPZ-WAW-01").get("id").asText();
        String otherAsset = createAsset(mvc, otherSite, "SN-100").get("id").asText();
        String inProgress = createIncident(mvc, assetId, "A").get("id").asText();
        createIncident(mvc, assetId, "B");
        createIncident(mvc, otherAsset, "C");
        changeStatus(inProgress, "IN_PROGRESS", 0).andExpect(status().isOk());

        mvc.perform(get("/api/incidents").param("siteId", siteId))
                .andExpect(jsonPath("$.totalElements").value(2));
        mvc.perform(get("/api/incidents").param("siteId", siteId).param("status", "OPEN"))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title").value("B"));
        mvc.perform(get("/api/incidents").param("severity", "LOW"))
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void rejectsUnknownStatusFilter() throws Exception {
        mvc.perform(get("/api/incidents").param("status", "ON_FIRE"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void hasNoDeleteEndpoint() throws Exception {
        String id = createIncident(mvc, assetId, "T1 tripped").get("id").asText();

        mvc.perform(delete("/api/incidents/{id}", id)).andExpect(status().isMethodNotAllowed());
    }

    @Test
    void assetWithIncidentHistoryCannotBeDeleted() throws Exception {
        createIncident(mvc, assetId, "T1 tripped");

        mvc.perform(delete("/api/assets/{id}", assetId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Asset SN-001 has incident history and cannot be deleted. Mark it as DECOMMISSIONED instead."));
    }

    private ResultActions changeStatus(String id, String status, long version) throws Exception {
        return mvc.perform(patch("/api/incidents/{id}/status", id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\": \"%s\", \"version\": %d}".formatted(status, version)));
    }

    private static String withVersion(String json, long version) {
        return json.strip().replaceFirst("}$", ", \"version\": " + version + "}");
    }
}
