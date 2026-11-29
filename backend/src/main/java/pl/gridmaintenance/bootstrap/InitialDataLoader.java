package pl.gridmaintenance.bootstrap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pl.gridmaintenance.user.PasswordPolicy;
import pl.gridmaintenance.user.Role;
import pl.gridmaintenance.user.UserRepository;
import pl.gridmaintenance.user.UserService;

/** Creates the first admin on an empty database, and the demo data set when demo mode is on. */
@Component
@EnableConfigurationProperties(BootstrapProperties.class)
class InitialDataLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(InitialDataLoader.class);

    private final BootstrapProperties properties;
    private final UserRepository users;
    private final UserService userService;
    private final DemoData demoData;

    InitialDataLoader(BootstrapProperties properties, UserRepository users, UserService userService, DemoData demoData) {
        this.properties = properties;
        this.users = users;
        this.userService = userService;
        this.demoData = demoData;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.count() > 0) {
            return;
        }
        if (properties.demo().enabled()) {
            demoData.load();
            log.warn("Demo mode: created demo accounts with a publicly known password. Do not use with real data.");
        }
        var admin = properties.bootstrap();
        if (admin.configured()) {
            if (admin.adminPassword().length() < PasswordPolicy.MIN_LENGTH) {
                throw new IllegalStateException(
                        "BOOTSTRAP_ADMIN_PASSWORD must have at least %d characters".formatted(PasswordPolicy.MIN_LENGTH));
            }
            userService.create(admin.adminEmail(), "Administrator", Role.ADMIN, admin.adminPassword());
            log.info("Created the first admin account {}", admin.adminEmail());
        }
    }
}
