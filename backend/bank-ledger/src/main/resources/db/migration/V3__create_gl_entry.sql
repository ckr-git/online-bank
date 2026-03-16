CREATE TABLE IF NOT EXISTS t_gl_entry (
    id BIGSERIAL PRIMARY KEY,
    journal_id BIGINT NOT NULL REFERENCES t_gl_journal(id),
    gl_account_id BIGINT NOT NULL REFERENCES t_gl_account(id),
    debit_amount NUMERIC(20,4) NOT NULL DEFAULT 0,
    credit_amount NUMERIC(20,4) NOT NULL DEFAULT 0,
    currency VARCHAR(3) DEFAULT 'CNY',
    summary VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_entry_amounts_positive CHECK (debit_amount >= 0 AND credit_amount >= 0),
    CONSTRAINT chk_entry_one_side CHECK (NOT (debit_amount > 0 AND credit_amount > 0))
);

COMMENT ON TABLE t_gl_entry IS '会计分录表';

CREATE INDEX IF NOT EXISTS idx_entry_journal ON t_gl_entry(journal_id);
CREATE INDEX IF NOT EXISTS idx_entry_account ON t_gl_entry(gl_account_id);
