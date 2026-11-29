# 私有配置

数据库密码使用环境变量 `WMS_DB_PASSWORD`；RBAC 签名密钥使用 `WMS_JWT_SECRET`，至少32个UTF-8字节。JWT密钥没有代码内置默认值。

也可使用本机私有文件 `.wms-local/core.properties` 和 `.wms-local/rbac.properties`，它们已加入Git忽略规则，支持从仓库根目录或服务目录启动。RBAC文件包含 `spring.datasource.password`、`token.secret`；core文件只需数据库密码。不要提交这些文件。

首次初始化管理员时另设 `WMS_BOOTSTRAP_PASSWORD`。已有管理员密码不会被覆盖。

自动化测试使用独立测试密钥及H2测试数据库，无需生产凭据。

已有远端历史中的凭据不会因修改当前配置而消失，应轮换此前公开的数据库密码。此变更只清理未推送提交，不重写已发布历史。
