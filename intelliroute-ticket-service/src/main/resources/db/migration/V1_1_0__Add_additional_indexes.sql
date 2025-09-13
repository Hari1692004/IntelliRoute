-- Add additional indexes for better query performance

-- Users table indexes
CREATE INDEX IF NOT EXISTS idx_users_department_id ON users(department_id) WHERE department_id IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_users_is_active ON users(is_active) WHERE is_active = TRUE;

-- Tickets table indexes
CREATE INDEX IF NOT EXISTS idx_tickets_assigned_to ON tickets(assigned_to) WHERE assigned_to IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_tickets_created_by ON tickets(created_by);
CREATE INDEX IF NOT EXISTS idx_tickets_updated_at ON tickets(updated_at);
CREATE INDEX IF NOT EXISTS idx_tickets_closed_at ON tickets(closed_at) WHERE closed_at IS NOT NULL;

-- Routing history table indexes
CREATE INDEX IF NOT EXISTS idx_routing_history_assigned_to ON routing_history(assigned_to) WHERE assigned_to IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_routing_history_to_dept ON routing_history(to_department_id);
CREATE INDEX IF NOT EXISTS idx_routing_history_ticket_created ON routing_history(ticket_id, created_at);

-- Add index for case-insensitive email search if not exists
CREATE INDEX IF NOT EXISTS idx_users_email_lower ON users(LOWER(email));

-- Add index for full-text search on ticket title and description
CREATE INDEX IF NOT EXISTS idx_tickets_title_desc_gin ON tickets USING GIN (to_tsvector('english', title || ' ' || description));
