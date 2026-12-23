-- 支付幂等/状态机需要的表结构变更（只改已有 orders 表，不新增表）
-- 执行一次即可。
ALTER TABLE orders
    MODIFY COLUMN number VARCHAR(50) NOT NULL COMMENT '订单号',
    ADD COLUMN transaction_id VARCHAR(64) NULL COMMENT '微信支付交易号（唯一）' AFTER pay_status,
    ADD UNIQUE KEY uk_orders_number (number),
    ADD UNIQUE KEY uk_orders_transaction_id (transaction_id),
    ADD INDEX idx_orders_pay_reconcile (status, pay_status, order_time);
