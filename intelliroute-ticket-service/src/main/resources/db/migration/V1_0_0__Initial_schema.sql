-- Create enums first
CREATE TYPE ticket_priority AS ENUM ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL');
CREATE TYPE ticket_status AS ENUM ('OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED');

-- Create departments table
CREATE TABLE departments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_department_name UNIQUE (name)
);

-- Create users table
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id VARCHAR(50) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    department_id UUID,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_employee_id UNIQUE (employee_id),
    CONSTRAINT uk_email UNIQUE (email),
    CONSTRAINT fk_user_department FOREIGN KEY (department_id) REFERENCES departments(id)
);

-- Create tickets table
CREATE TABLE tickets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    status ticket_status NOT NULL DEFAULT 'OPEN',
    priority ticket_priority NOT NULL DEFAULT 'MEDIUM',
    created_by UUID NOT NULL,
    assigned_to UUID,
    assigned_department_id UUID,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    closed_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_ticket_creator FOREIGN KEY (created_by) REFERENCES users(id),
    CONSTRAINT fk_ticket_assignee FOREIGN KEY (assigned_to) REFERENCES users(id),
    CONSTRAINT fk_ticket_department FOREIGN KEY (assigned_department_id) REFERENCES departments(id)
);

-- Create routing_history table
CREATE TABLE routing_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ticket_id UUID NOT NULL,
    from_department_id UUID,
    to_department_id UUID NOT NULL,
    assigned_to UUID,
    reason TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_routing_ticket FOREIGN KEY (ticket_id) REFERENCES tickets(id) ON DELETE CASCADE,
    CONSTRAINT fk_routing_from_dept FOREIGN KEY (from_department_id) REFERENCES departments(id),
    CONSTRAINT fk_routing_to_dept FOREIGN KEY (to_department_id) REFERENCES departments(id),
    CONSTRAINT fk_routing_assignee FOREIGN KEY (assigned_to) REFERENCES users(id)
);

-- Create indexes for better query performance
CREATE INDEX idx_ticket_status ON tickets(status);
CREATE INDEX idx_ticket_priority ON tickets(priority);
CREATE INDEX idx_ticket_created_at ON tickets(created_at);
CREATE INDEX idx_ticket_assigned_dept ON tickets(assigned_department_id);
CREATE INDEX idx_routing_ticket_id ON routing_history(ticket_id);
CREATE INDEX idx_routing_created_at ON routing_history(created_at);

-- Add comments for documentation
COMMENT ON TABLE departments IS 'Stores department information';
COMMENT ON TABLE users IS 'Stores user/employee information';
COMMENT ON TABLE tickets IS 'Stores support ticket information';
COMMENT ON TABLE routing_history IS 'Tracks ticket routing history between departments';

-- Add initial data
INSERT INTO departments (id, name, description) VALUES
    (gen_random_uuid(), 'IT_SUPPORT', 'Information Technology Support'),
    (gen_random_uuid(), 'HR', 'Human Resources'),
    (gen_random_uuid(), 'FACILITIES', 'Facilities Management'),
    (gen_random_uuid(), 'FINANCE', 'Finance and Accounting'),
    (gen_random_uuid(), 'SECURITY', 'Information Security');
