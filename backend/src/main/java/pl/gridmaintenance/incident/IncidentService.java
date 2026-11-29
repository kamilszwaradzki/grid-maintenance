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
import pl.gridmaintenance.user.User;
import pl.gridmaintenance.user.UserRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class IncidentService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "occurredAt").and(Sort.by("id"));

    private final IncidentRepository incidents;
    private final IncidentHistoryRepository history;
    private final AssetRepository assets;
    private final UserRepository users;
    private final Clock clock;

    IncidentService(IncidentRepository incidents, IncidentHistoryRepository history, AssetRepository assets,
                    UserRepository users, Clock clock) {
        this.incidents = incidents;
        this.history = history;
        this.assets = assets;
        this.users = users;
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

    @Transactional(readOnly = true)
    public List<IncidentHistoryEntry> history(UUID id) {
        get(id);
        return history.findByIncidentIdOrderByOccurredAtAsc(id);
    }

    public Incident create(IncidentRequest request, User reporter) {
        Asset asset = assets.findById(request.assetId())
                .orElseThrow(() -> new InvalidReferenceException("assetId", "Asset", request.assetId()));
        return persist(new Incident(
                asset, reporter, request.title().strip(), blankToNull(request.description()),
                request.severity(), request.occurredAt(), now()));
    }

    public Incident update(UUID id, IncidentRequest request, User actor) {
        Incident incident = getWithVersion(id, request.version());
        if (!incident.getAsset().getId().equals(request.assetId())) {
            throw new ConflictException("An incident cannot be moved to another asset. Report a new incident instead.");
        }
        incident.updateDetails(actor, request.title().strip(), blankToNull(request.description()),
                request.severity(), request.occurredAt(), now());
        return persist(incident);
    }

    public Incident assign(UUID id, AssignIncidentRequest request, User actor) {
        Incident incident = getWithVersion(id, request.version());
        User assignee = users.findById(request.assigneeId())
                .orElseThrow(() -> new InvalidReferenceException("assigneeId", "User", request.assigneeId()));
        incident.assign(assignee, actor, now());
        return persist(incident);
    }

    public Incident perform(UUID id, IncidentActionRequest request, User actor) {
        Incident incident = getWithVersion(id, request.version());
        incident.perform(request.action(), actor, blankToNull(request.comment()), now());
        return persist(incident);
    }

    // flush so the response carries the incremented version
    private Incident persist(Incident incident) {
        Incident saved = incidents.saveAndFlush(incident);
        history.saveAll(saved.takePendingHistory());
        return saved;
    }

    private Incident getWithVersion(UUID id, long expectedVersion) {
        Incident incident = get(id);
        if (incident.getVersion() != expectedVersion) {
            throw ConflictException.staleVersion();
        }
        return incident;
    }

    private Instant now() {
        return Instant.now(clock);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
