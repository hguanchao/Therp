-- Therp 系统管理初始化数据（PostgreSQL 16）
-- 参考桌面 1.sql 中 MySQL sys_* 数据；仅导入数据，不执行其中的 DROP/CREATE/SET 指令。
-- 依赖 therp-sys.sql 已执行；脚本可重复执行。
-- 默认账号：admin / 123456（密码为 BCrypt 哈希，与 CryptoUtil 校验规则一致）。

BEGIN;

INSERT INTO sys_tenant (id, code, name, status, create_user, create_time, update_user, update_time, is_deleted)
VALUES (1656127495437996034, '000000', '运维系统', 1, 1604755687527075842, TIMESTAMPTZ '2023-05-10 10:42:19+08',
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:50:39+08', 0),
       (2036461068586954754, '756602', '商户后台', 1, 1604755687527075842, TIMESTAMPTZ '2026-03-24 23:12:09+08',
        1604755687527075842, TIMESTAMPTZ '2026-03-24 23:12:09+08', 0)
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_config (id, tenant_id, name, code, value, is_internal,
                        create_user, create_time, update_user, update_time, is_deleted)
VALUES (2037330000000000101, '000000', '默认密码', 'SYS_DEFAULT_PASSWORD', '123456', 1,
        1604755687527075842, TIMESTAMPTZ '2026-03-27 22:30:00+08',
        1604755687527075842, TIMESTAMPTZ '2026-03-27 22:30:00+08', 0),
       (2037330000000000102, '000000', '登录图形验证码开关', 'SYS_LOGIN_CAPTCHA_ENABLED', 'true', 1,
        1604755687527075842, TIMESTAMPTZ '2026-03-27 22:30:00+08',
        1604755687527075842, TIMESTAMPTZ '2026-03-27 22:30:00+08', 0)
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_dept (id, tenant_id, parent_id, ancestors, code, name, status, sort,
                      create_user, create_time, update_user, update_time, is_deleted)
VALUES (1651886721766735873, '000000', 0, NULL, 'HR', '人力资源部', 1, 1,
        1604755687527075842, TIMESTAMPTZ '2023-04-28 17:51:00+08',
        1604755687527075842, TIMESTAMPTZ '2026-03-21 15:07:15+08', 0),
       (1947122268785094658, '000000', 0, NULL, 'CW', '财务部', 1, 2,
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:31:39+08',
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:31:44+08', 0),
       (1947122356555100162, '000000', 0, NULL, 'JS', '技术部', 1, 3,
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:32:00+08',
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:32:05+08', 0),
       (1947122440822861825, '000000', 0, NULL, 'SC', '市场部', 1, 4,
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:32:20+08',
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:32:20+08', 0),
       (1947122504500785153, '000000', 0, NULL, 'SS', '销售部', 1, 5,
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:32:36+08',
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:32:40+08', 0),
       (1947122620343267329, '000000', 0, NULL, 'RD', '研发部', 1, 6,
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:33:03+08',
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:33:03+08', 0),
       (1947124125297291265, '000000', 1947122620343267329, '1947122620343267329', 'SRDC', '软件研发中心', 1, 1,
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:39:02+08',
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:39:02+08', 0),
       (1947125325874868226, '000000', 1947124125297291265, '1947122620343267329,1947124125297291265', 'BDEV', '后端开发组', 1, 1,
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:43:48+08',
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:43:48+08', 0),
       (1947125427007926273, '000000', 1947124125297291265, '1947122620343267329,1947124125297291265', 'FDEV', '前端开发组', 1, 2,
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:44:12+08',
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:44:12+08', 0),
       (1947125536223408129, '000000', 1947124125297291265, '1947122620343267329,1947124125297291265', 'MDEV', '移动端开发组', 1, 3,
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:44:38+08',
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:44:38+08', 0),
       (1947125741438119938, '000000', 1947122356555100162, '1947122356555100162', 'OPS', '运维中心', 1, 1,
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:45:27+08',
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:45:27+08', 0),
       (1947125868479393793, '000000', 1947122356555100162, '1947122356555100162', 'ISD', '信息安全部', 1, 2,
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:45:58+08',
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:45:58+08', 0),
       (1947125981503303681, '000000', 1947122356555100162, '1947122356555100162', 'ITS', 'IT支持', 1, 3,
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:46:25+08',
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:46:25+08', 0)
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_dict (id, tenant_id, parent_id, code, label, value, sort,
                      create_user, create_time, update_user, update_time, is_deleted)
VALUES (1615182240870256642, '000000', 0, 'SYS_GENDER', '性别', NULL, 1,
        NULL, TIMESTAMPTZ '2023-01-17 11:00:30+08', NULL, TIMESTAMPTZ '2023-01-17 11:00:30+08', 0),
       (1615183549589561346, '000000', 0, 'SYS_DISABLE', '禁用状态', NULL, 1,
        NULL, TIMESTAMPTZ '2023-01-17 11:05:42+08', NULL, TIMESTAMPTZ '2023-01-17 11:34:22+08', 0),
       (1615184738158788609, '000000', 1615183549589561346, 'SYS_DISABLE', '未禁用', '1', 1,
        NULL, TIMESTAMPTZ '2023-01-17 11:10:25+08', NULL, TIMESTAMPTZ '2023-01-17 11:10:25+08', 0),
       (1615184784711368705, '000000', 1615183549589561346, 'SYS_DISABLE', '已禁用', '0', 1,
        NULL, TIMESTAMPTZ '2023-01-17 11:10:36+08', NULL, TIMESTAMPTZ '2023-01-17 11:11:06+08', 0)
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_post (id, tenant_id, code, name, status, sort,
                      create_user, create_time, update_user, update_time, is_deleted)
VALUES (1659421348215566337, '000000', 'BRDE', '后端研发工程师', 1, 1,
        1604755687527075842, TIMESTAMPTZ '2023-05-19 12:50:55+08',
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:48:05+08', 0),
       (1659421438896418817, '000000', 'FRDE', '前端研发工程师', 1, 2,
        1604755687527075842, TIMESTAMPTZ '2023-05-19 12:51:16+08',
        1604755687527075842, TIMESTAMPTZ '2025-07-21 10:48:02+08', 0)
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_region (id, parent_id, code, name, sort, status,
                        create_user, create_time, update_user, update_time, is_deleted)
VALUES (1, 0, 'CN', '中国', 1, 1, 1604755687527075842, NOW(), 1604755687527075842, NOW(), 0),
       (2, 1, 'SH', '上海', 1, 1, 1604755687527075842, NOW(), 1604755687527075842, NOW(), 0)
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_role (id, tenant_id, code, name, status, data_scope, sort, remark,
                      create_user, create_time, update_user, update_time, is_deleted)
VALUES (0, '000000', 'admin', '超级管理员', 1, 1, 1, '系统内置超级管理员',
        1604755687527075842, TIMESTAMPTZ '2023-01-18 09:35:49+08',
        1604755687527075842, TIMESTAMPTZ '2023-01-18 09:36:36+08', 0),
       (1996485223662026754, '000000', 'user', '普通管理员', 1, 5, 2, '普通管理员',
        1604755687527075842, TIMESTAMPTZ '2025-12-04 15:42:25+08',
        1604755687527075842, TIMESTAMPTZ '2025-12-04 15:42:25+08', 0),
       (2037894266936111105, '000000', 'mch-admin', '商户超级管理员', 1, 1, 3, '商户超级管理员',
        1604755687527075842, TIMESTAMPTZ '2026-03-28 22:07:10+08',
        1604755687527075842, TIMESTAMPTZ '2026-03-28 22:08:51+08', 0),
       (2037894433139601409, '000000', 'mch-user', '商户普通管理员', 1, 5, 4, '商户普通管理员',
        1604755687527075842, TIMESTAMPTZ '2026-03-28 22:07:50+08',
        1604755687527075842, TIMESTAMPTZ '2026-03-28 22:08:56+08', 0)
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

INSERT INTO sys_user (id, tenant_id, account, password, nickname, avatar, email, phone,
                      birthday, gender, address, is_super, status, dept_id, post_id, oauth_id,
                      create_user, create_time, update_user, update_time, is_deleted)
VALUES (1604755687527075842, '000000', 'admin',
        '$2a$10$FVp3oZZw.ZieFANbGZIqxONAx84lS9/lxGJBs7lcUEXMskwtS3Z6S',
        '超级管理员', NULL, NULL, NULL, NULL, 1, NULL, 1, 1,
        NULL, NULL, NULL, 1604755687527075842, TIMESTAMPTZ '2022-12-19 16:29:05+08',
        1604755687527075842, TIMESTAMPTZ '2023-05-21 14:42:54+08', 0)
ON CONFLICT (id) DO UPDATE
SET tenant_id = EXCLUDED.tenant_id,
    account = EXCLUDED.account,
    nickname = EXCLUDED.nickname,
    password = EXCLUDED.password,
    is_super = EXCLUDED.is_super,
    status = EXCLUDED.status,
    is_deleted = EXCLUDED.is_deleted;

INSERT INTO sys_user_role (user_id, role_id, create_user, create_time, update_user, update_time, is_deleted)
VALUES (1604755687527075842, 0, 1604755687527075842, NOW(), 1604755687527075842, NOW(), 0)
ON CONFLICT (user_id, role_id) DO NOTHING;

COMMIT;
