-- 2026-12-15 全流程闭环增量脚本
-- 适用于已执行 therp-erp.sql 与 therp-sys-init.sql 的环境。

BEGIN;

ALTER TABLE md_product ADD COLUMN IF NOT EXISTS category varchar(64);
ALTER TABLE sys_dict ADD COLUMN IF NOT EXISTS status smallint NOT NULL DEFAULT 1;

UPDATE sys_dict SET value = '1' WHERE id = 222 AND value = 'CASH_DIFF';
UPDATE sys_dict SET value = '2' WHERE id = 223 AND value = 'PAYMENT_DIFF';
UPDATE sys_dict SET value = '3' WHERE id = 224 AND value = 'RECEIPT_DIFF';

INSERT INTO sys_config (id, tenant_id, name, code, value, is_internal,
                        create_user, create_time, update_user, update_time, is_deleted)
VALUES
    (6, '000000', '采购收货容差数量', 'ERP_PURCHASE_RECEIPT_TOLERANCE', '0', 1, 1, NOW(), 1, NOW(), 0),
    (7, '000000', '门店收货差异审批阈值', 'ERP_STORE_RECEIPT_DIFF_THRESHOLD', '0', 1, 1, NOW(), 1, NOW(), 0),
    (8, '000000', 'AI 每日调用上限', 'AI_DAILY_LIMIT', '1000', 1, 1, NOW(), 1, NOW(), 0),
    (9, '000000', '凭证自动过账开关', 'ERP_VOUCHER_AUTO_POST', 'true', 1, 1, NOW(), 1, NOW(), 0)
ON CONFLICT (id) DO NOTHING;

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
    (1010000000000001112, 29, '用户详情', 'system:user:detail')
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
    (35, 1010000000000000035), (36, 1010000000000000036), (37, 1010000000000000037)
) AS p(page_no, parent_id) ON p.page_no = v.page_no
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_role_menu (role_id, menu_id, create_user, create_time, update_user, update_time, is_deleted)
SELECT v.role_id, m.id, 0, NOW(), 0, NOW(), 0
FROM (VALUES
    (401, 'suppliers'), (401, 'purchase/orders'), (401, 'purchase/receipts'),
    (402, 'store-products'), (402, 'replenishment/requests'), (402, 'replenishment/store-receipts'),
    (402, 'settlements'), (402, 'reports'), (402, 'pos/sales'),
    (403, 'pos'),
    (404, 'warehouses'), (404, 'products'), (404, 'purchase/receipts'), (404, 'replenishment/transfers'),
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

-- 继承已授权页面的按钮权限；之后可在角色菜单中进行细粒度调整。
INSERT INTO sys_role_menu (role_id, menu_id, create_user, create_time, update_user, update_time, is_deleted)
SELECT rm.role_id, child.id, 0, NOW(), 0, NOW(), 0
FROM sys_role_menu rm
JOIN sys_menu parent ON parent.id = rm.menu_id AND parent.is_deleted = 0
JOIN sys_menu child ON child.parent_id = parent.id AND child.type = 2 AND child.is_deleted = 0
WHERE rm.is_deleted = 0
ON CONFLICT (role_id, menu_id) DO NOTHING;

COMMIT;
