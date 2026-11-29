# WMS 开发约定

## 模块与分层

- `wms` 是工作目录，`wms-common`、`wms-core-service`、`wms-rbac-service` 各自维护独立的 Maven 项目。两个服务通过 Maven 依赖复用 `wms-common`。仓储业务代码放在 `wms-core-service`，在 `org.example` 下按 `controller`、`service`、`mapper`、`entity` 等职责分包。
- 分层方式：Controller用`@RequiredArgsConstructor`注入 Service；Service编排业务；Mapper继承MyBatis-Plus的`BaseMapper`，由启动类统一扫描。
- 实体继承 `BaseTableData` 复用创建时间、更新时间和状态。表专属字段留在对应实体，列名和类型以 `sql/create_wms_table.sql` 为准。

## 接口与模型

- Controller 用 `ApiResponse<T>` 包装响应，分页使用 `PageVo<T>`。当接口公开的字段与实体完全一致时，直接复用实体；需要裁剪字段、聚合数据或提供派生值时，在 `vo` 中定义视图。给直接返回的实体加字段时，同时检查该字段是否应对外公开。
- 单条资源用 `@PathVariable` 接收 ID。供应商列表按 `Supplier` 属性名绑定筛选条件，分页用 `@RequestParam` 接收 `pageNum` 和 `pageSize`。独立于实体的业务入参放在 `dto`。
- 供应商文本筛选使用 Hutool `StrUtil` 跳过空白，再用 Lambda 查询按字段做包含匹配；多个条件用 AND 组合。数据库分页使用稳定排序，过滤条件同时作用于总数和当前页。
- 业务码集中在 `enums/BaseCode`，自定义异常由 `exception` 层统一转换为 HTTP 状态和错误响应。

## 验证
- 使用 JDK 21，从工作目录依次运行 `mvn -f wms-common/pom.xml install`、`mvn -f wms-core-service/pom.xml test`、`mvn -f wms-rbac-service/pom.xml test`。修改列表或详情的返回模型时，核对 HTTP 响应字段、空页结果和详情缺失时的 404。
