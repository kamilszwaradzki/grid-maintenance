package pl.gridmaintenance.bootstrap;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app")
record BootstrapProperties(Bootstrap bootstrap, Demo demo) {

    record Bootstrap(String adminEmail, String adminPassword) {

        boolean configured() {
            return adminEmail != null && !adminEmail.isBlank() && adminPassword != null && !adminPassword.isBlank();
        }
    }

    record Demo(boolean enabled) {
    }
}
