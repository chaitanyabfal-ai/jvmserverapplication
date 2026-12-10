CREATE TABLE IF NOT EXISTS demo_records (
    id INT AUTO_INCREMENT PRIMARY KEY,
    record_name VARCHAR(100) NOT NULL,
    record_type VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO demo_records (record_name, record_type)
SELECT 'morning-batch', 'batch-job'
WHERE NOT EXISTS (SELECT 1 FROM demo_records WHERE record_name = 'morning-batch');

INSERT INTO demo_records (record_name, record_type)
SELECT 'payments-settlement', 'transaction'
WHERE NOT EXISTS (SELECT 1 FROM demo_records WHERE record_name = 'payments-settlement');

INSERT INTO demo_records (record_name, record_type)
SELECT 'liquidity-report', 'report'
WHERE NOT EXISTS (SELECT 1 FROM demo_records WHERE record_name = 'liquidity-report');
