package com.servicedesk.controller;

import com.servicedesk.dto.*;
import com.servicedesk.model.*;
import com.servicedesk.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {
    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TicketResponse> create(@Valid @RequestBody TicketRequest request) {
        TicketResponse response = service.create(request);
        return ResponseEntity.created(URI.create("/api/tickets/" + response.id())).body(response);
    }

    @GetMapping
    public PageResponse<TicketResponse> list(
            @RequestParam(name = "status", required = false) TicketStatus status,
            @RequestParam(name = "category", required = false) TicketCategory category,
            @RequestParam(name = "priority", required = false) TicketPriority priority,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return service.list(status, category, priority, search, page, size);
    }

    @GetMapping("/{id}")
    public TicketResponse get(@PathVariable("id") long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public TicketResponse update(@PathVariable("id") long id, @Valid @RequestBody TicketRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/assign")
    public TicketResponse assign(@PathVariable("id") long id, @Valid @RequestBody AssignmentRequest request) {
        return service.assign(id, request);
    }

    @PatchMapping("/{id}/status")
    public TicketResponse changeStatus(@PathVariable("id") long id, @Valid @RequestBody StatusRequest request) {
        return service.changeStatus(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/summary")
    public TicketSummary summary() {
        return service.summary();
    }
}
