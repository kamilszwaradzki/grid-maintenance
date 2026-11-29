package pl.gridmaintenance.incident;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.groups.Default;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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

// No DELETE: incidents are history, so a wrong report is closed, not erased.
@RestController
@RequestMapping("/api/incidents")
@Tag(name = "Incidents", description = "Failure reports for assets")
class IncidentController {

    private final IncidentService service;

    IncidentController(IncidentService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List incidents, newest first, with optional filters")
    PageResponse<IncidentResponse> search(
            @RequestParam(required = false) UUID siteId,
            @RequestParam(required = false) UUID assetId,
            @RequestParam(required = false) IncidentStatus status,
            @RequestParam(required = false) IncidentSeverity severity,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        var filter = new IncidentFilter(siteId, assetId, status, severity);
        return PageResponse.of(service.search(filter, page, size), IncidentResponse::from);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one incident")
    IncidentResponse get(@PathVariable UUID id) {
        return IncidentResponse.from(service.get(id));
    }

    @PostMapping
    @Operation(summary = "Report an incident; it starts as OPEN")
    ResponseEntity<IncidentResponse> create(@Valid @RequestBody IncidentRequest request) {
        Incident incident = service.create(request);
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(incident.getId()).toUri();
        return ResponseEntity.created(location).body(IncidentResponse.from(incident));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Edit title, description, severity or time; not allowed once CLOSED")
    IncidentResponse update(
            @PathVariable UUID id,
            @Validated({Default.class, OnUpdate.class}) @RequestBody IncidentRequest request) {
        return IncidentResponse.from(service.update(id, request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Move the incident through its lifecycle",
            description = "OPEN → IN_PROGRESS | CLOSED, IN_PROGRESS → RESOLVED, RESOLVED → IN_PROGRESS | CLOSED. "
                    + "Other transitions return 409. The response lists the allowed next statuses.")
    IncidentResponse changeStatus(@PathVariable UUID id, @Valid @RequestBody IncidentStatusChange change) {
        return IncidentResponse.from(service.changeStatus(id, change));
    }
}
