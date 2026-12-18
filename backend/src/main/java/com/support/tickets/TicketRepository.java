package com.support.tickets;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByTenantId(String tenantId);

    Page<Ticket> findByTenantId(String tenantId, Pageable pageable);

    List<Ticket> findByCustomerIdAndTenantId(Long customerId, String tenantId);

    List<Ticket> findByAgentIdAndTenantId(Long agentId, String tenantId);

    @Query("SELECT t FROM Ticket t WHERE t.tenantId = :tenantId " +
           "AND (:status IS NULL OR t.status = :status) " +
           "AND (:priority IS NULL OR t.priority = :priority) " +
           "AND (:category IS NULL OR t.category = :category)")
    Page<Ticket> filterTickets(
            @Param("tenantId") String tenantId,
            @Param("status") Ticket.TicketStatus status,
            @Param("priority") Ticket.TicketPriority priority,
            @Param("category") String category,
            Pageable pageable);
}