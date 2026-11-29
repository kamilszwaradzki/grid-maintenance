package pl.gridmaintenance.site;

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
@Tag(name = "Sites", description = "Stations and other grid sites")
@RequestMapping("/api/sites")
class SiteController {

    private final SiteService service;

    SiteController(SiteService service) {
        this.service = service;
    }

    @GetMapping
    PageResponse<SiteResponse> search(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return PageResponse.of(service.search(q, page, size), SiteResponse::from);
    }

    @GetMapping("/{id}")
    SiteResponse get(@PathVariable UUID id) {
        return SiteResponse.from(service.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    ResponseEntity<SiteResponse> create(@Valid @RequestBody SiteRequest request) {
        Site site = service.create(request);
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(site.getId()).toUri();
        return ResponseEntity.created(location).body(SiteResponse.from(site));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    SiteResponse update(
            @PathVariable UUID id,
            @Validated({Default.class, OnUpdate.class}) @RequestBody SiteRequest request) {
        return SiteResponse.from(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
