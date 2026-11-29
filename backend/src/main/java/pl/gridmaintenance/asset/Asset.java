package pl.gridmaintenance.asset;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import pl.gridmaintenance.site.Site;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "asset")
public class Asset {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "site_id", nullable = false)
    private Site site;

    @Column(name = "serial_number", nullable = false, unique = true, length = 64)
    private String serialNumber;

    @Column(nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AssetType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AssetStatus status;

    @Column(length = 100)
    private String manufacturer;

    @Column(name = "installed_on")
    private LocalDate installedOn;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(nullable = false)
    private long version;

    protected Asset() {
    }

    public Asset(Site site, String serialNumber, String name, AssetType type, AssetStatus status,
                  String manufacturer, LocalDate installedOn) {
        update(site, serialNumber, name, type, status, manufacturer, installedOn);
    }

    public void update(Site site, String serialNumber, String name, AssetType type, AssetStatus status,
                       String manufacturer, LocalDate installedOn) {
        this.site = site;
        this.serialNumber = serialNumber;
        this.name = name;
        this.type = type;
        this.status = status;
        this.manufacturer = manufacturer;
        this.installedOn = installedOn;
    }

    public UUID getId() {
        return id;
    }

    public Site getSite() {
        return site;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public String getName() {
        return name;
    }

    public AssetType getType() {
        return type;
    }

    public AssetStatus getStatus() {
        return status;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public LocalDate getInstalledOn() {
        return installedOn;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public long getVersion() {
        return version;
    }
}
