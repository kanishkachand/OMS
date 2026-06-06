CREATE TABLE orders (
    id UUID PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    creator_id UUID NOT NULL,
    status VARCHAR(30) NOT NULL,
    expiry_date DATE NOT NULL,
    rejection_reason VARCHAR(500),
    transaction_reference VARCHAR(50),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    submitted_at TIMESTAMP,
    completed_at TIMESTAMP,
    CONSTRAINT fk_orders_creator FOREIGN KEY (creator_id) REFERENCES users(id)
);
