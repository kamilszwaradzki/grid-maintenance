package pl.gridmaintenance.incident;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.groups.Default;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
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
import pl.gridmaintenance.security.CurrentUser;
import pl.gridmaintenance.user.User;

import java.util.List;
import java.util.UUID;

// No DELETE: incidents are history, so a wrong report is rejected, not erased.
@RestController
@RequestMapping("/api/incidents")
@Tag(name = "Incidents", description = "Failure reports and their lifecycle")
class IncidentController {

    private final IncidentService service;
    private final CurrentUser currentUser;

    IncidentController(IncidentService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @GetMapping
    @Operation(summary = "List incidents, newest first, with optional filters")
    PageResponse<IncidentResponse> search(
            @RequestParam(required = false) UUID siteId,
            @RequestParam(required = false) UUID assetId,
            @RequestParam(required = false) UUID assigneeId,
            @RequestParam(required = false) IncidentStatus status,
            @RequestParam(required = false) IncidentSeverity severity,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        User viewer = currentUser.get();
        var filter = new IncidentFilter(siteId, assetId, assigneeId, status, severity);
        return PageResponse.of(service.search(filter, page, size), incident -> IncidentResponse.from(incident, viewer));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one incident, with the actions available to the current user")
    IncidentResponse get(@PathVariable UUID id) {
        return IncidentResponse.from(service.get(id), currentUser.get());
    }

    @GetMapping("/{id}/history")
    @Operation(summary = "Every change of the incident, oldest first")
    List<HistoryEntryResponse> history(@PathVariable UUID id) {
        return service.history(id).stream().map(HistoryEntryResponse::from).toList();
    }

    @PostMapping
    @Operation(summary = "Report an incident; it starts as OPEN")
    ResponseEntity<IncidentResponse> create(@Valid @RequestBody IncidentRequest request) {
        User reporter = currentUser.get();
        Incident incident = service.create(request, reporter);
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(incident.getId()).toUri();
        return ResponseEntity.created(location).body(IncidentResponse.from(incident, reporter));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Edit details: managers until closed, the reporter while open")
    IncidentResponse update(
            @PathVariable UUID id,
            @Validated({Default.class, OnUpdate.class}) @RequestBody IncidentRequest request) {
        User actor = currentUser.get();
        return IncidentResponse.from(service.update(id, request, actor), actor);
    }

    @PutMapping("/{id}/assignee")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Assign an open or in-progress incident to a technician")
    IncidentResponse assign(@PathVariable UUID id, @Valid @RequestBody AssignIncidentRequest request) {
        User actor = currentUser.get();
        return IncidentResponse.from(service.assign(id, request, actor), actor);
    }

    @PostMapping("/{id}/actions")
    @Operation(summary = "Move the incident through its lifecycle",
            description = "START (technician, takes it if unassigned), RESOLVE (assignee, comment required), "
                    + "REOPEN and REJECT (manager, comment required), CLOSE (manager). "
                    + "Wrong state returns 409, missing permission 403.")
    IncidentResponse perform(@PathVariable UUID id, @Valid @RequestBody IncidentActionRequest request) {
        User actor = currentUser.get();
        return IncidentResponse.from(service.perform(id, request, actor), actor);
    }
}
