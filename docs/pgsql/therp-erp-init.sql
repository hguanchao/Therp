-- Therp ERP 演示初始化数据（PostgreSQL 16）
-- 依赖 therp-erp.sql 已执行；脚本可重复执行

BEGIN;

INSERT INTO ep_company (id, code, name, tax_no, status, address, remark)
VALUES (1, 'DEMO', '演示连锁零售有限公司', '91310000DEMO0001', 1, '上海市浦东新区演示路 1 号', '演示公司')
ON CONFLICT (id) DO NOTHING;

INSERT INTO ep_store (id, company_id, code, name, price_group, status, address, contact_name, contact_phone)
VALUES (1, 1, 'S001', '演示门店', 'DEFAULT', 1, '上海市浦东新区演示路 88 号', '张店长', '13800000000')
ON CONFLICT (id) DO NOTHING;

INSERT INTO md_warehouse (id, company_id, code, name, warehouse_type, store_id, allow_negative_stock, status, address)
VALUES (1, 1, 'WH001', '演示配送仓', 1, NULL, 0, 1, '上海市浦东新区物流园 1 号'),
       (2, 1, 'WH001-S001', '演示门店仓', 2, 1, 0, 1, '上海市浦东新区演示路 88 号')
ON CONFLICT (id) DO NOTHING;

INSERT INTO md_product (id, code, name, generic_name, spec, dosage_form, manufacturer, approval_no,
                        prescription_type, storage_condition, unit, tax_rate, batch_managed,
                        expiry_warn_days, status, remark)
VALUES (1, 'P0001', '演示商品', '演示通用名', '10mg*20片', '片剂', '演示制药有限公司', '国药准字H00000001',
        2, '常温', '盒', 13.00, 1, 30, 1, '演示商品')
ON CONFLICT (id) DO NOTHING;

INSERT INTO md_product_barcode (id, product_id, barcode, unit, conversion_rate, status)
VALUES (1, 1, '6900000000001', '盒', 1, 1)
ON CONFLICT (id) DO NOTHING;

INSERT INTO md_supplier (id, code, name, tax_no, contact_name, contact_phone, payment_days,
                         qualification_expiry_date, status, address, remark)
VALUES (1, 'SUP001', '演示供应商有限公司', '91310000SUP00001', '李经理', '13900000000', 30,
        DATE '2030-12-31', 1, '上海市嘉定区供应路 1 号', '演示供应商')
ON CONFLICT (id) DO NOTHING;

INSERT INTO md_store_product (id, company_id, store_id, product_id, retail_price,
                              effective_start, effective_end, status)
VALUES (1, 1, 1, 1, 20.0000, now(), NULL, 1)
ON CONFLICT (id) DO NOTHING;

INSERT INTO fin_account (id, company_id, code, name, category, direction, is_leaf, status)
VALUES (101, 1, '1001', '库存现金', 1, 1, 1, 1),
       (102, 1, '1002', '银行存款', 1, 1, 1, 1),
       (103, 1, '1012', '其他货币资金', 1, 1, 1, 1),
       (104, 1, '1405', '库存商品', 1, 1, 1, 1),
       (105, 1, '1901', '待处理财产损溢', 1, 1, 1, 1),
       (106, 1, '2202', '应付账款—暂估', 2, 2, 1, 1),
       (107, 1, '222101', '应交税费—应交增值税（销项税额）', 2, 2, 1, 1),
       (108, 1, '22210101', '应交税费—待认证进项税额', 2, 1, 1, 1),
       (109, 1, '6001', '主营业务收入', 5, 2, 1, 1),
       (110, 1, '6401', '主营业务成本', 4, 1, 1, 1)
ON CONFLICT (id) DO NOTHING;

INSERT INTO fin_rule (id, company_id, biz_type, debit_account_id, credit_account_id, status, remark)
VALUES (201, 1, 1, 104, 106, 1, '采购入库暂估'),
       (202, 1, 2, 101, 109, 1, '销售收款'),
       (203, 1, 3, 110, 104, 1, '销售成本结转'),
       (204, 1, 4, 105, 101, 1, '现金长短款'),
       (205, 1, 5, 102, 103, 1, '支付渠道差异')
ON CONFLICT (id) DO NOTHING;

INSERT INTO inv_batch (id, company_id, warehouse_id, product_id, batch_no,
                       production_date, expiry_date, status)
VALUES (1, 1, 1, 1, 'D20261201', DATE '2026-01-01', DATE '2028-12-31', 1),
       (2, 1, 2, 1, 'S20261201', DATE '2026-01-01', DATE '2028-12-31', 1)
ON CONFLICT (id) DO NOTHING;

INSERT INTO inv_balance (id, company_id, warehouse_id, product_id, batch_id, stock_status,
                         qty, locked_qty, unit_cost, amount, version)
VALUES (1, 1, 1, 1, 1, 1, 500.0000, 0, 10.0000, 5000.0000, 0),
       (2, 1, 2, 1, 2, 1, 100.0000, 0, 10.0000, 1000.0000, 0)
ON CONFLICT (id) DO NOTHING;

COMMIT;
