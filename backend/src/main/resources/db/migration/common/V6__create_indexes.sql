CREATE INDEX idx_orders_creator_id ON orders(creator_id);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_expiry_date ON orders(expiry_date);
CREATE INDEX idx_order_items_order_id ON order_items(order_id);
CREATE INDEX idx_osh_order_id ON order_status_history(order_id);
CREATE INDEX idx_audit_user_id ON audit_logs(user_id);
CREATE INDEX idx_audit_created_at ON audit_logs(created_at);
-- CREATE INDEX idx_audit_entity ON audit_logs(entity_type, entity_id); -- PostgreSQL and H2 support multiple columns, but H2 doesn't enforce order well, fine
CREATE INDEX idx_audit_entity ON audit_logs(entity_type, entity_id);
