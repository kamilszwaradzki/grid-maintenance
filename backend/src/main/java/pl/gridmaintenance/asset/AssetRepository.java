package pl.gridmaintenance.asset;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface AssetRepository extends JpaRepository<Asset, UUID> {

    @Override
    @EntityGraph(attributePaths = "site")
    Page<Asset> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "site")
    Page<Asset> findBySiteId(UUID siteId, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "site")
    Optional<Asset> findById(UUID id);

    boolean existsBySerialNumber(String serialNumber);

    boolean existsBySerialNumberAndIdNot(String serialNumber, UUID id);

    @Query("select count(i) > 0 from Incident i where i.asset.id = :assetId")
    boolean hasIncidents(UUID assetId);
}
