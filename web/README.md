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

- 登录、首页、通用主数据/业务单据 CRUD 页面
- POS 开班、关班、商品查询、购物车、在线/离线销售、离线队列同步
- 日结创建、详情、对账、确认、支付流水 CSV 导入
- 报表查询、ECharts 展示和 xlsx 导出
- 基于登录权限树的按钮级权限指令

前端数据契约完全以后端接口返回和入参为准；离线队列使用 IndexedDB，离线销售仅允许现金支付。
