-- Modern ESB Database Schema
-- PostgreSQL/H2 compatible schema for all ESB services

-- Message Router Service Tables
CREATE TABLE IF NOT EXISTS routing_rules (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    source_pattern VARCHAR(255) NOT NULL,
    target_endpoint VARCHAR(255) NOT NULL,
    message_type VARCHAR(50) NOT NULL,
    condition_expression TEXT,
    transformation_rules JSONB,
    priority INTEGER DEFAULT 1,
    active BOOLEAN DEFAULT true,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    metadata JSONB
);

CREATE TABLE IF NOT EXISTS message_logs (
    id BIGSERIAL PRIMARY KEY,
    message_id VARCHAR(100) NOT NULL,
    message_type VARCHAR(50) NOT NULL,
    source_system VARCHAR(100),
    target_system VARCHAR(100),
    status VARCHAR(20) NOT NULL,
    payload JSONB,
    headers JSONB,
    error_message TEXT,
    processing_time_ms BIGINT,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_message_id (message_id),
    INDEX idx_message_type (message_type),
    INDEX idx_status (status),
    INDEX idx_created_date (created_date)
);

-- Connector Service Tables
CREATE TABLE IF NOT EXISTS connectors (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    type VARCHAR(50) NOT NULL,
    host VARCHAR(255),
    port INTEGER,
    path VARCHAR(255),
    config JSONB NOT NULL,
    status VARCHAR(20) DEFAULT 'INACTIVE',
    enabled BOOLEAN DEFAULT true,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    metadata JSONB
);

CREATE TABLE IF NOT EXISTS connection_logs (
    id BIGSERIAL PRIMARY KEY,
    connector_name VARCHAR(100) NOT NULL,
    connection_type VARCHAR(50) NOT NULL,
    target_url VARCHAR(500),
    status VARCHAR(20) NOT NULL,
    request_size BIGINT,
    response_size BIGINT,
    response_time_ms BIGINT,
    error_message TEXT,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_connector_name (connector_name),
    INDEX idx_status (status),
    INDEX idx_created_date (created_date)
);

-- Transformation Service Tables
CREATE TABLE IF NOT EXISTS transformations (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    source_format VARCHAR(20) NOT NULL,
    target_format VARCHAR(20) NOT NULL,
    transformation_script TEXT NOT NULL,
    rules JSONB,
    active BOOLEAN DEFAULT true,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    metadata JSONB
);

CREATE TABLE IF NOT EXISTS transformation_logs (
    id BIGSERIAL PRIMARY KEY,
    transformation_name VARCHAR(100),
    source_format VARCHAR(20) NOT NULL,
    target_format VARCHAR(20) NOT NULL,
    input_data JSONB,
    output_data JSONB,
    processing_time_ms BIGINT,
    status VARCHAR(20) NOT NULL,
    error_message TEXT,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_transformation_name (transformation_name),
    INDEX idx_status (status),
    INDEX idx_created_date (created_date)
);

-- Telco Protocol Service Tables
CREATE TABLE IF NOT EXISTS telco_protocols (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    protocol_type VARCHAR(50) NOT NULL,
    version VARCHAR(20),
    config JSONB NOT NULL,
    endpoint_config JSONB,
    status VARCHAR(20) DEFAULT 'INACTIVE',
    enabled BOOLEAN DEFAULT true,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    metadata JSONB
);

CREATE TABLE IF NOT EXISTS protocol_messages (
    id BIGSERIAL PRIMARY KEY,
    protocol_name VARCHAR(100) NOT NULL,
    message_type VARCHAR(100) NOT NULL,
    direction VARCHAR(10) NOT NULL, -- INBOUND, OUTBOUND
    source_address VARCHAR(100),
    destination_address VARCHAR(100),
    message_data JSONB NOT NULL,
    raw_data TEXT,
    processing_time_ms BIGINT,
    status VARCHAR(20) NOT NULL,
    error_message TEXT,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_protocol_name (protocol_name),
    INDEX idx_message_type (message_type),
    INDEX idx_direction (direction),
    INDEX idx_status (status),
    INDEX idx_created_date (created_date)
);

-- Insert initial data
INSERT INTO routing_rules (name, source_pattern, target_endpoint, message_type, priority) VALUES
('default-route', '*', 'default-service', 'DEFAULT', 1),
('http-route', 'HTTP_*', 'http-connector', 'HTTP', 2),
('telco-route', 'TELCO_*', 'telco-protocol-service', 'TELCO', 3)
ON CONFLICT (name) DO NOTHING;

INSERT INTO transformations (name, description, source_format, target_format, transformation_script) VALUES
('json-to-text', 'Convert JSON to plain text', 'JSON', 'TEXT', 'return JSON.stringify(input);'),
('text-to-json', 'Convert plain text to JSON', 'TEXT', 'JSON', 'return JSON.parse(input);'),
('json-xml-converter', 'Convert JSON to XML', 'JSON', 'XML', 'return jsonToXml(input);')
ON CONFLICT (name) DO NOTHING;

INSERT INTO telco_protocols (name, protocol_type, version, config) VALUES
('ss7-protocol', 'SS7', '1.0', '{"max_connections": 100, "timeout": 30}'),
('diameter-protocol', 'DIAMETER', '2.0', '{"max_connections": 50, "timeout": 15}'),
('sip-protocol', 'SIP', '2.0', '{"max_connections": 200, "timeout": 60}'),
('snmp-protocol', 'SNMP', '3.0', '{"max_connections": 20, "timeout": 10}'),
('gtp-protocol', 'GTP', '1.0', '{"max_connections": 30, "timeout": 20}')
ON CONFLICT (name) DO NOTHING;