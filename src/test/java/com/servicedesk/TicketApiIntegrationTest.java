package com.servicedesk;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.servicedesk.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:servicedesk-test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.seed-demo=false"
})
@AutoConfigureMockMvc
class TicketApiIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired TicketRepository repository;

    @BeforeEach
    void clearDatabase() {
        repository.deleteAll();
    }

    private String request(String title, String priority) {
        return """
                {"title":"%s","description":"Unable to connect to the company network.",
                 "requesterEmail":"student@example.com","category":"NETWORK","priority":"%s"}
                """.formatted(title, priority);
    }

    private long createTicket(String title, String priority) throws Exception {
        String response = mvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON).content(request(title, priority)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/tickets/")))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(response).get("id").asLong();
    }

    @Test
    void ticketCrudAndSummary() throws Exception {
        long id = createTicket("Network error", "HIGH");
        mvc.perform(get("/api/tickets/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Network error"))
                .andExpect(jsonPath("$.requesterEmail").value("student@example.com"));

        mvc.perform(put("/api/tickets/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(request("Updated network error", "URGENT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated network error"))
                .andExpect(jsonPath("$.priority").value("URGENT"));

        mvc.perform(get("/api/tickets/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.open").value(1));

        mvc.perform(delete("/api/tickets/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/tickets/{id}", id))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
        mvc.perform(get("/api/tickets/summary")).andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void paginationFilteringSearchAndLiteralWildcards() throws Exception {
        createTicket("Wi-Fi issue", "HIGH");
        createTicket("Slow internet", "LOW");
        createTicket("Disk usage 100%", "HIGH");
        mvc.perform(get("/api/tickets").param("priority", "HIGH").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));
        mvc.perform(get("/api/tickets").param("search", "WI-FI"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(get("/api/tickets").param("search", "%"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(get("/api/tickets").param("search", "unmatched"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void assignmentAndLifecycleAreEnforced() throws Exception {
        long id = createTicket("Access problem", "MEDIUM");

        mvc.perform(patch("/api/tickets/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(containsString("Assign an agent")));

        mvc.perform(patch("/api/tickets/{id}/assign", id)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"assigneeEmail\":\"agent@example.com\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.assigneeEmail").value("agent@example.com"));

        transition(id, "IN_PROGRESS");
        mvc.perform(delete("/api/tickets/{id}", id)).andExpect(status().isConflict());
        transition(id, "RESOLVED");
        transition(id, "CLOSED");

        mvc.perform(put("/api/tickets/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(request("Cannot edit closed ticket", "LOW")))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/tickets/summary"))
                .andExpect(jsonPath("$.closed").value(1))
                .andExpect(jsonPath("$.open").value(0));
    }

    private void transition(long id, String status) throws Exception {
        mvc.perform(patch("/api/tickets/{id}/status", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"" + status + "\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value(status));
    }

    @Test
    void invalidRequestsHaveConsistentErrorResponses() throws Exception {
        mvc.perform(post("/api/tickets").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":" ","description":"short","requesterEmail":"bad","priority":"HIGH"}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request validation failed."))
                .andExpect(jsonPath("$.fieldErrors.title").exists())
                .andExpect(jsonPath("$.fieldErrors.description").exists())
                .andExpect(jsonPath("$.fieldErrors.requesterEmail").exists())
                .andExpect(jsonPath("$.fieldErrors.category").exists())
                .andExpect(jsonPath("$.path").value("/api/tickets"));

        mvc.perform(post("/api/tickets").contentType(MediaType.APPLICATION_JSON)
                        .content(request("Bad enum", "UNKNOWN")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        mvc.perform(get("/api/tickets").param("page", "-1"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        mvc.perform(get("/api/tickets").param("status", "UNKNOWN"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        mvc.perform(get("/api/tickets/0"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        mvc.perform(get("/api/tickets/999999"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
    }
}
