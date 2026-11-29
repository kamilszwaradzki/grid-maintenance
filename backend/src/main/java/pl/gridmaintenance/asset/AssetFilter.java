package pl.gridmaintenance.asset;

import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public record AssetFilter(UUID siteId, String q, AssetStatus status) {

    Specification<Asset> toSpecification() {
        List<Specification<Asset>> specs = new ArrayList<>();
        if (siteId != null) {
            specs.add((root, query, cb) -> cb.equal(root.get("site").get("id"), siteId));
        }
        if (q != null && !q.isBlank()) {
            String pattern = "%" + escapeLike(q.strip().toLowerCase(Locale.ROOT)) + "%";
            specs.add((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("serialNumber")), pattern, '\\'),
                    cb.like(cb.lower(root.get("name")), pattern, '\\')));
        }
        if (status != null) {
            specs.add((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        return Specification.allOf(specs);
    }

    // without this, searching for "%" or "_" would match every asset
    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
