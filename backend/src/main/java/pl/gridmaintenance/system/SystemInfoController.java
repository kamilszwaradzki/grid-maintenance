package pl.gridmaintenance.system;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Lightweight endpoint used by the frontend (and smoke tests) to confirm
 * the whole chain works: browser -> API -> database.
 */
@RestController
@RequestMapping("/api/system")
class SystemInfoController {

    private final Flyway flyway;
    private final String version;

    SystemInfoController(Flyway flyway, @Value("${app.version:dev}") String version) {
        this.flyway = flyway;
        this.version = version;
    }

    @GetMapping("/info")
    SystemInfo info() {
        MigrationInfo current = flyway.info().current();
        String schemaVersion = current != null ? current.getVersion().getVersion() : null;
        return new SystemInfo("grid-maintenance", version, schemaVersion);
    }

    record SystemInfo(String name, String version, String schemaVersion) {
    }
}
