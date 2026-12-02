# WMS 智慧仓储管理系统

基于 Spring Boot、MyBatis-Plus、MySQL、Vue 3 和 Element Plus 的仓储管理项目。前后端按公共模块、仓储业务服务和权限服务拆分，支持从基础资料维护到入出库、库存处理和盘点的业务流程。

## 已实现功能

| 功能 | 简介 |
| --- | --- |
| 供应商管理 | 查询、增删改、Excel 导入导出 |
| 客户管理 | 查询、增删改、Excel 导入导出 |
| 商品分类 | 树形分类、搜索、维护 |
| 商品管理 | 商品资料、分类筛选、Excel 导入导出 |
| 仓库管理 | 仓库、库区、库位的维护和结构树 |
| 入库管理 | 入库单及明细维护、提交审核、驳回、取消和执行入库；单据预览与打印 |
| 出库管理 | 出库单及明细维护、提交审核、驳回、取消和执行出库；单据预览与打印 |
| 库存管理 | 按仓库、库位、商品和批次查询实时库存与流水；查看库存预警 |
| 库存调整 | 调整单的创建、审核和执行，更新实时库存并记录流水 |
| 移库管理 | 源、目标库位间移库，更新两处库存并记录流水 |
| 库存冻结 | 按库存批次冻结可用数量，支持部分或全部解冻 |
| 盘点管理 | 按范围创建盘点单、录入实际数量、审核差异并调账 |
| 数据看板 | 在库数量、SKU、库位统计，入出库概况、待办数量和近 7/30 天趋势 |
| 用户管理 | 账号维护与角色分配 |
| 角色管理 | 角色维护与菜单授权 |
| 菜单管理 | 菜单维护与动态导航 |

## 项目结构

```text
wms-common/         公共响应、基础实体等
wms-core-service/   仓储业务服务，默认端口 8080
wms-rbac-service/   登录、用户、角色及菜单服务，端口 8081
vue/                Vue 3 前端，开发端口 90
sql/                MySQL 建表及示例数据
```

三个后端模块是独立 Maven 项目；两个服务依赖本地安装的 `wms-common`。

## 本地运行

准备 JDK 21、Maven、Node.js（版本要求见 `vue/package.json`）和 MySQL。创建 `wms` 数据库后，在新建的开发数据库中执行 `sql/create_wms_table.sql`，它包含业务表结构和示例数据。**该脚本含 `DROP TABLE`，再次执行会重建业务表并清除原有数据。**权限服务启动时会执行 `wms-rbac-service/src/main/resources/schema.sql` 初始化权限表。

配置环境变量 `WMS_DB_PASSWORD` 和 `WMS_JWT_SECRET`。两个服务默认连接 `localhost:3306/wms`，数据库用户名为 `root`；本地覆盖配置可放在 `.wms-local/core.properties` 和 `.wms-local/rbac.properties`。首次创建管理员时，在权限服务配置中设置 `wms.bootstrap.password`。

```powershell
mvn -f wms-common/pom.xml install
```

随后在两个独立终端分别启动服务：

```powershell
mvn -f wms-core-service/pom.xml spring-boot:run
```

```powershell
mvn -f wms-rbac-service/pom.xml spring-boot:run
```

在另一个终端启动前端：

```powershell
cd vue
npm install
npm run dev
```

浏览器打开 `http://localhost:90`。前端开发代理将 `/base` 转发到核心服务、`/api` 转发到权限服务。

## 菜单与打印

侧边栏和顶部导航根据当前账号已授权的菜单生成。新增业务页面后，在“系统管理 → 菜单管理”创建菜单并分配角色权限；组件路径填写 `wms/<业务名>/index`，不带开头斜杠和 `.vue` 后缀。库存冻结页的路由为 `/inventory-freeze`，组件路径为 `wms/stockFreeze/index`，上级目录为“库存管理”。

入库单和出库单列表均提供“打印”。点击后会重新获取完整单据明细并打开预览；打印时只输出单据内容，不包含后台列表和弹窗遮罩。未填写单价的明细金额显示为“—”。

## 验证

从仓库根目录依次运行：

```powershell
mvn -f wms-common/pom.xml install
mvn -f wms-core-service/pom.xml test
mvn -f wms-rbac-service/pom.xml test
cd vue
npm run build
node --test
```

## 待完善

- [ ] 智能 Agent：自然语言查询和仓储操作辅助
- [ ] Docker 容器化部署

开发约定见 [AGENTS.md](AGENTS.md)。
