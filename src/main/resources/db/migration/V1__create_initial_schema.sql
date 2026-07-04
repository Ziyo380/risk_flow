CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE trading_accounts (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    balance NUMERIC(19, 4) NOT NULL,
    currency VARCHAR(10) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_trading_accounts_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_trading_accounts_balance
        CHECK (balance >= 0)
);

CREATE TABLE trades (
    id BIGSERIAL PRIMARY KEY,
    account_id BIGINT NOT NULL,
    symbol VARCHAR(20) NOT NULL,
    trade_type VARCHAR(10) NOT NULL,
    entry_price NUMERIC(19, 6) NOT NULL,
    exit_price NUMERIC(19, 6),
    quantity NUMERIC(19, 6) NOT NULL,
    profit_loss NUMERIC(19, 4),
    risk_amount NUMERIC(19, 4),
    status VARCHAR(20) NOT NULL,
    opened_at TIMESTAMP NOT NULL,
    closed_at TIMESTAMP,

    CONSTRAINT fk_trades_account
        FOREIGN KEY (account_id)
        REFERENCES trading_accounts(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_trades_entry_price
        CHECK (entry_price > 0),

    CONSTRAINT chk_trades_exit_price
        CHECK (exit_price IS NULL OR exit_price > 0),

    CONSTRAINT chk_trades_quantity
        CHECK (quantity > 0)
);

CREATE TABLE risk_rules (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    max_risk_percent NUMERIC(5, 2) NOT NULL,
    max_daily_loss NUMERIC(19, 4) NOT NULL,
    max_open_trades INTEGER NOT NULL,

    CONSTRAINT fk_risk_rules_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_risk_rules_max_risk_percent
        CHECK (max_risk_percent > 0 AND max_risk_percent <= 100),

    CONSTRAINT chk_risk_rules_max_daily_loss
        CHECK (max_daily_loss >= 0),

    CONSTRAINT chk_risk_rules_max_open_trades
        CHECK (max_open_trades > 0)
);

CREATE TABLE reports (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    type VARCHAR(50) NOT NULL,
    status VARCHAR(30) NOT NULL,
    file_path VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP,

    CONSTRAINT fk_reports_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);

CREATE TABLE market_rates (
    id BIGSERIAL PRIMARY KEY,
    base_currency VARCHAR(10) NOT NULL,
    quote_currency VARCHAR(10) NOT NULL,
    rate NUMERIC(19, 6) NOT NULL,
    fetched_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_market_rates_rate
        CHECK (rate > 0)
);

CREATE INDEX idx_trading_accounts_user_id ON trading_accounts(user_id);
CREATE INDEX idx_trades_account_id ON trades(account_id);
CREATE INDEX idx_trades_symbol ON trades(symbol);
CREATE INDEX idx_trades_opened_at ON trades(opened_at);
CREATE INDEX idx_reports_user_id ON reports(user_id);
CREATE INDEX idx_market_rates_pair ON market_rates(base_currency, quote_currency);