package pl.gridmaintenance.site;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.gridmaintenance.common.error.ConflictException;
import pl.gridmaintenance.common.error.NotFoundException;

import java.util.UUID;

@Service
@Transactional
public class SiteService {

    private static final Sort DEFAULT_SORT = Sort.by("code");

    private final SiteRepository sites;

    SiteService(SiteRepository sites) {
        this.sites = sites;
    }

    @Transactional(readOnly = true)
    public Page<Site> search(String query, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, DEFAULT_SORT);
        if (query == null || query.isBlank()) {
            return sites.findAll(pageRequest);
        }
        String q = query.strip();
        return sites.findByCodeContainingIgnoreCaseOrNameContainingIgnoreCase(q, q, pageRequest);
    }

    @Transactional(readOnly = true)
    public Site get(UUID id) {
        return sites.findById(id).orElseThrow(() -> new NotFoundException("Site", id));
    }

    public Site create(SiteRequest request) {
        String code = request.code().strip();
        if (sites.existsByCode(code)) {
            throw duplicateCode(code);
        }
        return sites.save(new Site(
                code, request.name().strip(), request.type(), request.voltageKv(), blankToNull(request.address())));
    }

    public Site update(UUID id, SiteRequest request) {
        Site site = get(id);
        if (site.getVersion() != request.version()) {
            throw ConflictException.staleVersion();
        }
        String code = request.code().strip();
        if (sites.existsByCodeAndIdNot(code, id)) {
            throw duplicateCode(code);
        }
        site.update(code, request.name().strip(), request.type(), request.voltageKv(), blankToNull(request.address()));
        // flush now, so the response carries the incremented version
        return sites.saveAndFlush(site);
    }

    public void delete(UUID id) {
        Site site = get(id);
        if (sites.hasAssets(id)) {
            throw new ConflictException("Site %s still has assets. Remove or move them first.".formatted(site.getCode()));
        }
        sites.delete(site);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    private static ConflictException duplicateCode(String code) {
        return ConflictException.duplicate("code", "Site with code %s already exists".formatted(code));
    }
}
