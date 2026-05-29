CREATE TABLE admin_audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    actor_user_id UUID,
    actor_email VARCHAR(320),
    action VARCHAR(80) NOT NULL,
    resource_type VARCHAR(80) NOT NULL,
    resource_id UUID,
    summary TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_admin_audit_actor FOREIGN KEY (actor_user_id) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT ck_admin_audit_action_not_blank CHECK (length(trim(action)) > 0),
    CONSTRAINT ck_admin_audit_resource_type_not_blank CHECK (length(trim(resource_type)) > 0)
);

CREATE INDEX ix_admin_audit_created_at ON admin_audit_logs (created_at DESC);
CREATE INDEX ix_admin_audit_actor_user_id ON admin_audit_logs (actor_user_id);
CREATE INDEX ix_admin_audit_resource ON admin_audit_logs (resource_type, resource_id);
