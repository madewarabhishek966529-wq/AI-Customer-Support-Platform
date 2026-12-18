# API Specification

## Base URL: `/api`

## Authentication

All endpoints (except auth) require a JWT Bearer token: `Authorization: Bearer <token>`

## 1. Auth Endpoints

### POST /api/auth/register
Register a new user.

**Request:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "securePassword123",
  "role": "CUSTOMER"
}
```

**Response:** 201 Created
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com",
  "role": "CUSTOMER",
  "token": "eyJhbGciOiJIUzI1NiIs..."
}
```

### POST /api/auth/login
Authenticate and receive JWT token.

**Request:**
```json
{
  "email": "john@example.com",
  "password": "securePassword123"
}
```

**Response:** 200 OK
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com",
  "role": "CUSTOMER",
  "token": "eyJhbGciOiJIUzI1NiIs..."
}
```

## 2. Ticket Endpoints

### POST /api/tickets
Create a new support ticket.

**Request:**
```json
{
  "title": "Premium subscription not activated",
  "description": "I purchased premium but account shows free plan.",
  "category": "Billing"
}
```

**Response:** 201 Created
```json
{
  "id": 101,
  "title": "Premium subscription not activated",
  "status": "OPEN",
  "priority": "HIGH",
  "category": "Billing",
  "aiAnalysis": {
    "category": "Billing",
    "sentiment": "NEGATIVE",
    "priority": "HIGH"
  }
}
```

### GET /api/tickets
List tickets (filtered by role).

- CUSTOMER: own tickets only
- AGENT: assigned tickets + all (if admin)
- ADMIN: all tickets

**Query params:** `status`, `priority`, `category`, `page`, `size`

**Response:** 200 OK
```json
{
  "content": [...],
  "totalElements": 50,
  "totalPages": 5,
  "page": 0,
  "size": 20
}
```

### GET /api/tickets/{id}
Get ticket details with messages and AI analysis.

**Response:** 200 OK

### PUT /api/tickets/{id}/assign
Assign ticket to an agent. (ADMIN/AGENT only)

**Request:**
```json
{
  "agentId": 5
}
```

### PUT /api/tickets/{id}/status
Update ticket status. (AGENT/ADMIN only)

**Request:**
```json
{
  "status": "RESOLVED"
}
```

### POST /api/tickets/{id}/messages
Send a reply or internal note.

**Request:**
```json
{
  "message": "We are looking into your issue.",
  "isInternal": false
}
```

## 3. AI Endpoints

### POST /api/ai/analyze/{id}
Run AI classification on a ticket.

**Response:** 200 OK
```json
{
  "ticketId": 101,
  "category": "Billing",
  "sentiment": "NEGATIVE",
  "priority": "HIGH",
  "summary": "Customer reports premium subscription not activated after payment."
}
```

### POST /api/ai/draft/{id}
Generate AI response draft for a ticket.

**Request:**
```json
{
  "context": "Optional additional context"
}
```

**Response:** 200 OK
```json
{
  "draftResponse": "Hello, I understand you purchased a premium subscription...",
  "knowledgeSources": ["refund-policy.pdf", "subscription-guide.pdf"]
}
```

## 4. Knowledge Base Endpoints

### POST /api/knowledge/upload
Upload a documentation file (PDF, TXT, etc.). (ADMIN only)

**Request:** multipart/form-data
- `file`: The document file
- `title`: Document title

### POST /api/knowledge/search
Search knowledge base using semantic search.

**Request:**
```json
{
  "query": "refund policy for subscription",
  "limit": 5
}
```

**Response:** 200 OK
```json
{
  "results": [
    {
      "documentTitle": "Refund Policy",
      "content": "Customers can request refunds within 30 days...",
      "relevanceScore": 0.95
    }
  ]
}
```

## 5. User Management Endpoints (ADMIN only)

### GET /api/users
List all users.

### GET /api/users/{id}
Get user details.

### PUT /api/users/{id}/role
Update user role.

## 6. Analytics Endpoints (ADMIN only)

### GET /api/analytics/dashboard
Get dashboard metrics (ticket counts, resolution time, etc.).

### GET /api/analytics/agent-performance
Get per-agent performance metrics.

## 7. Error Response Format

```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "details": {
    "email": "Email is required"
  }
}
```

## 8. HTTP Status Codes

| Code | Meaning |
|------|---------|
| 200 | OK |
| 201 | Created |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 500 | Internal Server Error |