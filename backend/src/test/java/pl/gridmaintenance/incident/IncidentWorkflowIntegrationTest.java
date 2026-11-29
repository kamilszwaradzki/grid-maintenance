package pl.gridmaintenance.incident;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import pl.gridmaintenance.IntegrationTest;
import pl.gridmaintenance.user.User;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pl.gridmaintenance.TestData.createAsset;
import static pl.gridmaintenance.TestData.createSite;
import static pl.gridmaintenance.TestData.incidentJson;

class IncidentWorkflowIntegrationTest extends IntegrationTest {

    private static final ObjectMapper JSON = new ObjectMapper();

    private String siteId;
    private String assetId;

    @BeforeEach
    void createAssetAtSite() throws Exception {
        siteId = createSite(mvc, "GPZ-KRK-01").get("id").asText();
        assetId = createAsset(mvc, siteId, "SN-001").get("id").asText();
    }

    @Test
    void reportsIncidentAsOpenWithReporterAndFirstHistoryEntry() throws Exception {
        String id = report(technician, "T1 tripped")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.reportedBy.fullName").value("Tia Tech"))
                .andExpect(jsonPath("$.assignee").value(nullValue()))
                .andExpect(jsonPath("$.site.code").value("GPZ-KRK-01"))
                .andExpect(jsonPath("$.availableActions[*].action", contains("START")))
                .andExpect(jsonPath("$.canEdit").value(true))
                .andExpect(jsonPath("$.canAssign").value(false))
                .andReturn().getResponse().getContentAsString().replaceAll(".*?\"id\":\"([^\"]+)\".*", "$1");

        mvc.perform(get("/api/incidents/{id}/history", id))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].action").value("REPORTED"))
                .andExpect(jsonPath("$[0].fromStatus").value(nullValue()))
                .andExpect(jsonPath("$[0].toStatus").value("OPEN"))
                .andExpect(jsonPath("$[0].actor.fullName").value("Tia Tech"));
    }

    @Test
    void walksTheHappyPathAndRecordsEveryStep() throws Exception {
        String id = reportedId(manager);

        assign(id, technician, manager).andExpect(status().isOk())
                .andExpect(jsonPath("$.assignee.fullName").value("Tia Tech"));
        act(id, "START", null, technician).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        act(id, "RESOLVE", "Replaced the fuse", technician).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.resolvedAt").isNotEmpty());
        act(id, "CLOSE", null, manager).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"))
                .andExpect(jsonPath("$.availableActions", empty()))
                .andExpect(jsonPath("$.canEdit").value(false));

        mvc.perform(get("/api/incidents/{id}/history", id))
                .andExpect(jsonPath("$[*].action", contains("REPORTED", "ASSIGNED", "START", "RESOLVE", "CLOSE")))
                .andExpect(jsonPath("$[*].toStatus", contains("OPEN", "OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED")))
                .andExpect(jsonPath("$[1].actor.fullName").value("Max Manager"))
                .andExpect(jsonPath("$[1].assignee.fullName").value("Tia Tech"))
                .andExpect(jsonPath("$[3].comment").value("Replaced the fuse"))
                .andExpect(jsonPath("$[4].actor.fullName").value("Max Manager"));
    }

    @Test
    void technicianTakesAnUnassignedIncidentByStartingIt() throws Exception {
        String id = reportedId(manager);

        act(id, "START", null, otherTechnician)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignee.fullName").value("Teo Tech"));
    }

    @Test
    void onlyTheAssigneeMovesAnAssignedIncident() throws Exception {
        String id = reportedId(manager);
        assign(id, technician, manager).andExpect(status().isOk());

        act(id, "START", null, otherTechnician)
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("You are not allowed to START this incident."));
        act(id, "START", null, technician).andExpect(status().isOk());
        act(id, "RESOLVE", "done", otherTechnician).andExpect(status().isForbidden());
        act(id, "RESOLVE", "done", manager).andExpect(status().isForbidden());
    }

    @Test
    void managersDoNotStartWork() throws Exception {
        act(reportedId(manager), "START", null, manager).andExpect(status().isForbidden());
    }

    @Test
    void techniciansCannotCloseOrReject() throws Exception {
        String id = reportedId(technician);

        act(id, "REJECT", "not mine", technician).andExpect(status().isForbidden());
    }

    @Test
    void illegalTransitionIsAConflictNotAPermissionError() throws Exception {
        act(reportedId(manager), "CLOSE", null, manager)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Cannot CLOSE an incident that is OPEN."));
    }

    @Test
    void resolveReopenAndRejectRequireAComment() throws Exception {
        String id = reportedId(manager);
        act(id, "REJECT", "  ", manager)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("comment"));

        act(id, "START", null, technician).andExpect(status().isOk());
        act(id, "RESOLVE", null, technician).andExpect(status().isBadRequest());
    }

    @Test
    void reopeningClearsTheResolutionTime() throws Exception {
        String id = reportedId(manager);
        act(id, "START", null, technician);
        act(id, "RESOLVE", "Tightened the terminal", technician);

        act(id, "REOPEN", "Fault came back after an hour", manager)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.resolvedAt").value(nullValue()))
                .andExpect(jsonPath("$.assignee.fullName").value("Tia Tech"));
    }

    @Test
    void rejectedIncidentIsClosedAndReadOnly() throws Exception {
        String id = reportedId(technician);
        act(id, "REJECT", "Duplicate of yesterday's report", manager)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));

        mvc.perform(put("/api/incidents/{id}", id).with(as(manager)).contentType(MediaType.APPLICATION_JSON)
                        .content(withVersion(incidentJson(assetId, "Too late"), version(id))))
                .andExpect(status().isConflict());
    }

    @Test
    void assignsOnlyActiveTechnicians() throws Exception {
        String id = reportedId(manager);

        assign(id, manager, manager)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("assigneeId"));
        mvc.perform(put("/api/incidents/{id}/assignee", id).with(as(manager)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"assigneeId\": \"%s\", \"version\": 0}".formatted(UUID.randomUUID())))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void techniciansCannotAssign() throws Exception {
        assign(reportedId(manager), technician, technician).andExpect(status().isForbidden());
    }

    @Test
    void rejectsActionOnStaleVersion() throws Exception {
        String id = reportedId(manager);
        assign(id, technician, manager).andExpect(status().isOk());

        mvc.perform(post("/api/incidents/{id}/actions", id).with(as(technician)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"action\": \"START\", \"version\": 0}"))
                .andExpect(status().isConflict());
    }

    @Test
    void reporterEditsOnlyWhileOpenAndOthersNever() throws Exception {
        String id = reportedId(technician);

        edit(id, "Edited by reporter", technician).andExpect(status().isOk());
        edit(id, "Edited by someone else", otherTechnician).andExpect(status().isForbidden());

        act(id, "START", null, technician);
        edit(id, "Edited after start", technician).andExpect(status().isForbidden());
        edit(id, "Edited by manager", manager).andExpect(status().isOk());

        mvc.perform(get("/api/incidents/{id}/history", id))
                .andExpect(jsonPath("$[*].action", contains("REPORTED", "UPDATED", "START", "UPDATED")));
    }

    @Test
    void availableActionsDependOnWhoAsks() throws Exception {
        String id = reportedId(manager);
        assign(id, technician, manager);

        mvc.perform(get("/api/incidents/{id}", id).with(as(technician)))
                .andExpect(jsonPath("$.availableActions[*].action", contains("START")));
        mvc.perform(get("/api/incidents/{id}", id).with(as(otherTechnician)))
                .andExpect(jsonPath("$.availableActions", empty()));
        mvc.perform(get("/api/incidents/{id}", id).with(as(manager)))
                .andExpect(jsonPath("$.availableActions[*].action", contains("REJECT")))
                .andExpect(jsonPath("$.availableActions[0].commentRequired").value(true))
                .andExpect(jsonPath("$.canAssign").value(true));
    }

    @Test
    void filtersByAssigneeSiteStatusAndSeverity() throws Exception {
        String otherSite = createSite(mvc, "GPZ-WAW-01").get("id").asText();
        String otherAsset = createAsset(mvc, otherSite, "SN-100").get("id").asText();
        String mine = reportedId(manager);
        reportedId(manager);
        report(manager, "C", otherAsset).andExpect(status().isCreated());
        assign(mine, technician, manager);

        mvc.perform(get("/api/incidents").param("assigneeId", technician.getId().toString()))
                .andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(get("/api/incidents").param("siteId", siteId))
                .andExpect(jsonPath("$.totalElements").value(2));
        mvc.perform(get("/api/incidents").param("siteId", otherSite).param("status", "OPEN"))
                .andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(get("/api/incidents").param("severity", "LOW"))
                .andExpect(jsonPath("$.totalElements").value(0));
        mvc.perform(get("/api/incidents").param("status", "ON_FIRE"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsIncidentInTheFutureAndUnknownAsset() throws Exception {
        mvc.perform(post("/api/incidents").contentType(MediaType.APPLICATION_JSON)
                        .content(incidentJson(assetId, "Future").replace("2026-11-20T08:15:00Z", "2999-01-01T00:00:00Z")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("occurredAt"));
        report(manager, "Ghost", UUID.randomUUID().toString())
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errors[0].field").value("assetId"));
    }

    @Test
    void refusesToMoveIncidentToAnotherAsset() throws Exception {
        String otherAsset = createAsset(mvc, siteId, "SN-002").get("id").asText();
        String id = reportedId(manager);

        mvc.perform(put("/api/incidents/{id}", id).with(as(manager)).contentType(MediaType.APPLICATION_JSON)
                        .content(withVersion(incidentJson(otherAsset, "T1 tripped"), version(id))))
                .andExpect(status().isConflict());
    }

    @Test
    void hasNoDeleteEndpoint() throws Exception {
        mvc.perform(delete("/api/incidents/{id}", reportedId(manager))).andExpect(status().isMethodNotAllowed());
    }

    @Test
    void assetWithIncidentHistoryCannotBeDeleted() throws Exception {
        reportedId(manager);

        mvc.perform(delete("/api/assets/{id}", assetId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Asset SN-001 has incident history and cannot be deleted. Mark it as DECOMMISSIONED instead."));
    }

    private ResultActions report(User user, String title) throws Exception {
        return report(user, title, assetId);
    }

    private ResultActions report(User user, String title, String asset) throws Exception {
        return mvc.perform(post("/api/incidents").with(as(user)).contentType(MediaType.APPLICATION_JSON)
                .content(incidentJson(asset, title)));
    }

    private String reportedId(User user) throws Exception {
        String body = report(user, "T1 tripped").andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JSON.readTree(body).get("id").asText();
    }

    private ResultActions act(String id, String action, String comment, User user) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("action", action);
        body.put("comment", comment);
        body.put("version", version(id));
        return mvc.perform(post("/api/incidents/{id}/actions", id).with(as(user)).contentType(MediaType.APPLICATION_JSON)
                .content(JSON.writeValueAsString(body)));
    }

    private ResultActions assign(String id, User assignee, User user) throws Exception {
        return mvc.perform(put("/api/incidents/{id}/assignee", id).with(as(user)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"assigneeId\": \"%s\", \"version\": %d}".formatted(assignee.getId(), version(id))));
    }

    private ResultActions edit(String id, String title, User user) throws Exception {
        return mvc.perform(put("/api/incidents/{id}", id).with(as(user)).contentType(MediaType.APPLICATION_JSON)
                .content(withVersion(incidentJson(assetId, title), version(id))));
    }

    private long version(String id) throws Exception {
        JsonNode incident = JSON.readTree(mvc.perform(get("/api/incidents/{id}", id)).andReturn().getResponse().getContentAsString());
        return incident.get("version").asLong();
    }

    private static String withVersion(String json, long version) {
        return json.strip().replaceFirst("}$", ", \"version\": " + version + "}");
    }
}
