package pl.gridmaintenance;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import pl.gridmaintenance.user.Role;
import pl.gridmaintenance.user.User;
import pl.gridmaintenance.user.UserService;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

// One shared configuration, so Spring reuses a single context and PostgreSQL container for all tests.
@SpringBootTest(properties = "app.auth.jwt-secret=integration-test-secret-integration-test-secret")
@Import(TestcontainersConfiguration.class)
public abstract class IntegrationTest {

    protected static final String PASSWORD = "correct-horse-battery";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    protected UserService userService;

    /** Authenticated as {@link #admin} unless a request says otherwise with {@code .with(as(user))}. */
    protected MockMvc mvc;
    protected MockMvc anonymousMvc;

    protected User admin;
    protected User manager;
    protected User technician;
    protected User otherTechnician;

    @BeforeEach
    void setUpDatabaseAndUsers() {
        jdbc.execute("truncate table incident_history, incident, asset, site, app_user");
        admin = userService.create("admin@test.local", "Ada Admin", Role.ADMIN, PASSWORD);
        manager = userService.create("manager@test.local", "Max Manager", Role.MANAGER, PASSWORD);
        technician = userService.create("tech@test.local", "Tia Tech", Role.TECHNICIAN, PASSWORD);
        otherTechnician = userService.create("tech2@test.local", "Teo Tech", Role.TECHNICIAN, PASSWORD);

        mvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .defaultRequest(get("/").with(as(admin)))
                .build();
        anonymousMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    protected static RequestPostProcessor as(User user) {
        return jwt()
                .jwt(token -> token.subject(user.getId().toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
    }
}
