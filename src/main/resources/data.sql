-- Seed data for the current JPA schema.
-- Tables created by Hibernate:
--   asset
--   investor
--   investor_portfolio
--   operations

-- Assets
INSERT INTO asset (ticker, name, current_price, category)
SELECT 'AAPL', 'Apple Inc.', 185.20, 'Stock'
WHERE NOT EXISTS (SELECT 1 FROM asset WHERE lower(ticker) = lower('AAPL'));

INSERT INTO asset (ticker, name, current_price, category)
SELECT 'MSFT', 'Microsoft Corporation', 420.50, 'Stock'
WHERE NOT EXISTS (SELECT 1 FROM asset WHERE lower(ticker) = lower('MSFT'));

INSERT INTO asset (ticker, name, current_price, category)
SELECT 'NVDA', 'NVIDIA Corporation', 850.00, 'Stock'
WHERE NOT EXISTS (SELECT 1 FROM asset WHERE lower(ticker) = lower('NVDA'));

INSERT INTO asset (ticker, name, current_price, category)
SELECT 'TSLA', 'Tesla, Inc.', 175.50, 'Stock'
WHERE NOT EXISTS (SELECT 1 FROM asset WHERE lower(ticker) = lower('TSLA'));

INSERT INTO asset (ticker, name, current_price, category)
SELECT 'BTC', 'Bitcoin', 65000.00, 'Crypto'
WHERE NOT EXISTS (SELECT 1 FROM asset WHERE lower(ticker) = lower('BTC'));

INSERT INTO asset (ticker, name, current_price, category)
SELECT 'ETH', 'Ethereum', 3500.00, 'Crypto'
WHERE NOT EXISTS (SELECT 1 FROM asset WHERE lower(ticker) = lower('ETH'));

INSERT INTO asset (ticker, name, current_price, category)
SELECT 'SOL', 'Solana', 145.00, 'Crypto'
WHERE NOT EXISTS (SELECT 1 FROM asset WHERE lower(ticker) = lower('SOL'));

INSERT INTO asset (ticker, name, current_price, category)
SELECT 'BNB', 'Binance Coin', 580.00, 'Crypto'
WHERE NOT EXISTS (SELECT 1 FROM asset WHERE lower(ticker) = lower('BNB'));

INSERT INTO asset (ticker, name, current_price, category)
SELECT 'VOO', 'Vanguard S&P 500 ETF', 470.00, 'ETF'
WHERE NOT EXISTS (SELECT 1 FROM asset WHERE lower(ticker) = lower('VOO'));

INSERT INTO asset (ticker, name, current_price, category)
SELECT 'QQQ', 'Invesco QQQ Trust', 440.00, 'ETF'
WHERE NOT EXISTS (SELECT 1 FROM asset WHERE lower(ticker) = lower('QQQ'));

INSERT INTO asset (ticker, name, current_price, category)
SELECT 'XAU', 'Gold Spot', 2300.00, 'Commodity'
WHERE NOT EXISTS (SELECT 1 FROM asset WHERE lower(ticker) = lower('XAU'));

INSERT INTO asset (ticker, name, current_price, category)
SELECT 'USDT', 'Tether', 1.00, 'Stablecoin'
WHERE NOT EXISTS (SELECT 1 FROM asset WHERE lower(ticker) = lower('USDT'));

-- Investors
INSERT INTO investor (full_name, email, cash_balance)
SELECT 'Oleksa Skorokhoda', 'student@lpnu.ua', 50000.00
WHERE NOT EXISTS (SELECT 1 FROM investor WHERE lower(email) = lower('student@lpnu.ua'));

INSERT INTO investor (full_name, email, cash_balance)
SELECT 'Maria Investor', 'maria.test@gmail.com', 150000.00
WHERE NOT EXISTS (SELECT 1 FROM investor WHERE lower(email) = lower('maria.test@gmail.com'));

INSERT INTO investor (full_name, email, cash_balance)
SELECT 'Crypto Enthusiast', 'whale@crypto.io', 1000000.00
WHERE NOT EXISTS (SELECT 1 FROM investor WHERE lower(email) = lower('whale@crypto.io'));

INSERT INTO investor (full_name, email, cash_balance)
SELECT 'Andriy Novachok', 'beginner@ukr.net', 500.00
WHERE NOT EXISTS (SELECT 1 FROM investor WHERE lower(email) = lower('beginner@ukr.net'));

-- Portfolio holdings
INSERT INTO investor_portfolio (investor_id, asset_id, quantity)
SELECT i.id, a.id, 10.0
FROM investor i, asset a
WHERE lower(i.email) = lower('student@lpnu.ua')
  AND lower(a.ticker) = lower('AAPL')
  AND NOT EXISTS (
      SELECT 1
      FROM investor_portfolio ip
      WHERE ip.investor_id = i.id AND ip.asset_id = a.id
  );

INSERT INTO investor_portfolio (investor_id, asset_id, quantity)
SELECT i.id, a.id, 0.5
FROM investor i, asset a
WHERE lower(i.email) = lower('student@lpnu.ua')
  AND lower(a.ticker) = lower('BTC')
  AND NOT EXISTS (
      SELECT 1
      FROM investor_portfolio ip
      WHERE ip.investor_id = i.id AND ip.asset_id = a.id
  );

INSERT INTO investor_portfolio (investor_id, asset_id, quantity)
SELECT i.id, a.id, 100.0
FROM investor i, asset a
WHERE lower(i.email) = lower('whale@crypto.io')
  AND lower(a.ticker) = lower('USDT')
  AND NOT EXISTS (
      SELECT 1
      FROM investor_portfolio ip
      WHERE ip.investor_id = i.id AND ip.asset_id = a.id
  );

-- Operations
INSERT INTO operations (type, quantity, price_at_operation, timestamp, investor_id, asset_id)
SELECT 'BUY', 10.0, 185.20, CURRENT_TIMESTAMP, i.id, a.id
FROM investor i, asset a
WHERE lower(i.email) = lower('student@lpnu.ua')
  AND lower(a.ticker) = lower('AAPL')
  AND NOT EXISTS (
      SELECT 1 FROM operations o
      WHERE o.investor_id = i.id
        AND o.asset_id = a.id
        AND o.type = 'BUY'
        AND o.quantity = 10.0
        AND o.price_at_operation = 185.20
  );

INSERT INTO operations (type, quantity, price_at_operation, timestamp, investor_id, asset_id)
SELECT 'BUY', 0.5, 65000.00, CURRENT_TIMESTAMP, i.id, a.id
FROM investor i, asset a
WHERE lower(i.email) = lower('student@lpnu.ua')
  AND lower(a.ticker) = lower('BTC')
  AND NOT EXISTS (
      SELECT 1 FROM operations o
      WHERE o.investor_id = i.id
        AND o.asset_id = a.id
        AND o.type = 'BUY'
        AND o.quantity = 0.5
        AND o.price_at_operation = 65000.00
  );

INSERT INTO operations (type, quantity, price_at_operation, timestamp, investor_id, asset_id)
SELECT 'BUY', 100.0, 1.00, CURRENT_TIMESTAMP, i.id, a.id
FROM investor i, asset a
WHERE lower(i.email) = lower('whale@crypto.io')
  AND lower(a.ticker) = lower('USDT')
  AND NOT EXISTS (
      SELECT 1 FROM operations o
      WHERE o.investor_id = i.id
        AND o.asset_id = a.id
        AND o.type = 'BUY'
        AND o.quantity = 100.0
        AND o.price_at_operation = 1.00
  );

INSERT INTO operations (type, quantity, price_at_operation, timestamp, investor_id, asset_id)
SELECT 'SELL', 2.0, 190.00, CURRENT_TIMESTAMP, i.id, a.id
FROM investor i, asset a
WHERE lower(i.email) = lower('student@lpnu.ua')
  AND lower(a.ticker) = lower('AAPL')
  AND NOT EXISTS (
      SELECT 1 FROM operations o
      WHERE o.investor_id = i.id
        AND o.asset_id = a.id
        AND o.type = 'SELL'
        AND o.quantity = 2.0
        AND o.price_at_operation = 190.00
  );
