package pl.gridmaintenance.asset;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.groups.Default;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.gridmaintenance.common.api.PageResponse;
import pl.gridmaintenance.common.validation.OnUpdate;

import java.util.UUID;

@RestController
@Tag(name = "Assets", description = "Equipment installed at sites")
@RequestMapping("/api/assets")
class AssetController {

    private final AssetService service;

    AssetController(AssetService service) {
        this.service = service;
    }

    @GetMapping
    PageResponse<AssetResponse> search(
            @RequestParam(required = false) UUID siteId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) AssetStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        var filter = new AssetFilter(siteId, q, status);
        return PageResponse.of(service.search(filter, page, size), AssetResponse::from);
    }

    @GetMapping("/{id}")
    AssetResponse get(@PathVariable UUID id) {
        return AssetResponse.from(service.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    ResponseEntity<AssetResponse> create(@Valid @RequestBody AssetRequest request) {
        Asset asset = service.create(request);
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(asset.getId()).toUri();
        return ResponseEntity.created(location).body(AssetResponse.from(asset));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    AssetResponse update(
            @PathVariable UUID id,
            @Validated({Default.class, OnUpdate.class}) @RequestBody AssetRequest request) {
        return AssetResponse.from(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
