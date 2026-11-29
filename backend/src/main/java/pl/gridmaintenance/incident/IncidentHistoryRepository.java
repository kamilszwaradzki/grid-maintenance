package pl.gridmaintenance.incident;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface IncidentHistoryRepository extends JpaRepository<IncidentHistoryEntry, UUID> {

    @EntityGraph(attributePaths = {"actor", "assignee"})
    List<IncidentHistoryEntry> findByIncidentIdOrderByOccurredAtAsc(UUID incidentId);
}
