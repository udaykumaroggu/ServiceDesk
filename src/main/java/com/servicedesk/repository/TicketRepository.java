package com.servicedesk.repository;

import com.servicedesk.model.Ticket;
import com.servicedesk.model.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long>, JpaSpecificationExecutor<Ticket> {
    interface StatusCount {
        TicketStatus getStatus();
        long getAmount();
    }

    @Query("select t.status as status, count(t) as amount from Ticket t group by t.status")
    List<StatusCount> countGroupedByStatus();
}
