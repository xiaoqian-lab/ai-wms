DROP TABLE IF EXISTS `supplier`;
CREATE TABLE `supplier` (
    `supplier_id` bigint NOT NULL AUTO_INCREMENT COMMENT '供应商ID',
    `supplier_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '供应商编码',
    `supplier_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '供应商名称',
    `contact` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '联系人',
    `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '联系电话',
    `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '地址',
    `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态(0停用 1启用)',
    `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建人',
    `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '更新人',
    `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`supplier_id`),
    UNIQUE INDEX `uk_supplier_code`(`supplier_code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '供应商' ROW_FORMAT = DYNAMIC;

-- 供应商示例数据
INSERT INTO `supplier` (`supplier_code`, `supplier_name`, `contact`, `phone`, `address`, `status`, `remark`)
VALUES
    ('SUP001', '上海青禾包装有限公司', '陈敏', '021-55500101', '上海市嘉定区示例路18号', 1, '供应纸箱、封箱胶带及缓冲材料'),
    ('SUP002', '苏州云栈仓储设备有限公司', '周凯', '0512-55500102', '苏州市吴中区示例路26号', 1, '供应货架、周转箱及托盘'),
    ('SUP003', '杭州智签电子有限公司', '林悦', '0571-55500103', '杭州市余杭区示例路35号', 1, '供应条码打印机、标签纸及扫码设备'),
    ('SUP004', '宁波安勤劳保用品有限公司', '吴宁', '0574-55500104', '宁波市鄞州区示例路42号', 1, '供应防护手套、安全鞋及反光背心');
