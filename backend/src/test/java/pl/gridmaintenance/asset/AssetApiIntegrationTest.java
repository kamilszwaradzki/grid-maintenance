package pl.gridmaintenance.asset;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import pl.gridmaintenance.IntegrationTest;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pl.gridmaintenance.TestData.createAsset;
import static pl.gridmaintenance.TestData.createSite;
import static pl.gridmaintenance.TestData.assetJson;

class AssetApiIntegrationTest extends IntegrationTest {

    @Test
    void createsAssetWithSiteSummary() throws Exception {
        String siteId = createSite(mvc, "GPZ-KRK-01").get("id").asText();

        mvc.perform(post("/api/assets").contentType(MediaType.APPLICATION_JSON).content(assetJson(siteId, "SN-001")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.serialNumber").value("SN-001"))
                .andExpect(jsonPath("$.site.id").value(siteId))
                .andExpect(jsonPath("$.site.code").value("GPZ-KRK-01"));
    }

    @Test
    void listsAssetsOfOneSite() throws Exception {
        String krakow = createSite(mvc, "GPZ-KRK-01").get("id").asText();
        String warsaw = createSite(mvc, "GPZ-WAW-01").get("id").asText();
        createAsset(mvc, krakow, "SN-001");
        createAsset(mvc, krakow, "SN-002");
        createAsset(mvc, warsaw, "SN-003");

        mvc.perform(get("/api/assets").param("siteId", krakow))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].serialNumber").value("SN-001"))
                .andExpect(jsonPath("$.content[0].site.code").value("GPZ-KRK-01"));
    }

    @Test
    void searchesBySerialNumberOrNameAndStatus() throws Exception {
        String siteId = createSite(mvc, "GPZ-KRK-01").get("id").asText();
        createAsset(mvc, siteId, "TR-001");
        createAsset(mvc, siteId, "SN-100_A");

        mvc.perform(get("/api/assets").param("q", "tr-0"))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].serialNumber").value("TR-001"));
        mvc.perform(get("/api/assets").param("q", "transformator"))
                .andExpect(jsonPath("$.totalElements").value(2));
        mvc.perform(get("/api/assets").param("status", "DECOMMISSIONED"))
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void treatsLikeWildcardsLiterally() throws Exception {
        String siteId = createSite(mvc, "GPZ-KRK-01").get("id").asText();
        createAsset(mvc, siteId, "TR-001");
        createAsset(mvc, siteId, "SN-100_A");

        mvc.perform(get("/api/assets").param("q", "%"))
                .andExpect(jsonPath("$.totalElements").value(0));
        mvc.perform(get("/api/assets").param("q", "_"))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].serialNumber").value("SN-100_A"));
    }

    @Test
    void rejectsUnknownSiteWith422() throws Exception {
        mvc.perform(post("/api/assets").contentType(MediaType.APPLICATION_JSON)
                        .content(assetJson("8f14e45f-ceea-467f-a0e8-3f1d7b2b9c10", "SN-001")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errors[0].field").value("siteId"));
    }

    @Test
    void rejectsDuplicateSerialNumber() throws Exception {
        String siteId = createSite(mvc, "GPZ-KRK-01").get("id").asText();
        createAsset(mvc, siteId, "SN-001");

        mvc.perform(post("/api/assets").contentType(MediaType.APPLICATION_JSON).content(assetJson(siteId, "SN-001")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors[0].field").value("serialNumber"));
    }

    @Test
    void rejectsUnknownEnumValue() throws Exception {
        String siteId = createSite(mvc, "GPZ-KRK-01").get("id").asText();

        mvc.perform(post("/api/assets").contentType(MediaType.APPLICATION_JSON)
                        .content(assetJson(siteId, "SN-001").replace("TRANSFORMER", "TOASTER")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void movesAssetToAnotherSite() throws Exception {
        String krakow = createSite(mvc, "GPZ-KRK-01").get("id").asText();
        String warsaw = createSite(mvc, "GPZ-WAW-01").get("id").asText();
        JsonNode asset = createAsset(mvc, krakow, "SN-001");

        String body = assetJson(warsaw, "SN-001").strip().replaceFirst("}$", ", \"version\": 0}");
        mvc.perform(put("/api/assets/{id}", asset.get("id").asText()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.site.code").value("GPZ-WAW-01"))
                .andExpect(jsonPath("$.version").value(1));
    }

    @Test
    void deletesAsset() throws Exception {
        String siteId = createSite(mvc, "GPZ-KRK-01").get("id").asText();
        String id = createAsset(mvc, siteId, "SN-001").get("id").asText();

        mvc.perform(delete("/api/assets/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/assets/{id}", id)).andExpect(status().isNotFound());
    }
}
