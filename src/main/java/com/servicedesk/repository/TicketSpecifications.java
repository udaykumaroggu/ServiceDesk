package com.servicedesk.repository;

import com.servicedesk.model.*;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class TicketSpecifications {
    private TicketSpecifications() {}

    public static Specification<Ticket> matching(TicketStatus status, TicketCategory category,
                                                 TicketPriority priority, String search) {
        return (root, query, cb) -> {
            List<Predicate> filters = new ArrayList<>();
            if (status != null) filters.add(cb.equal(root.get("status"), status));
            if (category != null) filters.add(cb.equal(root.get("category"), category));
            if (priority != null) filters.add(cb.equal(root.get("priority"), priority));
            if (search != null && !search.isBlank()) {
                // Escape LIKE wildcards so search treats user input as literal text.
                String escaped = search.trim().toLowerCase(Locale.ROOT)
                        .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
                String pattern = "%" + escaped + "%";
                filters.add(cb.or(
                        cb.like(cb.lower(root.<String>get("title")), pattern, '\\'),
                        cb.like(cb.lower(root.<String>get("description")), pattern, '\\'),
                        cb.like(cb.lower(root.<String>get("requesterEmail")), pattern, '\\')
                ));
            }
            return cb.and(filters.toArray(Predicate[]::new));
        };
    }
}
