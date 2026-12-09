--liquibase formatted sql

--changeset vivlio:002-01-seed-memberships
INSERT INTO memberships (membership_type, loan_limit, loan_period_days, daily_fine, yearly_fee) VALUES
    ('BRONZE', 3, 14, 1.00, 20.00),
    ('SILVER', 5, 28, 0.50, 30.00),
    ('GOLD',   10, 56, 0.25, 50.00);