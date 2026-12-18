# Database Schema Design

## 1. Entity Relationship Diagram (Text)

```
users (1) ←── (N) tickets
users (1) ←── (N) messages
tickets (1) ←── (N) messages
tickets (1) ←── (N) attachments
tickets (1) ←── (1) ai_analyses
tickets (1) ←── (N) activity_logs
knowledge_documents (1) ←── (N) document_chunks
users (1) ←── (N) activity_logs
```

## 2. Table Definitions

### users
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, auto-increment | Unique user ID |
| name | VARCHAR(255) | NOT NULL | Full name |
| email | VARCHAR(255) | UNIQUE, NOT NULL | Email address |
| password_hash | VARCHAR(255) | NOT NULL | BCrypt hashed password |
| role | VARCHAR(50) | NOT NULL | CUSTOMER, AGENT, ADMIN |
| tenant_id | VARCHAR(100) | NOT NULL, DEFAULT 'default' | Multi-tenancy identifier |
| created_at | TIMESTAMP | NOT NULL | Record creation time |
| updated_at | TIMESTAMP | | Last update time |

### tickets
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, auto-increment | Unique ticket ID |
| customer_id | BIGINT | FK → users(id) | Ticket creator |
| agent_id | BIGINT | FK → users(id) | Assigned agent (nullable) |
| title | VARCHAR(500) | NOT NULL | Ticket title |
| description | TEXT | NOT NULL | Ticket description |
| status | VARCHAR(50) | NOT NULL | OPEN, IN_PROGRESS, RESOLVED, CLOSED, REOPENED |
| priority | VARCHAR(50) | NOT NULL | LOW, MEDIUM, HIGH, URGENT |
| category | VARCHAR(100) | NOT NULL | Billing, Technical, General, etc. |
| ai_category | VARCHAR(100) | | AI-suggested category |
| ai_sentiment | VARCHAR(50) | | AI-suggested sentiment |
| ai_priority | VARCHAR(50) | | AI-suggested priority |
| tenant_id | VARCHAR(100) | NOT NULL | Multi-tenancy identifier |
| created_at | TIMESTAMP | NOT NULL | Ticket creation time |
| updated_at | TIMESTAMP | | Last update time |

### messages
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, auto-increment | Unique message ID |
| ticket_id | BIGINT | FK → tickets(id) | Parent ticket |
| sender_id | BIGINT | FK → users(id) | Message sender |
| message | TEXT | NOT NULL | Message content |
| is_internal | BOOLEAN | DEFAULT FALSE | Internal note (agent only) |
| created_at | TIMESTAMP | NOT NULL | Message creation time |

### attachments
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, auto-increment | Unique attachment ID |
| ticket_id | BIGINT | FK → tickets(id) | Parent ticket |
| file_name | VARCHAR(500) | NOT NULL | Original file name |
| file_url | VARCHAR(1000) | NOT NULL | Storage URL (S3 or local) |
| file_size | BIGINT | | File size in bytes |
| content_type | VARCHAR(255) | | MIME type |
| created_at | TIMESTAMP | NOT NULL | Upload time |

### ai_analyses
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, auto-increment | Unique analysis ID |
| ticket_id | BIGINT | FK → tickets(id) (UNIQUE) | Parent ticket |
| sentiment | VARCHAR(50) | | POSITIVE, NEUTRAL, NEGATIVE |
| category | VARCHAR(100) | | AI-classified category |
| priority | VARCHAR(50) | | AI-suggested priority |
| summary | TEXT | | AI-generated summary |
| confidence_score | DECIMAL(3,2) | | AI confidence (0.00-1.00) |
| created_at | TIMESTAMP | NOT NULL | Analysis time |

### knowledge_documents
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, auto-increment | Unique document ID |
| title | VARCHAR(500) | NOT NULL | Document title |
| file_url | VARCHAR(1000) | NOT NULL | Storage URL |
| file_type | VARCHAR(100) | | PDF, DOCX, TXT, etc. |
| status | VARCHAR(50) | NOT NULL | PROCESSING, READY, FAILED |
| tenant_id | VARCHAR(100) | NOT NULL | Multi-tenancy identifier |
| created_at | TIMESTAMP | NOT NULL | Upload time |

### document_chunks
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, auto-increment | Unique chunk ID |
| document_id | BIGINT | FK → knowledge_documents(id) | Parent document |
| content | TEXT | NOT NULL | Chunk text content |
| embedding | VECTOR(1536) | NOT NULL | pgvector embedding |
| chunk_index | INTEGER | NOT NULL | Order within document |
| created_at | TIMESTAMP | NOT NULL | Creation time |

### activity_logs
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, auto-increment | Unique log ID |
| user_id | BIGINT | FK → users(id) | User who performed action |
| action | VARCHAR(255) | NOT NULL | Action description |
| entity_type | VARCHAR(100) | | Ticket, User, Message, etc. |
| entity_id | BIGINT | | Affected entity ID |
| tenant_id | VARCHAR(100) | NOT NULL | Multi-tenancy identifier |
| created_at | TIMESTAMP | NOT NULL | Action time |

## 3. Indexes

```sql
-- Performance indexes
CREATE INDEX idx_tickets_customer_id ON tickets(customer_id);
CREATE INDEX idx_tickets_agent_id ON tickets(agent_id);
CREATE INDEX idx_tickets_status ON tickets(status);
CREATE INDEX idx_tickets_priority ON tickets(priority);
CREATE INDEX idx_tickets_category ON tickets(category);
CREATE INDEX idx_tickets_tenant_id ON tickets(tenant_id);
CREATE INDEX idx_messages_ticket_id ON messages(ticket_id);
CREATE INDEX idx_attachments_ticket_id ON attachments(ticket_id);
CREATE INDEX idx_activity_logs_user_id ON activity_logs(user_id);
CREATE INDEX idx_document_chunks_document_id ON document_chunks(document_id);

-- Vector similarity index for RAG
CREATE INDEX idx_document_chunks_embedding ON document_chunks USING ivfflat (embedding vector_cosine_ops);
```

## 4. Multi-Tenancy

Every tenant-owned table includes `tenant_id`. All queries must filter by `tenant_id` to prevent data leakage between companies. Default tenant is `'default'` for single-tenant deployments.