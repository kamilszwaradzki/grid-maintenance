package pl.gridmaintenance.asset;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.gridmaintenance.common.error.ConflictException;
import pl.gridmaintenance.common.error.InvalidReferenceException;
import pl.gridmaintenance.common.error.NotFoundException;
import pl.gridmaintenance.site.Site;
import pl.gridmaintenance.site.SiteRepository;

import java.util.UUID;

@Service
@Transactional
public class AssetService {

    private static final Sort DEFAULT_SORT = Sort.by("serialNumber");

    private final AssetRepository assets;
    private final SiteRepository sites;

    AssetService(AssetRepository assets, SiteRepository sites) {
        this.assets = assets;
        this.sites = sites;
    }

    @Transactional(readOnly = true)
    public Page<Asset> search(UUID siteId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, DEFAULT_SORT);
        return siteId == null
                ? assets.findAll(pageRequest)
                : assets.findBySiteId(siteId, pageRequest);
    }

    @Transactional(readOnly = true)
    public Asset get(UUID id) {
        return assets.findById(id).orElseThrow(() -> new NotFoundException("Asset", id));
    }

    public Asset create(AssetRequest request) {
        String serialNumber = request.serialNumber().strip();
        if (assets.existsBySerialNumber(serialNumber)) {
            throw duplicateSerialNumber(serialNumber);
        }
        return assets.save(new Asset(
                site(request.siteId()), serialNumber, request.name().strip(), request.type(),
                request.status(), blankToNull(request.manufacturer()), request.installedOn()));
    }

    public Asset update(UUID id, AssetRequest request) {
        Asset asset = get(id);
        if (asset.getVersion() != request.version()) {
            throw ConflictException.staleVersion();
        }
        String serialNumber = request.serialNumber().strip();
        if (assets.existsBySerialNumberAndIdNot(serialNumber, id)) {
            throw duplicateSerialNumber(serialNumber);
        }
        asset.update(site(request.siteId()), serialNumber, request.name().strip(), request.type(),
                request.status(), blankToNull(request.manufacturer()), request.installedOn());
        // flush now, so the response carries the incremented version
        return assets.saveAndFlush(asset);
    }

    public void delete(UUID id) {
        Asset asset = get(id);
        if (assets.hasIncidents(id)) {
            throw new ConflictException("Asset %s has incident history and cannot be deleted. Mark it as DECOMMISSIONED instead."
                    .formatted(asset.getSerialNumber()));
        }
        assets.delete(asset);
    }

    private Site site(UUID siteId) {
        return sites.findById(siteId)
                .orElseThrow(() -> new InvalidReferenceException("siteId", "Site", siteId));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    private static ConflictException duplicateSerialNumber(String serialNumber) {
        return ConflictException.duplicate("serialNumber",
                "Asset with serial number %s already exists".formatted(serialNumber));
    }
}
