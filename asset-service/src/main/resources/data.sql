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
