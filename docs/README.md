# 连锁零售 ERP 最小闭环文档

本目录描述“采购入库 → 门店补货 → 门店收货 → POS 销售 → 日结对账 → 财务凭证 → 门店报表”最小闭环的业务范围、技术方案和当前实现状态。

后端按 `therp-gateway`、`therp-auth`、`therp-system`、`therp-erp` 和 `therp-common` 组织，前端代码位于 `web` 目录。当前已具备认证、网关、系统管理和公共模块骨架；`therp-erp` 已完成主数据、采购、补货、门店收货、POS、日结、财务、报表和审计查询的后端实现。`web` 已覆盖 ERP 主数据、采购、补货、POS、日结、财务、报表、AI、审计日志和用户/角色/菜单/参数/字典/部门/岗位/区域/租户等系统管理页面；AI 通过 OpenAI 兼容网关调用，未配置外部模型时按降级方式返回。

## 文档

- [需求规格说明书](需求文档.md)
- [开发设计说明书](开发设计文档.md)
- [系统管理表结构（PostgreSQL）](pgsql/therp-sys.sql)
- [系统管理初始化数据（PostgreSQL）](pgsql/therp-sys-init.sql)
- [ERP 业务表结构（PostgreSQL）](pgsql/therp-erp.sql)
- [ERP 演示初始化数据（PostgreSQL）](pgsql/therp-erp-init.sql)
- [ERP Nacos 配置示例](nacos/therp-erp.yaml)

## 适用范围

- 1 个区域、1 个配送仓、50～100 家门店试点
- 单币种、人民币
- 移动加权平均成本
- 现金、微信、支付宝收款
- 批次和效期基础管理
- AI 辅助（P1）：采购收货单识别、补货建议、日结异常检测、报表问数、凭证科目建议、调用审计

## 不在本期范围

中央仓自动化、O2O、医保、会员营销、批发分销、生产制造、HR、预算、资产、全量 GSP 和药品追溯平台对接；AI 自动写库、自动审批和自动过账。

## 建议阅读顺序

1. 先读需求文档，确认角色、流程、范围和验收标准。
2. 再读设计文档，确认架构、数据模型、接口和关键流程。
3. 评审通过后，以需求编号和接口清单拆分开发任务。

## 本地启动

1. 准备 PostgreSQL 16、Redis 和 Nacos。
2. 依次执行 `docs/pgsql/therp-sys.sql`、`docs/pgsql/therp-sys-init.sql`、`docs/pgsql/therp-erp.sql`、`docs/pgsql/therp-20261215-closure.sql`；联调环境可再执行 `docs/pgsql/therp-erp-init.sql`。
3. 在 Nacos 导入 `docs/nacos` 下配置，确认 `therp-erp.yaml` 的数据库类型为 `postgresql`。
4. 在 `server` 目录执行 `mvn -DskipTests clean package`，启动 `therp-erp`（默认端口 `9103`）。
5. 网关按服务名路由，外部访问前缀为 `/therp-erp`。
