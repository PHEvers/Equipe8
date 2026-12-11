ALTER TABLE audit_log
    ALTER COLUMN ip_address TYPE VARCHAR(45)
    USING ip_address::text;
