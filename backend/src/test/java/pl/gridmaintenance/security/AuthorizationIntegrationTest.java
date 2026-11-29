package pl.gridmaintenance.security;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import pl.gridmaintenance.IntegrationTest;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pl.gridmaintenance.TestData.createSite;
import static pl.gridmaintenance.TestData.siteJson;

class AuthorizationIntegrationTest extends IntegrationTest {

    @Test
    void everyRoleCanReadMasterData() throws Exception {
        createSite(mvc, "GPZ-KRK-01");

        mvc.perform(get("/api/sites").with(as(technician)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    @Test
    void technicianCannotChangeMasterData() throws Exception {
        mvc.perform(post("/api/sites").with(as(technician)).contentType(MediaType.APPLICATION_JSON).content(siteJson("GPZ-KRK-01")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("You do not have permission to perform this action."));
    }

    @Test
    void managerCanCreateButNotDeleteSites() throws Exception {
        String id = mvc.perform(post("/api/sites").with(as(manager)).contentType(MediaType.APPLICATION_JSON).content(siteJson("GPZ-KRK-01")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString().replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");

        mvc.perform(delete("/api/sites/{id}", id).with(as(manager))).andExpect(status().isForbidden());
        mvc.perform(delete("/api/sites/{id}", id).with(as(admin))).andExpect(status().isNoContent());
    }

    @Test
    void managerSeesUsersButOnlyAdminManagesThem() throws Exception {
        mvc.perform(get("/api/users").with(as(technician))).andExpect(status().isForbidden());
        mvc.perform(get("/api/users").param("role", "TECHNICIAN").with(as(manager)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        String newUser = """
                {"email": "new@test.local", "fullName": "New Tech", "role": "TECHNICIAN", "password": "long-enough-password"}
                """;
        mvc.perform(post("/api/users").with(as(manager)).contentType(MediaType.APPLICATION_JSON).content(newUser))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/users").with(as(admin)).contentType(MediaType.APPLICATION_JSON).content(newUser))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("new@test.local"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void rejectsWeakPasswordAndDuplicateEmail() throws Exception {
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "x@test.local", "fullName": "X", "role": "TECHNICIAN", "password": "short"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("password"));
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "TECH@test.local", "fullName": "Copy", "role": "TECHNICIAN", "password": "long-enough-password"}
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors[0].field").value("email"));
    }

    @Test
    void adminCannotLockThemselvesOut() throws Exception {
        mvc.perform(put("/api/users/{id}", admin.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\": \"Ada Admin\", \"role\": \"ADMIN\", \"enabled\": false, \"version\": %d}"
                                .formatted(admin.getVersion())))
                .andExpect(status().isConflict());
    }
}
