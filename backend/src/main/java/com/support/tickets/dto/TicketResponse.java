package com.support.tickets.dto;

import com.support.users.User;
import com.support.tickets.Ticket;

import java.time.LocalDateTime;

public class TicketResponse {

    private Long id;
    private Long customerId;
    private String customerName;
    private Long agentId;
    private String agentName;
    private String title;
    private String description;
    private String status;
    private String priority;
    private String category;
    private String aiCategory;
    private String aiSentiment;
    private String aiPriority;
    private String tenantId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public TicketResponse() {}

    public TicketResponse(Ticket ticket) {
        this.id = ticket.getId();
        this.customerId = ticket.getCustomer() != null ? ticket.getCustomer().getId() : null;
        this.customerName = ticket.getCustomer() != null ? ticket.getCustomer().getName() : null;
        this.agentId = ticket.getAgent() != null ? ticket.getAgent().getId() : null;
        this.agentName = ticket.getAgent() != null ? ticket.getAgent().getName() : null;
        this.title = ticket.getTitle();
        this.description = ticket.getDescription();
        this.status = ticket.getStatus() != null ? ticket.getStatus().name() : null;
        this.priority = ticket.getPriority() != null ? ticket.getPriority().name() : null;
        this.category = ticket.getCategory();
        this.aiCategory = ticket.getAiCategory();
        this.aiSentiment = ticket.getAiSentiment();
        this.aiPriority = ticket.getAiPriority();
        this.tenantId = ticket.getTenantId();
        this.createdAt = ticket.getCreatedAt();
        this.updatedAt = ticket.getUpdatedAt();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public Long getAgentId() { return agentId; }
    public void setAgentId(Long agentId) { this.agentId = agentId; }
    public String getAgentName() { return agentName; }
    public void setAgentName(String agentName) { this.agentName = agentName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getAiCategory() { return aiCategory; }
    public void setAiCategory(String aiCategory) { this.aiCategory = aiCategory; }
    public String getAiSentiment() { return aiSentiment; }
    public void setAiSentiment(String aiSentiment) { this.aiSentiment = aiSentiment; }
    public String getAiPriority() { return aiPriority; }
    public void setAiPriority(String aiPriority) { this.aiPriority = aiPriority; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}