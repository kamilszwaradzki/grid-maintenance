package pl.gridmaintenance.incident;

import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record IncidentFilter(UUID siteId, UUID assetId, UUID assigneeId, IncidentStatus status,
                             IncidentSeverity severity) {

    Specification<Incident> toSpecification() {
        List<Specification<Incident>> specs = new ArrayList<>();
        if (siteId != null) {
            specs.add((root, query, cb) -> cb.equal(root.get("asset").get("site").get("id"), siteId));
        }
        if (assetId != null) {
            specs.add((root, query, cb) -> cb.equal(root.get("asset").get("id"), assetId));
        }
        if (assigneeId != null) {
            specs.add((root, query, cb) -> cb.equal(root.get("assignee").get("id"), assigneeId));
        }
        if (status != null) {
            specs.add((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (severity != null) {
            specs.add((root, query, cb) -> cb.equal(root.get("severity"), severity));
        }
        return Specification.allOf(specs);
    }
}
