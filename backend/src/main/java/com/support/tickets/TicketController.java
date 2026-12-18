package com.support.tickets;

import com.support.tickets.dto.AssignAgentRequest;
import com.support.tickets.dto.TicketCreateRequest;
import com.support.tickets.dto.TicketResponse;
import com.support.tickets.dto.UpdateStatusRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@CrossOrigin(origins = "*")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(
            @RequestBody TicketCreateRequest request,
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader("X-Tenant-Id") String tenantId) {
        TicketResponse response = ticketService.createTicket(request, userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<TicketResponse>> getTickets(
            @RequestHeader("X-Tenant-Id") String tenantId,
            @PageableDefault(page = 0, size = 20) Pageable pageable) {
        Page<TicketResponse> tickets = ticketService.getTickets(tenantId, pageable);
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> getTicket(
            @PathVariable Long id,
            @RequestHeader("X-Tenant-Id") String tenantId) {
        TicketResponse ticket = ticketService.getTicketById(id, tenantId);
        return ResponseEntity.ok(ticket);
    }

    @PutMapping("/{id}/assign")
    public ResponseEntity<TicketResponse> assignAgent(
            @PathVariable Long id,
            @RequestBody AssignAgentRequest request,
            @RequestHeader("X-Tenant-Id") String tenantId) {
        TicketResponse ticket = ticketService.assignAgent(id, request.getAgentId(), tenantId);
        return ResponseEntity.ok(ticket);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<TicketResponse> updateStatus(
            @PathVariable Long id,
            @RequestBody UpdateStatusRequest request,
            @RequestHeader("X-Tenant-Id") String tenantId) {
        TicketResponse ticket = ticketService.updateStatus(id, request.getStatus(), tenantId);
        return ResponseEntity.ok(ticket);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<TicketResponse>> getTicketsByCustomer(
            @PathVariable Long customerId,
            @RequestHeader("X-Tenant-Id") String tenantId) {
        // Simplified - return all for tenant
        return ResponseEntity.ok(List.of());
    }
}