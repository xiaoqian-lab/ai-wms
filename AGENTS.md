# WMS 开发约定

## 模块与分层

- `wms` 是工作目录，`wms-common`、`wms-core-service`、`wms-rbac-service` 各自维护独立的 Maven 项目。两个服务通过 Maven 依赖复用 `wms-common`。仓储业务代码放在 `wms-core-service`，在 `org.example` 下按 `controller`、`service`、`mapper`、`entity` 等职责分包。
- 分层方式：Controller用`@RequiredArgsConstructor`注入 Service；Service编排业务；Mapper继承MyBatis-Plus的`BaseMapper`，由启动类统一扫描。
- 表具有创建时间、更新时间和状态字段时，实体继承 `BaseTableData`；像商品分类这样只包含部分公共字段的表，实体直接声明对应字段。表专属字段留在对应实体，列名和类型以 `sql/create_wms_table.sql` 为准。

## SQL 与示例数据

- 仓储业务表结构和初始化示例数据统一写入 `sql/create_wms_table.sql`，按表集中放置建表语句与对应的 `INSERT`，保留已有表和数据脚本。除用户指定外，不另建根目录 `wms.sql`。
- 新表使用 MySQL 语法，字符集、排序规则和表选项沿用现有脚本；列与表添加中文注释，`INSERT` 显式列出字段名。
- 新增业务表时提供有代表性的示例数据。树形数据同时包含顶级和子级，顶级 `parent_id` 为 `0`，子级引用已有父节点；主键不重复，同一父级下分类名称不重复，排序值和时间格式与字段定义一致。
- 从截图转录 SQL 时，按可辨认内容还原；被裁切且无法确认的可空字段用 `NULL` 并注明缺失，不把推测当作原始数据。
- 写入 SQL 文件与执行数据库脚本是两项操作。仅要求编辑文件时，完成文件修改并说明尚未执行到数据库。

## 接口与模型

- Controller 用 `ApiResponse<T>` 包装响应，分页使用 `PageVo<T>`。当接口公开的字段与实体完全一致时，直接复用实体；需要裁剪字段、聚合数据或提供派生值时，在 `vo` 中定义视图。给直接返回的实体加字段时，同时检查该字段是否应对外公开。
- 单条资源用 `@PathVariable` 接收 ID。供应商列表按 `Supplier` 属性名绑定筛选条件，分页用 `@RequestParam` 接收 `pageNum` 和 `pageSize`。独立于实体的业务入参放在 `dto`。
- 供应商文本筛选使用 Hutool `StrUtil` 跳过空白，再用 Lambda 查询按字段做包含匹配；多个条件用 AND 组合。数据库分页使用稳定排序，过滤条件同时作用于总数和当前页。
- 业务码集中在 `enums/BaseCode`，自定义异常由 `exception` 层统一转换为 HTTP 状态和错误响应。

## 树形业务

- 商品分类新增和修改时，缺省父分类 ID 设为 `0`；同一父级下名称必须唯一，修改查重排除当前 ID。父分类必须存在，且不能为自身或任意后代分类。
- 存在子分类时禁止删除父分类；批量删除先校验整批数据，任一项不满足条件则整批失败，写操作使用事务。
- `children` 等树形组装字段用 `@TableField(exist = false)` 排除数据库映射，子列表默认初始化为空列表。搜索保留匹配节点的祖先；父分类选项排除自身及全部后代；删除判断使用完整数据，避免搜索隐藏子节点后误判。

## 前端页面与菜单

- Vue 业务页面按 `vue/src/views/wms/<业务名>/index.vue` 放置，对应请求集中在 `vue/src/api/<业务名>.js`，复用 `@/utils/request`，路径和请求体与 Controller 一致。
- 前端 API 文件统一参照 `vue/src/api/supplier.js`：使用具名 `export function`，每个接口单独写中文用途注释和 `request({ url, method, params/data })`；函数名体现业务动作，路径参数从明确命名的入参或 `data` 取得，批量操作将 ID 数组包在与后端 DTO 同名的字段中。
- 新增页面同时注册前端路由。菜单由用户手动创建时，交付时列明上级菜单、类型、图标、排序、名称、路由地址、组件路径、权限标识和状态的填写值；组件路径不带开头斜杠和 `.vue` 后缀。
- 基础数据侧边栏复用 `BaseDataSidebar`，通过 `baseDataMenus` 读取当前账号已授权菜单，按配置排序并高亮当前路由；手动新增并授权的菜单应自动显示，避免在各业务页硬编码菜单项。
- 基础数据页面保留系统顶部导航、当前账号和退出登录，新增页面优先复用 `WmsHeader`。顶部业务导航由菜单管理中已授权的顶级目录生成，并按当前路由所在目录高亮；不要在页面中写死业务目录按钮。共用组件的内部 Element Plus 样式在组件内用 `:deep()` 设置，避免依赖父页面局部样式。
- 桌面布局沿用已确认字号：侧边菜单 20px、图标 24px、业务表格正文 18px、表单和按钮 16px。创建时间列宽 240px，日期时间保持一行显示；窄屏通过表格横向滚动保留完整内容。

## 验证
- 使用 JDK 21，从工作目录依次运行 `mvn -f wms-common/pom.xml install`、`mvn -f wms-core-service/pom.xml test`、`mvn -f wms-rbac-service/pom.xml test`。修改列表或详情的返回模型时，核对 HTTP 响应字段、空页结果和详情缺失时的 404。
- 前端修改在 `vue` 目录运行 `npm run build`；修改菜单、树形组装或交互逻辑时运行 `node --test`。检查新页面顶部导航、动态菜单、当前项高亮、表格字号和创建时间单行显示。

## Git 提交
- Git 提交与推送由人工手动完成。代理完成修改后保留工作区变更，说明修改内容和验证结果，不自行执行 `git commit` 或 `git push`。
