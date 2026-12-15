-- Therp 连锁零售 ERP 初始化与演示数据（PostgreSQL 16）
-- 依赖 therp-schema.sql 已执行；脚本可重复执行。
-- 包含系统基础配置、默认角色菜单、ERP 演示主数据和期初库存。
-- 默认租户：000000（与 SysConst.DEFAULT_TENANT 一致，不做多租户）。
-- 默认账号：admin / 123456（密码为 BCrypt 哈希，与 CryptoUtil 校验规则一致）。

BEGIN;

INSERT INTO sys_tenant (id, code, name, status, create_user, create_time, update_user, update_time, is_deleted)
VALUES (1, '000000', '默认租户', 1, 1, TIMESTAMPTZ '2026-12-14 00:00:00+08', 1, TIMESTAMPTZ '2026-12-14 00:00:00+08', 0)
ON CONFLICT (id) DO UPDATE
SET code = EXCLUDED.code,
    name = EXCLUDED.name,
    status = EXCLUDED.status;

INSERT INTO sys_config (id, tenant_id, name, code, value, is_internal,
                        create_user, create_time, update_user, update_time, is_deleted)
VALUES (1, '000000', '默认密码', 'SYS_DEFAULT_PASSWORD', '123456', 1, 1, NOW(), 1, NOW(), 0),
       (2, '000000', '登录验证码开关', 'SYS_LOGIN_CAPTCHA_ENABLED', 'true', 1, 1, NOW(), 1, NOW(), 0),
       (3, '000000', '报表同步导出上限', 'ERP_REPORT_EXPORT_MAX_ROWS', '10000', 1, 1, NOW(), 1, NOW(), 0),
       (4, '000000', 'AI 场景开关', 'AI_SCENE_ENABLED', 'false', 1, 1, NOW(), 1, NOW(), 0),
       (5, '000000', '离线销售支付方式', 'ERP_OFFLINE_PAYMENT_METHOD', 'CASH', 1, 1, NOW(), 1, NOW(), 0),
       (6, '000000', '采购收货容差数量', 'ERP_PURCHASE_RECEIPT_TOLERANCE', '0', 1, 1, NOW(), 1, NOW(), 0),
       (7, '000000', '门店收货差异审批阈值', 'ERP_STORE_RECEIPT_DIFF_THRESHOLD', '0', 1, 1, NOW(), 1, NOW(), 0),
       (8, '000000', 'AI 每日调用上限', 'AI_DAILY_LIMIT', '1000', 1, 1, NOW(), 1, NOW(), 0),
       (9, '000000', '凭证自动过账开关', 'ERP_VOUCHER_AUTO_POST', 'true', 1, 1, NOW(), 1, NOW(), 0)
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_dept (id, tenant_id, parent_id, ancestors, code, name, status, sort,
                      create_user, create_time, update_user, update_time, is_deleted)
VALUES (101, '000000', 0, NULL, 'HQ', '总部', 1, 1, 1, NOW(), 1, NOW(), 0),
       (102, '000000', 101, '101', 'PUR', '采购部', 1, 1, 1, NOW(), 1, NOW(), 0),
       (103, '000000', 101, '101', 'OPS', '运营部', 1, 2, 1, NOW(), 1, NOW(), 0),
       (104, '000000', 101, '101', 'FIN', '财务部', 1, 3, 1, NOW(), 1, NOW(), 0),
       (105, '000000', 101, '101', 'IT', '信息部', 1, 4, 1, NOW(), 1, NOW(), 0),
       (106, '000000', 101, '101', 'DC', '配送仓', 1, 5, 1, NOW(), 1, NOW(), 0),
       (107, '000000', 101, '101', 'STORE', '门店', 1, 6, 1, NOW(), 1, NOW(), 0),
       (1, '000000', 101, '101', 'DEMO', '演示连锁零售有限公司', 1, 1, 1, NOW(), 1, NOW(), 0),
       (1000000000000000001, '000000', 1, '101,1', 'S001', '演示门店', 1, 1, 1, NOW(), 1, NOW(), 0)
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_dict (id, tenant_id, parent_id, code, label, value, sort,
                      create_user, create_time, update_user, update_time, is_deleted)
VALUES (201, '000000', 0, 'SYS_DISABLE', '禁用状态', NULL, 1, 1, NOW(), 1, NOW(), 0),
       (202, '000000', 201, 'SYS_DISABLE', '正常', '1', 1, 1, NOW(), 1, NOW(), 0),
       (203, '000000', 201, 'SYS_DISABLE', '禁用', '0', 2, 1, NOW(), 1, NOW(), 0),
       (211, '000000', 0, 'ERP_PAYMENT_METHOD', '支付方式', NULL, 2, 1, NOW(), 1, NOW(), 0),
       (212, '000000', 211, 'ERP_PAYMENT_METHOD', '现金', '1', 1, 1, NOW(), 1, NOW(), 0),
       (213, '000000', 211, 'ERP_PAYMENT_METHOD', '微信', '2', 2, 1, NOW(), 1, NOW(), 0),
       (214, '000000', 211, 'ERP_PAYMENT_METHOD', '支付宝', '3', 3, 1, NOW(), 1, NOW(), 0),
       (221, '000000', 0, 'ERP_DIFF_REASON', '差异原因', NULL, 3, 1, NOW(), 1, NOW(), 0),
       (222, '000000', 221, 'ERP_DIFF_REASON', '现金长短款', '1', 1, 1, NOW(), 1, NOW(), 0),
       (223, '000000', 221, 'ERP_DIFF_REASON', '支付渠道差异', '2', 2, 1, NOW(), 1, NOW(), 0),
       (224, '000000', 221, 'ERP_DIFF_REASON', '收货数量差异', '3', 3, 1, NOW(), 1, NOW(), 0),
       (231, '000000', 0, 'ERP_DOC_STATUS', '单据状态', NULL, 4, 1, NOW(), 1, NOW(), 0),
       (232, '000000', 231, 'ERP_DOC_STATUS', '草稿', 'DRAFT', 1, 1, NOW(), 1, NOW(), 0),
       (233, '000000', 231, 'ERP_DOC_STATUS', '待审批', 'PENDING', 2, 1, NOW(), 1, NOW(), 0),
       (234, '000000', 231, 'ERP_DOC_STATUS', '已审批', 'APPROVED', 3, 1, NOW(), 1, NOW(), 0),
       (235, '000000', 231, 'ERP_DOC_STATUS', '已过账', 'POSTED', 4, 1, NOW(), 1, NOW(), 0),
       (236, '000000', 231, 'ERP_DOC_STATUS', '已取消', 'CANCELLED', 5, 1, NOW(), 1, NOW(), 0)
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_post (id, tenant_id, code, name, status, sort,
                      create_user, create_time, update_user, update_time, is_deleted)
VALUES (301, '000000', 'BUYER', '采购员', 1, 1, 1, NOW(), 1, NOW(), 0),
       (302, '000000', 'STORE_MANAGER', '门店店长', 1, 2, 1, NOW(), 1, NOW(), 0),
       (303, '000000', 'CASHIER', '收银员', 1, 3, 1, NOW(), 1, NOW(), 0),
       (304, '000000', 'WAREHOUSE_KEEPER', '仓库管理员', 1, 4, 1, NOW(), 1, NOW(), 0),
       (305, '000000', 'FINANCE', '财务专员', 1, 5, 1, NOW(), 1, NOW(), 0),
       (306, '000000', 'FINANCE_MANAGER', '财务主管', 1, 6, 1, NOW(), 1, NOW(), 0),
       (307, '000000', 'OPS_MANAGER', '运营主管', 1, 7, 1, NOW(), 1, NOW(), 0),
       (308, '000000', 'SYSTEM_ADMIN', '系统管理员', 1, 8, 1, NOW(), 1, NOW(), 0),
       (309, '000000', 'AI_ADMIN', 'AI 管理员', 1, 9, 1, NOW(), 1, NOW(), 0)
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_region (id, parent_id, code, name, sort, status,
                        create_user, create_time, update_user, update_time, is_deleted)
VALUES (1, 0, 'HQ', '总部', 1, 1, 1, NOW(), 1, NOW(), 0),
       (2, 1, 'EAST', '华东区域', 1, 1, 1, NOW(), 1, NOW(), 0),
       (3, 2, 'SH', '上海', 1, 1, 1, NOW(), 1, NOW(), 0)
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_role (id, tenant_id, code, name, status, data_scope, sort, remark,
                      create_user, create_time, update_user, update_time, is_deleted)
VALUES (0, '000000', 'admin', '超级管理员', 1, 1, 1, '系统内置超级管理员',
        1, TIMESTAMPTZ '2026-12-14 00:00:00+08',
        1, TIMESTAMPTZ '2026-12-14 00:00:00+08', 0),
       (401, '000000', 'buyer', '采购员', 1, 5, 2, '采购订单与收货跟踪',
        1, NOW(), 1, NOW(), 0),
       (402, '000000', 'store_manager', '门店店长', 1, 3, 3, '补货、收货、日结与门店报表',
        1, NOW(), 1, NOW(), 0),
       (403, '000000', 'cashier', '收银员', 1, 5, 4, 'POS 开班、销售与退货',
        1, NOW(), 1, NOW(), 0),
       (404, '000000', 'warehouse_keeper', '仓库管理员', 1, 5, 5, '库存与调拨出库',
        1, NOW(), 1, NOW(), 0),
       (405, '000000', 'finance', '财务专员', 1, 5, 6, '凭证查看与期间维护',
        1, NOW(), 1, NOW(), 0),
       (406, '000000', 'finance_manager', '财务主管', 1, 1, 7, '差异审批、凭证过账与反结账',
        1, NOW(), 1, NOW(), 0),
       (407, '000000', 'ops_manager', '运营主管', 1, 1, 8, '补货审批与经营分析',
        1, NOW(), 1, NOW(), 0),
       (408, '000000', 'system_admin', '系统管理员', 1, 1, 9, '用户、角色、菜单、参数与审计',
        1, NOW(), 1, NOW(), 0),
       (409, '000000', 'ai_admin', 'AI 管理员', 1, 1, 10, 'AI 调用审计与反馈统计',
        1, NOW(), 1, NOW(), 0)
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_menu (id, tenant_id, parent_id, name, type, icon, path, component, perms,
                      is_show, is_frame, is_cache, status, sort,
                      create_user, create_time, update_user, update_time, is_deleted)
VALUES
-- 主数据
(1010000000000000001, '000000', 0, '主数据', 0, 'Setting', '/masterdata', NULL, NULL, 1, 0, 1, 1, 10, 0, NOW(), 0, NOW(), 0),
(1010000000000000002, '000000', 1010000000000000001, '公司档案', 1, NULL, 'companies', 'CrudView', 'masterdata:company:pageList', 1, 0, 1, 1, 1, 0, NOW(), 0, NOW(), 0),
(1010000000000000003, '000000', 1010000000000000001, '商品档案', 1, NULL, 'products', 'CrudView', 'masterdata:product:pageList', 1, 0, 1, 1, 2, 0, NOW(), 0, NOW(), 0),
(1010000000000000004, '000000', 1010000000000000001, '门店档案', 1, NULL, 'stores', 'CrudView', 'masterdata:store:pageList', 1, 0, 1, 1, 3, 0, NOW(), 0, NOW(), 0),
(1010000000000000005, '000000', 1010000000000000001, '供应商', 1, NULL, 'suppliers', 'CrudView', 'masterdata:supplier:pageList', 1, 0, 1, 1, 4, 0, NOW(), 0, NOW(), 0),
(1010000000000000006, '000000', 1010000000000000001, '仓库', 1, NULL, 'warehouses', 'CrudView', 'masterdata:warehouse:pageList', 1, 0, 1, 1, 5, 0, NOW(), 0, NOW(), 0),
(1010000000000000007, '000000', 1010000000000000001, '门店商品', 1, NULL, 'store-products', 'CrudView', 'masterdata:storeProduct:pageList', 1, 0, 1, 1, 6, 0, NOW(), 0, NOW(), 0),
(1010000000000000008, '000000', 1010000000000000001, '商品条码', 1, NULL, 'product-barcodes', 'CrudView', 'masterdata:productBarcode:pageList', 1, 0, 1, 1, 7, 0, NOW(), 0, NOW(), 0),
(1010000000000000009, '000000', 1010000000000000001, '调价审批', 1, NULL, 'price-changes', 'PriceChangeView', 'masterdata:priceChange:pageList', 1, 0, 1, 1, 8, 0, NOW(), 0, NOW(), 0),
(1010000000000000038, '000000', 1010000000000000001, '期初库存导入', 1, NULL, 'masterdata/initial-stock', 'InitialStockView', 'masterdata:storeProduct:save', 1, 0, 1, 1, 9, 0, NOW(), 0, NOW(), 0),
(1010000000000000039, '000000', 1010000000000000001, '库存调整', 1, NULL, 'inventory/adjustments', 'InventoryAdjustmentView', 'inventory:adjust:pageList', 1, 0, 1, 1, 10, 0, NOW(), 0, NOW(), 0),
-- 采购与补货
(1010000000000000010, '000000', 0, '采购与补货', 0, 'ShoppingCart', '/purchase', NULL, NULL, 1, 0, 1, 1, 20, 0, NOW(), 0, NOW(), 0),
(1010000000000000011, '000000', 1010000000000000010, '采购订单', 1, NULL, 'purchase/orders', 'PurchaseOrderView', 'purchase:order:pageList', 1, 0, 1, 1, 1, 0, NOW(), 0, NOW(), 0),
(1010000000000000012, '000000', 1010000000000000010, '采购收货', 1, NULL, 'purchase/receipts', 'PurchaseReceiptView', 'purchase:receipt:pageList', 1, 0, 1, 1, 2, 0, NOW(), 0, NOW(), 0),
(1010000000000000013, '000000', 1010000000000000010, '补货申请', 1, NULL, 'replenishment/requests', 'ReplenishmentView', 'replenishment:request:pageList', 1, 0, 1, 1, 3, 0, NOW(), 0, NOW(), 0),
(1010000000000000014, '000000', 1010000000000000010, '门店收货', 1, NULL, 'replenishment/store-receipts', 'StoreReceiptView', 'replenishment:receipt:pageList', 1, 0, 1, 1, 4, 0, NOW(), 0, NOW(), 0),
(1010000000000000015, '000000', 1010000000000000010, '库存调拨/在途', 1, NULL, 'replenishment/transfers', 'TransferView', 'replenishment:transfer:pageList', 1, 0, 1, 1, 5, 0, NOW(), 0, NOW(), 0),
-- 运营
(1010000000000000016, '000000', 0, '运营', 0, 'Monitor', '/operations', NULL, NULL, 1, 0, 1, 1, 30, 0, NOW(), 0, NOW(), 0),
(1010000000000000017, '000000', 1010000000000000016, 'POS 收银', 1, NULL, 'pos', 'PosView', 'pos:sale:create', 1, 0, 1, 1, 1, 0, NOW(), 0, NOW(), 0),
(1010000000000000018, '000000', 1010000000000000016, 'POS 销售单', 1, NULL, 'pos/sales', 'PosSalesView', 'pos:sale:pageList', 1, 0, 1, 1, 2, 0, NOW(), 0, NOW(), 0),
(1010000000000000019, '000000', 1010000000000000016, '日结对账', 1, NULL, 'settlements', 'SettlementView', 'settlement:pageList', 1, 0, 1, 1, 3, 0, NOW(), 0, NOW(), 0),
(1010000000000000020, '000000', 1010000000000000016, '门店报表', 1, NULL, 'reports', 'ReportView', 'report:store-sales', 1, 0, 1, 1, 4, 0, NOW(), 0, NOW(), 0),
(1010000000000000021, '000000', 1010000000000000016, 'AI 辅助', 1, NULL, 'ai', 'AiView', 'ai:report:query', 1, 0, 1, 1, 5, 0, NOW(), 0, NOW(), 0),
(1010000000000000022, '000000', 1010000000000000016, 'ERP 审计日志', 1, NULL, 'audit-logs', 'AuditLogView', 'platform:audit:pageList', 1, 0, 1, 1, 6, 0, NOW(), 0, NOW(), 0),
-- 财务
(1010000000000000023, '000000', 0, '财务', 0, 'Money', '/finance', NULL, NULL, 1, 0, 1, 1, 40, 0, NOW(), 0, NOW(), 0),
(1010000000000000024, '000000', 1010000000000000023, '会计科目', 1, NULL, 'finance/accounts', 'FinanceView', 'finance:account:pageList', 1, 0, 1, 1, 1, 0, NOW(), 0, NOW(), 0),
(1010000000000000025, '000000', 1010000000000000023, '会计凭证', 1, NULL, 'finance/vouchers', 'FinanceView', 'finance:voucher:pageList', 1, 0, 1, 1, 2, 0, NOW(), 0, NOW(), 0),
(1010000000000000026, '000000', 1010000000000000023, '记账规则', 1, NULL, 'finance/rules', 'FinanceView', 'finance:rule:pageList', 1, 0, 1, 1, 3, 0, NOW(), 0, NOW(), 0),
(1010000000000000027, '000000', 1010000000000000023, '会计期间', 1, NULL, 'finance/periods', 'FinanceView', 'finance:period:pageList', 1, 0, 1, 1, 4, 0, NOW(), 0, NOW(), 0),
-- 系统管理
(1010000000000000028, '000000', 0, '系统管理', 0, 'Tools', '/system', NULL, NULL, 1, 0, 1, 1, 50, 0, NOW(), 0, NOW(), 0),
(1010000000000000029, '000000', 1010000000000000028, '用户管理', 1, NULL, 'system/users', 'UserRoleView', 'system:user:pageList', 1, 0, 1, 1, 1, 0, NOW(), 0, NOW(), 0),
(1010000000000000030, '000000', 1010000000000000028, '角色管理', 1, NULL, 'system/roles', 'RoleMenuView', 'system:role:pageList', 1, 0, 1, 1, 2, 0, NOW(), 0, NOW(), 0),
(1010000000000000031, '000000', 1010000000000000028, '菜单管理', 1, NULL, 'system/menus', 'SystemTreeView', 'system:menu:treeList', 1, 0, 1, 1, 3, 0, NOW(), 0, NOW(), 0),
(1010000000000000032, '000000', 1010000000000000028, '参数配置', 1, NULL, 'system/configs', 'SystemCrudView', 'system:config:pageList', 1, 0, 1, 1, 4, 0, NOW(), 0, NOW(), 0),
(1010000000000000033, '000000', 1010000000000000028, '数据字典', 1, NULL, 'system/dicts', 'SystemTreeView', 'system:dict:treeList', 1, 0, 1, 1, 5, 0, NOW(), 0, NOW(), 0),
(1010000000000000034, '000000', 1010000000000000028, '部门管理', 1, NULL, 'system/depts', 'SystemCrudView', 'system:dept:pageList', 1, 0, 1, 1, 6, 0, NOW(), 0, NOW(), 0),
(1010000000000000035, '000000', 1010000000000000028, '岗位管理', 1, NULL, 'system/posts', 'SystemCrudView', 'system:post:pageList', 1, 0, 1, 1, 7, 0, NOW(), 0, NOW(), 0),
(1010000000000000036, '000000', 1010000000000000028, '区域管理', 1, NULL, 'system/regions', 'SystemTreeView', 'system:region:treeList', 1, 0, 1, 1, 8, 0, NOW(), 0, NOW(), 0),
(1010000000000000037, '000000', 1010000000000000028, '租户管理', 1, NULL, 'system/tenants', 'SystemCrudView', 'system:tenant:pageList', 1, 0, 1, 1, 9, 0, NOW(), 0, NOW(), 0)
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_role_menu (role_id, menu_id, create_user, create_time, update_user, update_time, is_deleted)
SELECT 0, id, 0, NOW(), 0, NOW(), 0 FROM sys_menu
WHERE tenant_id = '000000' AND is_deleted = 0
ON CONFLICT (role_id, menu_id) DO NOTHING;

INSERT INTO sys_role_menu (role_id, menu_id, create_user, create_time, update_user, update_time, is_deleted)
SELECT 402, id, 1, NOW(), 1, NOW(), 0 FROM sys_menu
WHERE tenant_id = '000000' AND is_deleted = 0 AND path IN ('reports', 'settlements')
ON CONFLICT (role_id, menu_id) DO NOTHING;

INSERT INTO sys_role_menu (role_id, menu_id, create_user, create_time, update_user, update_time, is_deleted)
SELECT 403, id, 1, NOW(), 1, NOW(), 0 FROM sys_menu
WHERE tenant_id = '000000' AND is_deleted = 0 AND path = 'pos'
ON CONFLICT (role_id, menu_id) DO NOTHING;

INSERT INTO sys_role_menu (role_id, menu_id, create_user, create_time, update_user, update_time, is_deleted)
SELECT 405, id, 1, NOW(), 1, NOW(), 0 FROM sys_menu
WHERE tenant_id = '000000' AND is_deleted = 0 AND (path LIKE 'finance/%' OR path = 'reports')
ON CONFLICT (role_id, menu_id) DO NOTHING;

INSERT INTO sys_role_menu (role_id, menu_id, create_user, create_time, update_user, update_time, is_deleted)
SELECT 407, id, 1, NOW(), 1, NOW(), 0 FROM sys_menu
WHERE tenant_id = '000000' AND is_deleted = 0 AND (path LIKE 'replenishment/%' OR path = 'reports')
ON CONFLICT (role_id, menu_id) DO NOTHING;

INSERT INTO sys_role_menu (role_id, menu_id, create_user, create_time, update_user, update_time, is_deleted)
SELECT 408, id, 1, NOW(), 1, NOW(), 0 FROM sys_menu
WHERE tenant_id = '000000' AND is_deleted = 0 AND path LIKE 'system/%'
ON CONFLICT (role_id, menu_id) DO NOTHING;

INSERT INTO sys_role_menu (role_id, menu_id, create_user, create_time, update_user, update_time, is_deleted)
SELECT 409, id, 1, NOW(), 1, NOW(), 0 FROM sys_menu
WHERE tenant_id = '000000' AND is_deleted = 0 AND path = 'ai'
ON CONFLICT (role_id, menu_id) DO NOTHING;

INSERT INTO sys_user (id, tenant_id, account, password, nickname, avatar, email, phone,
                      birthday, gender, address, is_super, status, dept_id, post_id, oauth_id,
                      create_user, create_time, update_user, update_time, is_deleted)
VALUES (1, '000000', 'admin',
        '$2a$10$FVp3oZZw.ZieFANbGZIqxONAx84lS9/lxGJBs7lcUEXMskwtS3Z6S',
        '超级管理员', NULL, NULL, NULL, NULL, 1, NULL, 1, 1,
        NULL, NULL, NULL, 1, TIMESTAMPTZ '2026-12-14 00:00:00+08',
        1, TIMESTAMPTZ '2026-12-14 00:00:00+08', 0)
ON CONFLICT (id) DO UPDATE
SET tenant_id = EXCLUDED.tenant_id,
    account = EXCLUDED.account,
    nickname = EXCLUDED.nickname,
    password = EXCLUDED.password,
    is_super = EXCLUDED.is_super,
    status = EXCLUDED.status,
    is_deleted = EXCLUDED.is_deleted;

INSERT INTO sys_user_role (user_id, role_id, create_user, create_time, update_user, update_time, is_deleted)
VALUES (1, 0, 1, NOW(), 1, NOW(), 0)
ON CONFLICT (user_id, role_id) DO NOTHING;

INSERT INTO sys_role_dept (role_id, dept_id, create_user, create_time, update_user, update_time, is_deleted)
SELECT 402, id, 1, NOW(), 1, NOW(), 0 FROM sys_dept
WHERE tenant_id = '000000' AND is_deleted = 0 AND code IN ('DEMO', 'S001')
ON CONFLICT (role_id, dept_id) DO NOTHING;

COMMIT;

-- 按钮级权限与默认角色授权
BEGIN;

INSERT INTO sys_menu (id, tenant_id, parent_id, name, type, icon, path, component, perms,
                      is_show, is_frame, is_cache, status, sort,
                      create_user, create_time, update_user, update_time, is_deleted)
SELECT v.id, '000000', p.parent_id, v.name, 2, NULL, NULL, NULL, v.perms,
       0, 0, 0, 1, 99, 0, NOW(), 0, NOW(), 0
FROM (VALUES
    (1010000000000001001, 2, '公司维护', 'masterdata:company:save'),
    (1010000000000001002, 2, '公司删除', 'masterdata:company:deleted'),
    (1010000000000001003, 3, '商品维护', 'masterdata:product:save'),
    (1010000000000001004, 3, '商品删除', 'masterdata:product:deleted'),
    (1010000000000001005, 4, '门店维护', 'masterdata:store:save'),
    (1010000000000001006, 4, '门店删除', 'masterdata:store:deleted'),
    (1010000000000001007, 5, '供应商维护', 'masterdata:supplier:save'),
    (1010000000000001008, 5, '供应商删除', 'masterdata:supplier:deleted'),
    (1010000000000001009, 6, '仓库维护', 'masterdata:warehouse:save'),
    (1010000000000001010, 6, '仓库删除', 'masterdata:warehouse:deleted'),
    (1010000000000001011, 7, '门店商品维护', 'masterdata:storeProduct:save'),
    (1010000000000001012, 7, '门店商品删除', 'masterdata:storeProduct:deleted'),
    (1010000000000001013, 8, '商品条码维护', 'masterdata:productBarcode:save'),
    (1010000000000001014, 8, '商品条码删除', 'masterdata:productBarcode:deleted'),
    (1010000000000001015, 9, '调价保存', 'masterdata:priceChange:save'),
    (1010000000000001016, 9, '调价提交', 'masterdata:priceChange:submit'),
    (1010000000000001017, 9, '调价审批', 'masterdata:priceChange:approve'),
    (1010000000000001018, 9, '调价取消', 'masterdata:priceChange:cancel'),
    (1010000000000001019, 9, '调价详情', 'masterdata:priceChange:detail'),

    (1010000000000001020, 11, '采购订单维护', 'purchase:order:save'),
    (1010000000000001021, 11, '采购订单提交', 'purchase:order:submit'),
    (1010000000000001022, 11, '采购订单审批', 'purchase:order:approve'),
    (1010000000000001023, 11, '采购订单作废', 'purchase:order:cancel'),
    (1010000000000001024, 11, '采购订单详情', 'purchase:order:detail'),
    (1010000000000001025, 12, '采购收货维护', 'purchase:receipt:save'),
    (1010000000000001026, 12, '采购过账', 'purchase:receipt:post'),
    (1010000000000001027, 12, '采购收货取消', 'purchase:receipt:cancel'),
    (1010000000000001028, 12, '采购收货红冲', 'purchase:receipt:reverse'),
    (1010000000000001029, 12, '采购收货详情', 'purchase:receipt:detail'),
    (1010000000000001030, 13, '补货申请维护', 'replenishment:request:save'),
    (1010000000000001031, 13, '补货申请提交', 'replenishment:request:submit'),
    (1010000000000001032, 13, '补货审批', 'replenishment:request:approve'),
    (1010000000000001033, 13, '补货出库', 'replenishment:request:ship'),
    (1010000000000001034, 13, '补货详情', 'replenishment:request:detail'),
    (1010000000000001035, 14, '门店收货维护', 'replenishment:receipt:save'),
    (1010000000000001036, 14, '门店收货确认', 'replenishment:receipt:confirm'),
    (1010000000000001037, 14, '收货差异审批', 'replenishment:receipt:approve'),
    (1010000000000001038, 14, '门店收货详情', 'replenishment:receipt:detail'),
    (1010000000000001039, 15, '调拨详情', 'replenishment:transfer:detail'),
    (1010000000000001040, 15, '在途查询', 'replenishment:transfer:inTransit'),

    (1010000000000001041, 17, '开班', 'pos:shift:open'),
    (1010000000000001042, 17, '关班', 'pos:shift:close'),
    (1010000000000001043, 17, 'POS 商品查询', 'pos:product:query'),
    (1010000000000001044, 17, 'POS 库存查询', 'pos:stock:query'),
    (1010000000000001045, 17, 'POS 销售', 'pos:sale:create'),
    (1010000000000001046, 17, 'POS 退货', 'pos:sale:return'),
    (1010000000000001047, 17, 'POS 离线同步', 'pos:sale:sync'),
    (1010000000000001048, 18, 'POS 销售详情', 'pos:sale:detail'),
    (1010000000000001049, 18, 'POS 冲突处理', 'pos:sale:resolve'),
    (1010000000000001050, 19, '日结创建', 'settlement:create'),
    (1010000000000001051, 19, '日结对账', 'settlement:reconcile'),
    (1010000000000001052, 19, '日结差异审批', 'settlement:approve'),
    (1010000000000001053, 19, '日结确认', 'settlement:confirm'),
    (1010000000000001054, 19, '反结账', 'settlement:reopen'),
    (1010000000000001055, 19, '日结详情', 'settlement:detail'),
    (1010000000000001056, 19, '支付流水导入', 'settlement:statement:import'),
    (1010000000000001057, 19, '支付流水查询', 'settlement:statement:list'),
    (1010000000000001058, 20, '门店销售报表', 'report:store-sales'),
    (1010000000000001059, 20, '商品销售报表', 'report:product-sales'),
    (1010000000000001060, 20, '库存报表', 'report:store-inventory'),
    (1010000000000001061, 20, '补货报表', 'report:replenishment'),
    (1010000000000001062, 20, '日结报表', 'report:daily-settlement'),
    (1010000000000001063, 20, '毛利报表', 'report:store-profit'),
    (1010000000000001064, 20, '报表导出', 'report:export'),
    (1010000000000001065, 21, '收货识别', 'ai:receipt:extract'),
    (1010000000000001066, 21, '补货建议', 'ai:replenishment:suggest'),
    (1010000000000001067, 21, '日结异常检测', 'ai:settlement:detect'),
    (1010000000000001068, 21, '报表问数', 'ai:report:query'),
    (1010000000000001069, 21, '凭证建议', 'ai:voucher:suggest'),
    (1010000000000001070, 21, '采纳建议', 'ai:suggestion:accept'),
    (1010000000000001071, 21, '拒绝建议', 'ai:suggestion:reject'),
    (1010000000000001072, 21, 'AI 反馈', 'ai:feedback:submit'),
    (1010000000000001073, 21, 'AI 日志查询', 'ai:call-log:pageList'),

    (1010000000000001074, 24, '科目维护', 'finance:account:save'),
    (1010000000000001075, 24, '科目删除', 'finance:account:deleted'),
    (1010000000000001076, 25, '凭证详情', 'finance:voucher:detail'),
    (1010000000000001077, 25, '凭证过账', 'finance:voucher:post'),
    (1010000000000001078, 25, '凭证红冲', 'finance:voucher:reverse'),
    (1010000000000001079, 26, '规则维护', 'finance:rule:save'),
    (1010000000000001080, 26, '规则删除', 'finance:rule:deleted'),
    (1010000000000001081, 27, '开启期间', 'finance:period:open'),
    (1010000000000001082, 27, '关闭期间', 'finance:period:close'),

    (1010000000000001083, 29, '用户维护', 'system:user:save'),
    (1010000000000001084, 29, '用户删除', 'system:user:deleted'),
    (1010000000000001085, 29, '重置密码', 'system:user:resetPassword'),
    (1010000000000001086, 29, '用户角色授权', 'system:user:authorizeRole'),
    (1010000000000001087, 30, '角色维护', 'system:role:save'),
    (1010000000000001088, 30, '角色删除', 'system:role:deleted'),
    (1010000000000001089, 30, '菜单授权', 'system:role:authorizeMenu'),
    (1010000000000001090, 31, '菜单维护', 'system:menu:save'),
    (1010000000000001091, 31, '菜单删除', 'system:menu:deleted'),
    (1010000000000001092, 32, '参数维护', 'system:config:save'),
    (1010000000000001093, 32, '参数删除', 'system:config:deleted'),
    (1010000000000001094, 33, '字典维护', 'system:dict:save'),
    (1010000000000001095, 33, '字典删除', 'system:dict:deleted'),
    (1010000000000001096, 34, '部门维护', 'system:dept:save'),
    (1010000000000001097, 34, '部门删除', 'system:dept:deleted'),
    (1010000000000001098, 35, '岗位维护', 'system:post:save'),
    (1010000000000001099, 35, '岗位删除', 'system:post:deleted'),
    (1010000000000001100, 36, '区域维护', 'system:region:save'),
    (1010000000000001101, 36, '区域删除', 'system:region:deleted'),
    (1010000000000001102, 37, '租户维护', 'system:tenant:save'),
    (1010000000000001103, 37, '租户删除', 'system:tenant:deleted'),
    (1010000000000001104, 34, '部门树查询', 'system:dept:treeList'),
    (1010000000000001105, 34, '部门详情', 'system:dept:detail'),
    (1010000000000001106, 33, '字典分页', 'system:dict:pageList'),
    (1010000000000001107, 33, '字典详情', 'system:dict:detail'),
    (1010000000000001108, 36, '区域详情', 'system:region:detail'),
    (1010000000000001109, 36, '区域懒加载', 'system:region:lazyList'),
    (1010000000000001110, 30, '角色菜单查询', 'system:role:menuList'),
    (1010000000000001111, 30, '角色数据范围授权', 'system:role:authorizeDataScope'),
    (1010000000000001112, 29, '用户详情', 'system:user:detail'),
    (1010000000000001113, 39, '库存调整维护', 'inventory:adjust:save'),
    (1010000000000001114, 39, '库存调整详情', 'inventory:adjust:detail'),
    (1010000000000001115, 39, '库存调整过账', 'inventory:adjust:post'),
    (1010000000000001116, 39, '库存调整取消', 'inventory:adjust:cancel')
) AS v(id, page_no, name, perms)
JOIN (VALUES
    (2, 1010000000000000002), (3, 1010000000000000003), (4, 1010000000000000004),
    (5, 1010000000000000005), (6, 1010000000000000006), (7, 1010000000000000007),
    (8, 1010000000000000008), (9, 1010000000000000009),
    (11, 1010000000000000011), (12, 1010000000000000012), (13, 1010000000000000013),
    (14, 1010000000000000014), (15, 1010000000000000015),
    (17, 1010000000000000017), (18, 1010000000000000018), (19, 1010000000000000019),
    (20, 1010000000000000020), (21, 1010000000000000021),
    (24, 1010000000000000024), (25, 1010000000000000025), (26, 1010000000000000026),
    (27, 1010000000000000027),
    (29, 1010000000000000029), (30, 1010000000000000030), (31, 1010000000000000031),
    (32, 1010000000000000032), (33, 1010000000000000033), (34, 1010000000000000034),
    (35, 1010000000000000035), (36, 1010000000000000036), (37, 1010000000000000037),
    (39, 1010000000000000039)
) AS p(page_no, parent_id) ON p.page_no = v.page_no
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_role_menu (role_id, menu_id, create_user, create_time, update_user, update_time, is_deleted)
SELECT v.role_id, m.id, 0, NOW(), 0, NOW(), 0
FROM (VALUES
    (401, 'suppliers'), (401, 'purchase/orders'), (401, 'purchase/receipts'),
    (402, 'store-products'), (402, 'replenishment/requests'), (402, 'replenishment/store-receipts'),
    (402, 'settlements'), (402, 'reports'), (402, 'pos/sales'), (402, 'inventory/adjustments'),
    (403, 'pos'),
    (404, 'warehouses'), (404, 'products'), (404, 'purchase/receipts'), (404, 'replenishment/requests'),
    (404, 'replenishment/transfers'), (404, 'inventory/adjustments'),
    (405, 'finance/accounts'), (405, 'finance/vouchers'), (405, 'finance/rules'), (405, 'finance/periods'),
    (405, 'reports'),
    (406, 'finance/accounts'), (406, 'finance/vouchers'), (406, 'finance/rules'), (406, 'finance/periods'),
    (406, 'settlements'), (406, 'reports'),
    (407, 'replenishment/requests'), (407, 'replenishment/store-receipts'),
    (407, 'replenishment/transfers'), (407, 'reports'),
    (408, 'system/users'), (408, 'system/roles'), (408, 'system/menus'), (408, 'system/configs'),
    (408, 'system/dicts'), (408, 'system/depts'), (408, 'system/posts'), (408, 'system/regions'),
    (408, 'system/tenants'), (408, 'audit-logs'),
    (409, 'ai')
) AS v(role_id, path)
JOIN sys_menu m ON m.path = v.path AND m.tenant_id = '000000' AND m.is_deleted = 0
ON CONFLICT (role_id, menu_id) DO NOTHING;

INSERT INTO sys_role_menu (role_id, menu_id, create_user, create_time, update_user, update_time, is_deleted)
SELECT rm.role_id, child.id, 0, NOW(), 0, NOW(), 0
FROM sys_role_menu rm
JOIN sys_menu parent ON parent.id = rm.menu_id AND parent.is_deleted = 0
JOIN sys_menu child ON child.parent_id = parent.id AND child.type = 2 AND child.is_deleted = 0
WHERE rm.is_deleted = 0
ON CONFLICT (role_id, menu_id) DO NOTHING;

COMMIT;

-- ERP 演示数据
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

INSERT INTO md_product (id, code, name, category, generic_name, spec, dosage_form, manufacturer, approval_no,
                        prescription_type, storage_condition, unit, tax_rate, batch_managed,
                        expiry_warn_days, status, remark)
VALUES (1, 'P0001', '演示商品', '演示品类', '演示通用名', '10mg*20片', '片剂', '演示制药有限公司', '国药准字H00000001',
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
VALUES (1, 1, 1, 1, 20.0000, NOW(), NULL, 1)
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
