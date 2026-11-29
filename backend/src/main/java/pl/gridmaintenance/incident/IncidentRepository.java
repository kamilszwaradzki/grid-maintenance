package pl.gridmaintenance.incident;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface IncidentRepository extends JpaRepository<Incident, UUID>, JpaSpecificationExecutor<Incident> {

    @Override
    @EntityGraph(attributePaths = {"asset", "asset.site", "reportedBy", "assignee"})
    Page<Incident> findAll(Specification<Incident> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"asset", "asset.site", "reportedBy", "assignee"})
    Optional<Incident> findById(UUID id);
}
