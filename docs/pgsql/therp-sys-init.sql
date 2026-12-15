-- Therp 系统管理初始化数据（PostgreSQL 16）
-- 结构参考桌面 1.sql，数据按当前 Therp 连锁零售 ERP 口径重新整理，不照搬旧系统的运维/商户/研发数据。
-- 依赖 therp-sys.sql 已执行；脚本可重复执行。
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
(1010000000000000009, '000000', 1010000000000000001, '调价审批', 1, NULL, 'price-changes', 'BusinessDocumentView', 'masterdata:priceChange:pageList', 1, 0, 1, 1, 8, 0, NOW(), 0, NOW(), 0),
-- 采购与补货
(1010000000000000010, '000000', 0, '采购与补货', 0, 'ShoppingCart', '/purchase', NULL, NULL, 1, 0, 1, 1, 20, 0, NOW(), 0, NOW(), 0),
(1010000000000000011, '000000', 1010000000000000010, '采购订单', 1, NULL, 'purchase/orders', 'CrudView', 'purchase:order:pageList', 1, 0, 1, 1, 1, 0, NOW(), 0, NOW(), 0),
(1010000000000000012, '000000', 1010000000000000010, '采购收货', 1, NULL, 'purchase/receipts', 'CrudView', 'purchase:receipt:pageList', 1, 0, 1, 1, 2, 0, NOW(), 0, NOW(), 0),
(1010000000000000013, '000000', 1010000000000000010, '补货申请', 1, NULL, 'replenishment/requests', 'BusinessDocumentView', 'replenishment:request:pageList', 1, 0, 1, 1, 3, 0, NOW(), 0, NOW(), 0),
(1010000000000000014, '000000', 1010000000000000010, '门店收货', 1, NULL, 'replenishment/store-receipts', 'CrudView', 'replenishment:receipt:pageList', 1, 0, 1, 1, 4, 0, NOW(), 0, NOW(), 0),
(1010000000000000015, '000000', 1010000000000000010, '库存调拨/在途', 1, NULL, 'replenishment/transfers', 'TransferView', 'replenishment:transfer:pageList', 1, 0, 1, 1, 5, 0, NOW(), 0, NOW(), 0),
-- 运营
(1010000000000000016, '000000', 0, '运营', 0, 'Monitor', '/operations', NULL, NULL, 1, 0, 1, 1, 30, 0, NOW(), 0, NOW(), 0),
(1010000000000000017, '000000', 1010000000000000016, 'POS 收银', 1, NULL, 'pos', 'PosView', 'pos:sale:create', 1, 0, 1, 1, 1, 0, NOW(), 0, NOW(), 0),
(1010000000000000018, '000000', 1010000000000000016, 'POS 销售单', 1, NULL, 'pos/sales', 'BusinessDocumentView', 'pos:sale:pageList', 1, 0, 1, 1, 2, 0, NOW(), 0, NOW(), 0),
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
