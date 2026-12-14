# Therp Web

基于 Vue 3、TypeScript、Vite、Element Plus、Pinia 和 ECharts 的 ERP 管理端与 POS 前端骨架。

## 启动

```powershell
pnpm install
pnpm dev
```

默认开发端口为 `5173`，API 通过 Vite 代理转发到网关 `http://127.0.0.1:9100`。可通过 `VITE_GATEWAY_URL` 覆盖网关地址。

## 构建与测试

```powershell
pnpm build
pnpm test
```

## 已实现页面

- 登录、首页、公司/商品/门店/供应商/仓库/门店商品/商品条码/调价审批页面
- 采购订单、采购收货、补货申请、门店收货、库存调拨/在途、POS 销售单页面
- POS 开班、关班、商品查询、购物车、在线/离线销售、离线队列同步
- 日结创建、详情、对账、确认、支付流水 CSV 导入
- 会计科目、记账规则、会计期间、凭证过账/红冲页面
- 报表查询、ECharts 展示、同步导出和异步导出任务
- AI 辅助、ERP 审计日志页面
- 系统管理：用户/角色授权、菜单、参数、字典、部门、岗位、区域、租户页面
- 基于登录权限树的按钮级权限指令

前端数据契约完全以后端接口返回和入参为准；离线队列使用 IndexedDB，离线销售仅允许现金支付。
