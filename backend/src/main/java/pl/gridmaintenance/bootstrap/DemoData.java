package pl.gridmaintenance.bootstrap;

import org.springframework.stereotype.Component;
import pl.gridmaintenance.asset.Asset;
import pl.gridmaintenance.asset.AssetRepository;
import pl.gridmaintenance.asset.AssetStatus;
import pl.gridmaintenance.asset.AssetType;
import pl.gridmaintenance.incident.Incident;
import pl.gridmaintenance.incident.IncidentAction;
import pl.gridmaintenance.incident.IncidentHistoryRepository;
import pl.gridmaintenance.incident.IncidentRepository;
import pl.gridmaintenance.incident.IncidentSeverity;
import pl.gridmaintenance.site.Site;
import pl.gridmaintenance.site.SiteRepository;
import pl.gridmaintenance.site.SiteType;
import pl.gridmaintenance.user.Role;
import pl.gridmaintenance.user.User;
import pl.gridmaintenance.user.UserService;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
class DemoData {

    static final String PASSWORD = "demo-password-2026";

    private final UserService userService;
    private final SiteRepository sites;
    private final AssetRepository assets;
    private final IncidentRepository incidents;
    private final IncidentHistoryRepository history;
    private final Clock clock;
    private final List<Incident> created = new ArrayList<>();

    DemoData(UserService userService, SiteRepository sites, AssetRepository assets, IncidentRepository incidents,
             IncidentHistoryRepository history, Clock clock) {
        this.userService = userService;
        this.sites = sites;
        this.assets = assets;
        this.incidents = incidents;
        this.history = history;
        this.clock = clock;
    }

    void load() {
        userService.create("admin@demo.local", "Alicja Admin", Role.ADMIN, PASSWORD);
        User manager = userService.create("kierownik@demo.local", "Marek Kierownik", Role.MANAGER, PASSWORD);
        User technician = userService.create("technik@demo.local", "Tomasz Technik", Role.TECHNICIAN, PASSWORD);
        userService.create("technik2@demo.local", "Paula Technik", Role.TECHNICIAN, PASSWORD);

        Site krakow = sites.save(new Site("GPZ-KRK-01", "GPZ Kraków Wschód", SiteType.MAIN_SUBSTATION, 110, "ul. Energetyków 1, Kraków"));
        Site nowaHuta = sites.save(new Site("ST-KRK-114", "Stacja Nowa Huta 114", SiteType.SUBSTATION, 15, "os. Zielone 14, Kraków"));
        Site wieliczka = sites.save(new Site("RS-WLC-02", "Rozdzielnia Wieliczka", SiteType.SWITCHING_STATION, 15, null));

        Asset t1 = asset(krakow, "TR-110-0001", "Transformator T1 110/15 kV", AssetType.TRANSFORMER, "Hitachi Energy");
        Asset w5 = asset(krakow, "WY-110-0005", "Wyłącznik W5 pole liniowe", AssetType.CIRCUIT_BREAKER, "Siemens Energy");
        Asset relay = asset(krakow, "PZ-0042", "Zabezpieczenie odległościowe L-1", AssetType.PROTECTION_RELAY, "ABB");
        Asset t114 = asset(nowaHuta, "TR-15-0114", "Transformator 15/0,4 kV 630 kVA", AssetType.TRANSFORMER, "Elhand");
        asset(nowaHuta, "LC-0114-01", "Licznik bilansujący", AssetType.METER, "Apator");
        Asset q2 = asset(wieliczka, "OD-15-0207", "Odłącznik Q2", AssetType.DISCONNECTOR, "ZPUE");

        Instant now = Instant.now(clock);
        incident(t114, technician, "Przegrzewanie transformatora, alarm temperatury oleju",
                IncidentSeverity.HIGH, now.minus(Duration.ofHours(3)));
        incident(q2, manager, "Odłącznik Q2 nie domyka styków", IncidentSeverity.MEDIUM, now.minus(Duration.ofDays(1)))
                .assign(technician, manager, now.minus(Duration.ofHours(20)));
        Incident inProgress = incident(w5, manager, "Wyłącznik W5 nie załącza zdalnie", IncidentSeverity.CRITICAL,
                now.minus(Duration.ofDays(2)));
        inProgress.assign(technician, manager, now.minus(Duration.ofDays(2)).plus(Duration.ofMinutes(20)));
        inProgress.perform(IncidentAction.START, technician, null, now.minus(Duration.ofDays(2)).plus(Duration.ofHours(1)));
        Incident closed = incident(relay, technician, "Fałszywe zadziałanie zabezpieczenia", IncidentSeverity.LOW,
                now.minus(Duration.ofDays(6)));
        closed.perform(IncidentAction.START, technician, null, now.minus(Duration.ofDays(6)).plus(Duration.ofHours(2)));
        closed.perform(IncidentAction.RESOLVE, technician, "Skorygowano nastawy strefy 1 po analizie rejestratora.",
                now.minus(Duration.ofDays(5)));
        closed.perform(IncidentAction.CLOSE, manager, null, now.minus(Duration.ofDays(4)));
        incident(t1, technician, "Hałas wentylatorów chłodzenia", IncidentSeverity.LOW, now.minus(Duration.ofDays(8)))
                .perform(IncidentAction.REJECT, manager, "Duplikat zgłoszenia z przeglądu okresowego.", now.minus(Duration.ofDays(7)));

        created.forEach(incident -> history.saveAll(incident.takePendingHistory()));

    }

    private Asset asset(Site site, String serialNumber, String name, AssetType type, String manufacturer) {
        return assets.save(new Asset(site, serialNumber, name, type, AssetStatus.IN_SERVICE, manufacturer,
                LocalDate.of(2018, 6, 1)));
    }

    private Incident incident(Asset asset, User reporter, String title, IncidentSeverity severity, Instant occurredAt) {
        Incident incident = incidents.save(new Incident(asset, reporter, title, null, severity, occurredAt, occurredAt));
        created.add(incident);
        return incident;
    }
}
