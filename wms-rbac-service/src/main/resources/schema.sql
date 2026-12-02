CREATE TABLE IF NOT EXISTS `sys_user` (
    `user_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(64) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码哈希',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态(0停用 1启用)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`user_id`),
    UNIQUE KEY `uk_sys_user_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS sys_role (
 role_id BIGINT AUTO_INCREMENT PRIMARY KEY, role_name VARCHAR(64) NOT NULL,
 role_code VARCHAR(64) NOT NULL UNIQUE, sort_order INT NOT NULL DEFAULT 0 COMMENT '角色顺序',
 remark VARCHAR(500) DEFAULT NULL COMMENT '备注', status TINYINT NOT NULL DEFAULT 1,
 create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS sys_menu (
 menu_id BIGINT AUTO_INCREMENT PRIMARY KEY, parent_id BIGINT NOT NULL DEFAULT 0,
 menu_name VARCHAR(64) NOT NULL, path VARCHAR(200) NOT NULL UNIQUE,
 menu_type VARCHAR(1) NOT NULL DEFAULT 'M',
 icon VARCHAR(64) NOT NULL DEFAULT '',
 component VARCHAR(200) NOT NULL DEFAULT '',
 permission VARCHAR(100), sort_order INT NOT NULL DEFAULT 0, status TINYINT NOT NULL DEFAULT 1,
 create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS sys_user_role (
 user_id BIGINT NOT NULL, role_id BIGINT NOT NULL, PRIMARY KEY(user_id,role_id),
 FOREIGN KEY(user_id) REFERENCES sys_user(user_id), FOREIGN KEY(role_id) REFERENCES sys_role(role_id)
);
CREATE TABLE IF NOT EXISTS sys_role_menu (
 role_id BIGINT NOT NULL, menu_id BIGINT NOT NULL, PRIMARY KEY(role_id,menu_id),
 FOREIGN KEY(role_id) REFERENCES sys_role(role_id), FOREIGN KEY(menu_id) REFERENCES sys_menu(menu_id)
);
INSERT INTO sys_role(role_name,role_code) SELECT '超级管理员','admin' WHERE NOT EXISTS(SELECT 1 FROM sys_role WHERE role_code='admin');
INSERT INTO sys_menu(menu_name,path,permission,sort_order,menu_type,icon,component) SELECT '首页','/index','',0,'M','HomeFilled','system/index' WHERE NOT EXISTS(SELECT 1 FROM sys_menu WHERE path='/index');
INSERT INTO sys_menu(menu_name,path,permission,sort_order) SELECT '用户管理','/users','users:manage',10 WHERE NOT EXISTS(SELECT 1 FROM sys_menu WHERE path='/users');
INSERT INTO sys_menu(menu_name,path,permission,sort_order) SELECT '角色管理','/roles','roles:manage',20 WHERE NOT EXISTS(SELECT 1 FROM sys_menu WHERE path='/roles');
INSERT INTO sys_menu(menu_name,path,permission,sort_order) SELECT '菜单管理','/menus','menus:manage',30 WHERE NOT EXISTS(SELECT 1 FROM sys_menu WHERE path='/menus');
INSERT INTO sys_user_role(user_id,role_id) SELECT u.user_id,r.role_id FROM sys_user u CROSS JOIN sys_role r WHERE u.username='admin' AND r.role_code='admin' AND NOT EXISTS(SELECT 1 FROM sys_user_role ur WHERE ur.user_id=u.user_id AND ur.role_id=r.role_id);

-- 基础数据菜单：管理员自动可见，其他角色在角色管理中授权。
INSERT INTO sys_menu(menu_name,path,permission,sort_order) SELECT '基础数据','/base-data','',40 WHERE NOT EXISTS(SELECT 1 FROM sys_menu WHERE path='/base-data');
INSERT INTO sys_menu(menu_name,path,parent_id,permission,sort_order) SELECT '供应商管理','/suppliers',m.menu_id,'',10 FROM sys_menu m WHERE m.path='/base-data' AND NOT EXISTS(SELECT 1 FROM sys_menu WHERE path='/suppliers');
INSERT INTO sys_menu(menu_name,path,parent_id,permission,sort_order) SELECT '客户管理','/customers',m.menu_id,'',20 FROM sys_menu m WHERE m.path='/base-data' AND NOT EXISTS(SELECT 1 FROM sys_menu WHERE path='/customers');
