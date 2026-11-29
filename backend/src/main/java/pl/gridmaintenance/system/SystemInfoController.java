package pl.gridmaintenance.system;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system")
class SystemInfoController {

    private final Flyway flyway;
    private final String version;
    private final boolean demo;

    SystemInfoController(Flyway flyway, @Value("${app.version:dev}") String version,
                         @Value("${app.demo.enabled:false}") boolean demo) {
        this.flyway = flyway;
        this.version = version;
        this.demo = demo;
    }

    @GetMapping("/info")
    SystemInfo info() {
        MigrationInfo current = flyway.info().current();
        String schemaVersion = current != null ? current.getVersion().getVersion() : null;
        return new SystemInfo("grid-maintenance", version, schemaVersion, demo);
    }

    record SystemInfo(String name, String version, String schemaVersion, boolean demo) {
    }
}
