WITH ranked_users AS (
    SELECT
        id,
        row_number() OVER (ORDER BY created_at, id) AS user_number
    FROM users
),
seed_accounts AS (
    SELECT
        ranked_users.id AS user_id,
        account_seed.name,
        account_seed.balance,
        account_seed.currency,
        account_seed.created_at
    FROM ranked_users
    JOIN (
        VALUES
            (
                1,
                'Main Futures Demo',
                12500.0000::numeric,
                'USD',
                CURRENT_TIMESTAMP - INTERVAL '6 days'
            ),
            (
                1,
                'Long Term Swing',
                38200.0000::numeric,
                'USD',
                CURRENT_TIMESTAMP - INTERVAL '5 days'
            ),
            (
                2,
                'Tashkent Demo Desk',
                150000000.0000::numeric,
                'UZS',
                CURRENT_TIMESTAMP - INTERVAL '4 days'
            )
    ) AS account_seed(user_number, name, balance, currency, created_at)
        ON account_seed.user_number = ranked_users.user_number
)
INSERT INTO trading_accounts (user_id, name, balance, currency, created_at)
SELECT
    user_id,
    name,
    balance,
    currency,
    created_at
FROM seed_accounts
WHERE NOT EXISTS (
    SELECT 1
    FROM trading_accounts existing_account
    WHERE existing_account.user_id = seed_accounts.user_id
      AND existing_account.name = seed_accounts.name
);

WITH ranked_users AS (
    SELECT
        id,
        row_number() OVER (ORDER BY created_at, id) AS user_number
    FROM users
),
seed_rules AS (
    SELECT
        ranked_users.id AS user_id,
        rule_seed.max_risk_percent,
        rule_seed.max_daily_loss,
        rule_seed.max_open_trades
    FROM ranked_users
    JOIN (
        VALUES
            (
                1,
                2.00::numeric,
                300.0000::numeric,
                3
            ),
            (
                2,
                1.50::numeric,
                1000000.0000::numeric,
                2
            )
    ) AS rule_seed(
        user_number,
        max_risk_percent,
        max_daily_loss,
        max_open_trades
    )
        ON rule_seed.user_number = ranked_users.user_number
)
INSERT INTO risk_rules (
    user_id,
    max_risk_percent,
    max_daily_loss,
    max_open_trades
)
SELECT
    user_id,
    max_risk_percent,
    max_daily_loss,
    max_open_trades
FROM seed_rules
ON CONFLICT (user_id) DO NOTHING;

WITH ranked_users AS (
    SELECT
        id,
        row_number() OVER (ORDER BY created_at, id) AS user_number
    FROM users
),
seed_trades AS (
    SELECT
        ranked_users.id AS user_id,
        trade_seed.account_name,
        trade_seed.symbol,
        trade_seed.trade_type,
        trade_seed.entry_price,
        trade_seed.exit_price,
        trade_seed.quantity,
        trade_seed.profit_loss,
        trade_seed.risk_amount,
        trade_seed.status,
        trade_seed.opened_at,
        trade_seed.closed_at
    FROM ranked_users
    JOIN (
        VALUES
            (
                1,
                'Main Futures Demo',
                'BTCUSDT',
                'BUY',
                65000.000000::numeric,
                NULL::numeric,
                0.100000::numeric,
                NULL::numeric,
                120.0000::numeric,
                'OPEN',
                CURRENT_DATE + TIME '09:15:00',
                NULL::timestamp
            ),
            (
                1,
                'Main Futures Demo',
                'ETHUSDT',
                'SELL',
                3600.000000::numeric,
                NULL::numeric,
                1.500000::numeric,
                NULL::numeric,
                90.0000::numeric,
                'OPEN',
                CURRENT_DATE + TIME '09:45:00',
                NULL::timestamp
            ),
            (
                1,
                'Main Futures Demo',
                'SOLUSDT',
                'BUY',
                140.000000::numeric,
                132.000000::numeric,
                10.000000::numeric,
                -80.0000::numeric,
                80.0000::numeric,
                'CLOSED',
                CURRENT_DATE + TIME '10:15:00',
                CURRENT_DATE + TIME '11:00:00'
            ),
            (
                1,
                'Main Futures Demo',
                'EURUSD',
                'SELL',
                1.087500::numeric,
                1.081000::numeric,
                10000.000000::numeric,
                65.0000::numeric,
                50.0000::numeric,
                'CLOSED',
                (CURRENT_DATE - 1) + TIME '14:30:00',
                (CURRENT_DATE - 1) + TIME '16:00:00'
            ),
            (
                1,
                'Long Term Swing',
                'NVDA',
                'BUY',
                142.500000::numeric,
                NULL::numeric,
                25.000000::numeric,
                NULL::numeric,
                160.0000::numeric,
                'OPEN',
                CURRENT_DATE + TIME '12:10:00',
                NULL::timestamp
            ),
            (
                2,
                'Tashkent Demo Desk',
                'UZBOND',
                'BUY',
                1000.000000::numeric,
                1015.000000::numeric,
                1000.000000::numeric,
                15000.0000::numeric,
                200000.0000::numeric,
                'CLOSED',
                CURRENT_DATE + TIME '10:00:00',
                CURRENT_DATE + TIME '12:30:00'
            ),
            (
                2,
                'Tashkent Demo Desk',
                'USD_UZS',
                'BUY',
                12600.000000::numeric,
                NULL::numeric,
                1000.000000::numeric,
                NULL::numeric,
                250000.0000::numeric,
                'OPEN',
                CURRENT_DATE + TIME '13:00:00',
                NULL::timestamp
            )
    ) AS trade_seed(
        user_number,
        account_name,
        symbol,
        trade_type,
        entry_price,
        exit_price,
        quantity,
        profit_loss,
        risk_amount,
        status,
        opened_at,
        closed_at
    )
        ON trade_seed.user_number = ranked_users.user_number
)
INSERT INTO trades (
    account_id,
    symbol,
    trade_type,
    entry_price,
    exit_price,
    quantity,
    profit_loss,
    risk_amount,
    status,
    opened_at,
    closed_at
)
SELECT
    account.id,
    seed_trades.symbol,
    seed_trades.trade_type,
    seed_trades.entry_price,
    seed_trades.exit_price,
    seed_trades.quantity,
    seed_trades.profit_loss,
    seed_trades.risk_amount,
    seed_trades.status,
    seed_trades.opened_at,
    seed_trades.closed_at
FROM seed_trades
JOIN trading_accounts account
    ON account.user_id = seed_trades.user_id
   AND account.name = seed_trades.account_name
WHERE NOT EXISTS (
    SELECT 1
    FROM trades existing_trade
    WHERE existing_trade.account_id = account.id
      AND existing_trade.symbol = seed_trades.symbol
      AND existing_trade.opened_at = seed_trades.opened_at
);
