CREATE TABLE IF NOT EXISTS sys_role
(
    role_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_name   VARCHAR(64) NOT NULL,
    role_code   VARCHAR(64) NOT NULL UNIQUE,
    sort_order  INT NOT NULL DEFAULT 0 COMMENT '角色顺序',
    remark      VARCHAR(500) DEFAULT NULL COMMENT '备注',
    status      TINYINT     NOT NULL DEFAULT 1,
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS sys_menu
(
    menu_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id   BIGINT       NOT NULL DEFAULT 0,
    menu_name   VARCHAR(64)  NOT NULL,
    path        VARCHAR(200) NOT NULL UNIQUE,
    menu_type VARCHAR(1) NOT NULL DEFAULT 'M',
 icon VARCHAR(64) NOT NULL DEFAULT '',
 component VARCHAR(200) NOT NULL DEFAULT '',
 permission  VARCHAR(100),
    sort_order  INT          NOT NULL DEFAULT 0,
    status      TINYINT      NOT NULL DEFAULT 1,
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS sys_user_role
(
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES sys_user (user_id),
    FOREIGN KEY (role_id) REFERENCES sys_role (role_id)
);
CREATE TABLE IF NOT EXISTS sys_role_menu
(
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, menu_id),
    FOREIGN KEY (role_id) REFERENCES sys_role (role_id),
    FOREIGN KEY (menu_id) REFERENCES sys_menu (menu_id)
);
INSERT INTO sys_role(role_name, role_code)
SELECT '超级管理员', 'admin'
WHERE NOT EXISTS(SELECT 1 FROM sys_role WHERE role_code = 'admin');
INSERT INTO sys_menu(menu_name, path, permission, sort_order, menu_type, icon, component)
SELECT '首页', '/index', '', 0, 'M', 'HomeFilled', 'system/index'
WHERE NOT EXISTS(SELECT 1 FROM sys_menu WHERE path = '/index');
INSERT INTO sys_menu(menu_name, path, permission, sort_order)
SELECT '用户管理', '/users', 'users:manage', 10
WHERE NOT EXISTS(SELECT 1 FROM sys_menu WHERE path = '/users');
INSERT INTO sys_menu(menu_name, path, permission, sort_order)
SELECT '角色管理', '/roles', 'roles:manage', 20
WHERE NOT EXISTS(SELECT 1 FROM sys_menu WHERE path = '/roles');
INSERT INTO sys_menu(menu_name, path, permission, sort_order)
SELECT '菜单管理', '/menus', 'menus:manage', 30
WHERE NOT EXISTS(SELECT 1 FROM sys_menu WHERE path = '/menus');
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.user_id, r.role_id
FROM sys_user u
         CROSS JOIN sys_role r
WHERE u.username = 'admin'
  AND r.role_code = 'admin'
  AND NOT EXISTS(SELECT 1 FROM sys_user_role ur WHERE ur.user_id = u.user_id AND ur.role_id = r.role_id);
