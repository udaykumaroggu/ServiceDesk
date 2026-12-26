package com.servicedesk.service;

import com.servicedesk.dto.*;
import com.servicedesk.exception.InvalidRequestException;
import com.servicedesk.exception.TicketNotFoundException;
import com.servicedesk.model.*;
import com.servicedesk.repository.TicketRepository;
import com.servicedesk.repository.TicketSpecifications;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class TicketService {
    private final TicketRepository repository;

    // Constructor injection makes the dependency explicit and testable.
    public TicketService(TicketRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public TicketResponse create(TicketRequest request) {
        Ticket ticket = new Ticket(request.title(), request.description(), request.requesterEmail(),
                request.category(), request.priority());
        return TicketResponse.from(repository.saveAndFlush(ticket));
    }

    public TicketResponse get(long id) {
        return TicketResponse.from(find(id));
    }

    public PageResponse<TicketResponse> list(TicketStatus status, TicketCategory category,
                                               TicketPriority priority, String search, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidRequestException("Page must be at least 0 and size must be between 1 and 100.");
        }
        if ((long) page * size > Integer.MAX_VALUE) {
            throw new InvalidRequestException("Requested page is too far beyond the available results.");
        }
        if (search != null && search.length() > 120) {
            throw new InvalidRequestException("Search cannot exceed 120 characters.");
        }
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        return PageResponse.from(repository.findAll(
                TicketSpecifications.matching(status, category, priority, search), pageable)
                .map(TicketResponse::from));
    }

    @Transactional
    public TicketResponse update(long id, TicketRequest request) {
        Ticket ticket = find(id);
        ticket.edit(request.title(), request.description(), request.requesterEmail(),
                request.category(), request.priority());
        // Explicit flush applies JPA callbacks and version checks before creating the DTO.
        return TicketResponse.from(repository.saveAndFlush(ticket));
    }

    @Transactional
    public TicketResponse assign(long id, AssignmentRequest request) {
        Ticket ticket = find(id);
        ticket.assign(request.assigneeEmail());
        return TicketResponse.from(repository.saveAndFlush(ticket));
    }

    @Transactional
    public TicketResponse changeStatus(long id, StatusRequest request) {
        Ticket ticket = find(id);
        ticket.changeStatus(request.status());
        return TicketResponse.from(repository.saveAndFlush(ticket));
    }

    @Transactional
    public void delete(long id) {
        Ticket ticket = find(id);
        ticket.ensureDeletable();
        repository.delete(ticket);
        repository.flush();
    }

    public TicketSummary summary() {
        Map<TicketStatus, Long> counts = new EnumMap<>(TicketStatus.class);
        repository.countGroupedByStatus().forEach(row -> counts.put(row.getStatus(), row.getAmount()));
        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        return new TicketSummary(total,
                counts.getOrDefault(TicketStatus.OPEN, 0L),
                counts.getOrDefault(TicketStatus.IN_PROGRESS, 0L),
                counts.getOrDefault(TicketStatus.RESOLVED, 0L),
                counts.getOrDefault(TicketStatus.CLOSED, 0L));
    }

    private Ticket find(long id) {
        if (id <= 0) throw new InvalidRequestException("Ticket ID must be a positive integer.");
        return repository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
    }
}
