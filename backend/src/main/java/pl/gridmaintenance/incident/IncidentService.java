package pl.gridmaintenance.incident;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.gridmaintenance.asset.Asset;
import pl.gridmaintenance.asset.AssetRepository;
import pl.gridmaintenance.common.error.ConflictException;
import pl.gridmaintenance.common.error.InvalidReferenceException;
import pl.gridmaintenance.common.error.NotFoundException;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Service
@Transactional
public class IncidentService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "occurredAt").and(Sort.by("id"));

    private final IncidentRepository incidents;
    private final AssetRepository assets;
    private final Clock clock;

    IncidentService(IncidentRepository incidents, AssetRepository assets, Clock clock) {
        this.incidents = incidents;
        this.assets = assets;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Page<Incident> search(IncidentFilter filter, int page, int size) {
        return incidents.findAll(filter.toSpecification(), PageRequest.of(page, size, NEWEST_FIRST));
    }

    @Transactional(readOnly = true)
    public Incident get(UUID id) {
        return incidents.findById(id).orElseThrow(() -> new NotFoundException("Incident", id));
    }

    public Incident create(IncidentRequest request) {
        Asset asset = assets.findById(request.assetId())
                .orElseThrow(() -> new InvalidReferenceException("assetId", "Asset", request.assetId()));
        return incidents.save(new Incident(
                asset, request.title().strip(), blankToNull(request.description()),
                request.severity(), request.occurredAt()));
    }

    public Incident update(UUID id, IncidentRequest request) {
        Incident incident = getWithVersion(id, request.version());
        if (!incident.getAsset().getId().equals(request.assetId())) {
            throw new ConflictException("An incident cannot be moved to another asset. Report a new incident instead.");
        }
        incident.updateDetails(request.title().strip(), blankToNull(request.description()),
                request.severity(), request.occurredAt());
        return incidents.saveAndFlush(incident);
    }

    public Incident changeStatus(UUID id, IncidentStatusChange change) {
        Incident incident = getWithVersion(id, change.version());
        incident.changeStatus(change.status(), Instant.now(clock));
        return incidents.saveAndFlush(incident);
    }

    private Incident getWithVersion(UUID id, long expectedVersion) {
        Incident incident = get(id);
        if (incident.getVersion() != expectedVersion) {
            throw ConflictException.staleVersion();
        }
        return incident;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
