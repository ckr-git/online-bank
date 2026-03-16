CREATE TABLE IF NOT EXISTS t_gl_journal (
    id BIGSERIAL PRIMARY KEY,
    journal_no VARCHAR(64) NOT NULL,
    event_id VARCHAR(64) NOT NULL,
    biz_type VARCHAR(50) NOT NULL,
    biz_id VARCHAR(64) NOT NULL,
    post_date DATE NOT NULL,
    memo VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'POSTED',
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_gl_journal IS '会计凭证表';

CREATE UNIQUE INDEX IF NOT EXISTS idx_journal_no ON t_gl_journal(journal_no);
CREATE UNIQUE INDEX IF NOT EXISTS idx_journal_event ON t_gl_journal(event_id);
CREATE INDEX IF NOT EXISTS idx_journal_biz ON t_gl_journal(biz_type, biz_id);
CREATE INDEX IF NOT EXISTS idx_journal_date ON t_gl_journal(post_date);
