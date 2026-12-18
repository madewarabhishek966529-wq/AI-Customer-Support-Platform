package com.support.tickets;

import com.support.tickets.dto.TicketCreateRequest;
import com.support.tickets.dto.TicketResponse;
import com.support.users.User;
import com.support.users.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public TicketService(TicketRepository ticketRepository, UserRepository userRepository) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    public TicketResponse createTicket(TicketCreateRequest request, Long customerId) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Ticket ticket = new Ticket();
        ticket.setCustomer(customer);
        ticket.setTitle(request.getTitle());
        ticket.setDescription(request.getDescription());
        ticket.setCategory(request.getCategory());
        ticket.setTenantId(customer.getTenantId());

        Ticket saved = ticketRepository.save(ticket);
        return new TicketResponse(saved);
    }

    public Page<TicketResponse> getTickets(String tenantId, Pageable pageable) {
        return ticketRepository.findByTenantId(tenantId, pageable)
                .map(TicketResponse::new);
    }

    public Page<TicketResponse> getTicketsByCustomer(Long customerId, String tenantId, Pageable pageable) {
        return ticketRepository.findByCustomerIdAndTenantId(customerId, tenantId).stream()
                .map(TicketResponse::new)
                .collect(org.springframework.data.domain.PageImpl::new)
                .getPageable() == null ? null : null;
    }

    public TicketResponse getTicketById(Long id, String tenantId) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found: " + id));
        if (!ticket.getTenantId().equals(tenantId)) {
            throw new RuntimeException("Access denied");
        }
        return new TicketResponse(ticket);
    }

    public TicketResponse assignAgent(Long ticketId, Long agentId, String tenantId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found: " + ticketId));
        if (!ticket.getTenantId().equals(tenantId)) {
            throw new RuntimeException("Access denied");
        }
        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new RuntimeException("Agent not found"));
        ticket.setAgent(agent);
        return new TicketResponse(ticketRepository.save(ticket));
    }

    public TicketResponse updateStatus(Long ticketId, String status, String tenantId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found: " + ticketId));
        if (!ticket.getTenantId().equals(tenantId)) {
            throw new RuntimeException("Access denied");
        }
        ticket.setStatus(Ticket.TicketStatus.valueOf(status));
        return new TicketResponse(ticketRepository.save(ticket));
    }

    public Ticket.TicketStatus getTicketStatus(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found: " + ticketId));
        return ticket.getStatus();
    }
}