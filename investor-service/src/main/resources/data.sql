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
