# WMS 智慧仓储管理系统

基于 Spring Boot、MyBatis-Plus、MySQL、Vue 3 和 Element Plus 的仓储管理项目。当前提供基础资料、仓库结构和权限管理；入库、库存等业务仍在开发中。

## 已实现功能

| 功能 | 简介 |
| --- | --- |
| 供应商管理 | 查询、增删改、Excel 导入导出 |
| 客户管理 | 查询、增删改、Excel 导入导出 |
| 商品分类 | 树形分类、搜索、维护 |
| 商品管理 | 商品资料、分类筛选、Excel 导入导出 |
| 仓库管理 | 仓库、库区、库位的维护和结构树 |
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

准备 JDK 21、Maven、Node.js（版本要求见 `vue/package.json`）和 MySQL。创建 `wms` 数据库后，执行 `sql/create_wms_table.sql`。权限服务启动时会执行 `wms-rbac-service/src/main/resources/schema.sql`。执行 SQL 会修改数据库，请先确认目标库。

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

## TODO

- [ ] 入库管理：入库业务页面、查询和操作入口
- [ ] 入库单：主单与明细的创建、编辑、查询和删除
- [ ] 审批流程：提交、审核、驳回、取消及执行入库
- [ ] 库存管理：实时库存查询、库存流水和库存冻结等完整业务界面与接口
- [ ] 智能 Agent：自然语言查询和仓储操作辅助
- [ ] 移库：库位间调拨及对应库存流水
- [ ] 盘点：盘点任务、差异确认和库存调整
- [ ] 库存统计：库存汇总、预警和报表
- [ ] Docker 容器化部署：为前后端及 MySQL 提供镜像与编排配置

开发约定见 [AGENTS.md](AGENTS.md)。
