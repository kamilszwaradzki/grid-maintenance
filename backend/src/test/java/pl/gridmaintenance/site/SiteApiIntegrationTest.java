package pl.gridmaintenance.site;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import pl.gridmaintenance.IntegrationTest;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pl.gridmaintenance.TestData.createAsset;
import static pl.gridmaintenance.TestData.createSite;
import static pl.gridmaintenance.TestData.siteJson;

class SiteApiIntegrationTest extends IntegrationTest {

    @Test
    void createsSiteAndReturnsLocation() throws Exception {
        mvc.perform(post("/api/sites").contentType(MediaType.APPLICATION_JSON).content(siteJson("GPZ-KRK-01")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/sites/[0-9a-f-]{36}")))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.code").value("GPZ-KRK-01"))
                .andExpect(jsonPath("$.version").value(0));
    }

    @Test
    void getsSiteById() throws Exception {
        String id = createSite(mvc, "GPZ-KRK-01").get("id").asText();

        mvc.perform(get("/api/sites/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("GPZ-KRK-01"))
                .andExpect(jsonPath("$.type").value("MAIN_SUBSTATION"));
    }

    @Test
    void searchesByCodeOrNameAndPages() throws Exception {
        createSite(mvc, "GPZ-KRK-01");
        createSite(mvc, "GPZ-KRK-02");
        createSite(mvc, "GPZ-WAW-01");

        mvc.perform(get("/api/sites").param("q", "krk").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].code").value("GPZ-KRK-01"))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void rejectsInvalidRequestWithFieldErrors() throws Exception {
        mvc.perform(post("/api/sites").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code": "lower case", "name": "", "type": "MAIN_SUBSTATION", "voltageKv": -5}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[*].field", containsInAnyOrder("code", "name", "voltageKv")));
    }

    @Test
    void rejectsPageSizeAboveLimit() throws Exception {
        mvc.perform(get("/api/sites").param("size", "1000"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void rejectsDuplicateCode() throws Exception {
        createSite(mvc, "GPZ-KRK-01");

        mvc.perform(post("/api/sites").contentType(MediaType.APPLICATION_JSON).content(siteJson("GPZ-KRK-01")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors[0].field").value("code"));
    }

    @Test
    void returns404ForUnknownSite() throws Exception {
        mvc.perform(get("/api/sites/{id}", "8f14e45f-ceea-467f-a0e8-3f1d7b2b9c10"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Site 8f14e45f-ceea-467f-a0e8-3f1d7b2b9c10 not found"));
    }

    @Test
    void returns400ForMalformedId() throws Exception {
        mvc.perform(get("/api/sites/{id}", "not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void updatesSiteAndIncrementsVersion() throws Exception {
        JsonNode site = createSite(mvc, "GPZ-KRK-01");

        mvc.perform(put("/api/sites/{id}", site.get("id").asText()).contentType(MediaType.APPLICATION_JSON)
                        .content(withVersion(siteJson("GPZ-KRK-99"), site.get("version").asLong())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("GPZ-KRK-99"))
                .andExpect(jsonPath("$.version").value(1));
    }

    @Test
    void rejectsUpdateWithStaleVersion() throws Exception {
        JsonNode site = createSite(mvc, "GPZ-KRK-01");
        String id = site.get("id").asText();
        mvc.perform(put("/api/sites/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(withVersion(siteJson("GPZ-KRK-02"), 0)))
                .andExpect(status().isOk());

        mvc.perform(put("/api/sites/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(withVersion(siteJson("GPZ-KRK-03"), 0)))
                .andExpect(status().isConflict());
    }

    @Test
    void requiresVersionOnUpdate() throws Exception {
        String id = createSite(mvc, "GPZ-KRK-01").get("id").asText();

        mvc.perform(put("/api/sites/{id}", id).contentType(MediaType.APPLICATION_JSON).content(siteJson("GPZ-KRK-01")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("version"));
    }

    @Test
    void deletesSiteWithoutAssets() throws Exception {
        String id = createSite(mvc, "GPZ-KRK-01").get("id").asText();

        mvc.perform(delete("/api/sites/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/sites/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void refusesToDeleteSiteWithAssets() throws Exception {
        String id = createSite(mvc, "GPZ-KRK-01").get("id").asText();
        createAsset(mvc, id, "SN-001");

        mvc.perform(delete("/api/sites/{id}", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Site GPZ-KRK-01 still has assets. Remove or move them first."));
    }

    private static String withVersion(String json, long version) {
        return json.strip().replaceFirst("}$", ", \"version\": " + version + "}");
    }
}
