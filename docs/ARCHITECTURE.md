# System Architecture

## 1. High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         CLIENT LAYER                             │
│  React.js + TypeScript + Tailwind CSS                            │
│  ┌─────────────┐  ┌─────────────────┐  ┌───────────────────┐   │
│  │ Customer    │  │ Support Agent   │  │ Admin Dashboard   │   │
│  │ Portal      │  │ Dashboard       │  │                   │   │
│  └─────────────┘  └─────────────────┘  └───────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                                 │ HTTPS/REST
┌─────────────────────────────────────────────────────────────────┐
│                         API GATEWAY                              │
│              Spring Boot Backend (Java 17)                       │
│  ┌─────────────┐  ┌─────────────┐  ┌───────────────────┐       │
│  │ Auth Service│  │ Ticket Svc  │  │ AI Service        │       │
│  │ (JWT + RBAC)│  │ (CRUD)      │  │ (LLM Integration) │       │
│  └─────────────┘  └─────────────┘  └───────────────────┘       │
│  ┌─────────────┐  ┌─────────────┐  ┌───────────────────┐       │
│  │ Message Svc │  │ Knowledge   │  │ Analytics Svc     │       │
│  │             │  │ (RAG)       │  │                   │       │
│  └─────────────┘  └─────────────┘  └───────────────────┘       │
└─────────────────────────────────────────────────────────────────┘
                                 │ JDBC
┌─────────────────────────────────────────────────────────────────┐
│                         DATA LAYER                               │
│              PostgreSQL 15+ + pgvector                           │
│  users, tickets, messages, attachments,                          │
│  ai_analyses, knowledge_documents, document_chunks,              │
│  activity_logs                                                   │
└─────────────────────────────────────────────────────────────────┘
                                 │ API
┌─────────────────────────────────────────────────────────────────┐
│                         AI SERVICES                              │
│  OpenAI API / Gemini API (LLM + Embeddings)                      │
└─────────────────────────────────────────────────────────────────┘
```

## 2. Technology Stack

| Layer | Technology | Purpose |
|-------|-----------|---------|
| Frontend | React 18 + TypeScript | UI framework |
| Frontend Styling | Tailwind CSS | Utility-first CSS |
| Frontend State | React Query + Context | Data fetching & auth state |
| Backend | Java 17 + Spring Boot 3.x | REST APIs, business logic |
| Backend Security | Spring Security + JWT | Authentication & authorization |
| Backend Data | Spring Data JPA + Hibernate | Database operations |
| Database | PostgreSQL 15+ + pgvector | Application data + vector embeddings |
| AI | OpenAI API or Gemini API | Classification, sentiment, generation, embeddings |
| Container | Docker + Docker Compose | Deployment |
| Cloud | AWS (S3 for attachments) | File storage |

## 3. Module Dependencies

```
Backend Modules:
├── auth          - Registration, login, JWT, roles
├── users         - User management (customers, agents, admins)
├── tickets       - Ticket CRUD, assignment, status
├── messages      - Ticket messaging, internal notes
├── ai            - AI analysis, response drafts, RAG
├── knowledge     - Document upload, chunking, search
├── analytics     - Reports, metrics
├── config        - Security, OpenAPI, CORS, exception handling
```

## 4. Security Model

- **Authentication:** JWT-based stateless authentication
- **Authorization:** Role-based access control (CUSTOMER, AGENT, ADMIN)
- **Data Isolation:** `tenant_id` column on all tenant-owned tables
- **Customer Scope:** Customers can only access their own tickets
- **Agent Scope:** Agents can access assigned tickets + all tickets (if admin)
- **Password Security:** BCrypt hashing

## 5. AI Integration Architecture

```
Ticket Submission → AI Analysis Service → LLM API
                                    ↓
                              Structured Output:
                              - Category
                              - Sentiment
                              - Priority
                                    ↓
                              RAG Knowledge Search
                              (pgvector similarity search)
                                    ↓
                              Response Draft Generation
                              (LLM with knowledge context)
                                    ↓
                              Agent Review & Edit
                              (Human approval required)
```

## 6. Deployment Architecture

```yaml
# docker-compose.yml services:
#   - postgres (PostgreSQL + pgvector)
#   - backend (Spring Boot app)
#   - frontend (React app, served by nginx)
#   - (optional) redis for caching
```

## 7. Error Handling Strategy

| Scenario | Handling |
|----------|----------|
| LLM API failure | Fallback: manual classification, agent notified |
| Rate limit | Exponential backoff, retry after delay |
| Database error | Transaction rollback, error response |
| File upload failure | Error message, retry option |
| Validation error | 400 Bad Request with field details |