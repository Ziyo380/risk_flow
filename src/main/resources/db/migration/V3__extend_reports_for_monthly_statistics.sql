ALTER TABLE reports
    ADD COLUMN report_period VARCHAR(7) NOT NULL DEFAULT '1970-01',
    ADD COLUMN total_trades INTEGER,
    ADD COLUMN winning_trades INTEGER,
    ADD COLUMN losing_trades INTEGER,
    ADD COLUMN total_profit_loss NUMERIC(19, 4),
    ADD COLUMN win_rate NUMERIC(5, 2),
    ADD COLUMN error_message TEXT;

ALTER TABLE reports
    ADD CONSTRAINT chk_reports_report_period
        CHECK (report_period ~ '^[0-9]{4}-(0[1-9]|1[0-2])$');

CREATE INDEX idx_reports_user_period
    ON reports(user_id, report_period);

ALTER TABLE reports
    ALTER COLUMN report_period DROP DEFAULT;