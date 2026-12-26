package com.servicedesk.config;

import com.servicedesk.model.*;
import com.servicedesk.repository.TicketRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DemoDataConfig {

    @Bean
    @ConditionalOnProperty(name = "app.seed-demo", havingValue = "true", matchIfMissing = true)
    ApplicationRunner seedTickets(TicketRepository repository) {
        return arguments -> {
            if (repository.count() != 0) return;

            Ticket network = new Ticket("Office Wi-Fi keeps disconnecting",
                    "Wireless connection drops every few minutes in the meeting area.",
                    "ananya@example.com", TicketCategory.NETWORK, TicketPriority.HIGH);

            Ticket access = new Ticket("Reset application account access",
                    "The employee cannot sign in to the internal project application.",
                    "rahul@example.com", TicketCategory.ACCESS, TicketPriority.URGENT);
            access.assign("support@example.com");
            access.changeStatus(TicketStatus.IN_PROGRESS);

            Ticket hardware = new Ticket("Replace faulty laptop keyboard",
                    "Several keys do not respond correctly after restarting the laptop.",
                    "priya@example.com", TicketCategory.HARDWARE, TicketPriority.MEDIUM);

            Ticket software = new Ticket("Install approved development tools",
                    "The requested IDE and development plugins have been installed.",
                    "meera@example.com", TicketCategory.SOFTWARE, TicketPriority.LOW);
            software.assign("support@example.com");
            software.changeStatus(TicketStatus.IN_PROGRESS);
            software.changeStatus(TicketStatus.RESOLVED);

            Ticket printer = new Ticket("Resolve printer connectivity issue",
                    "The printer was reconnected and confirmed working by the requester.",
                    "arjun@example.com", TicketCategory.HARDWARE, TicketPriority.LOW);
            printer.assign("hardware@example.com");
            printer.changeStatus(TicketStatus.IN_PROGRESS);
            printer.changeStatus(TicketStatus.RESOLVED);
            printer.changeStatus(TicketStatus.CLOSED);

            repository.saveAll(List.of(network, access, hardware, software, printer));
        };
    }
}
