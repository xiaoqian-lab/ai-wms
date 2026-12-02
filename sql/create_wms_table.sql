DROP TABLE IF EXISTS `supplier`;
CREATE TABLE `supplier`
(
    `supplier_id`   bigint                                                 NOT NULL AUTO_INCREMENT COMMENT '供应商ID',
    `supplier_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin  NOT NULL COMMENT '供应商编码',
    `supplier_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '供应商名称',
    `contact`       varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin  NULL     DEFAULT NULL COMMENT '联系人',
    `phone`         varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin  NULL     DEFAULT NULL COMMENT '联系电话',
    `address`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL     DEFAULT NULL COMMENT '地址',
    `status`        tinyint                                                NOT NULL DEFAULT 1 COMMENT '状态(0停用 1启用)',
    `create_by`     varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin  NULL     DEFAULT NULL COMMENT '创建人',
    `create_time`   datetime                                               NULL     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by`     varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin  NULL     DEFAULT NULL COMMENT '更新人',
    `update_time`   datetime                                               NULL     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark`        varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL     DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`supplier_id`),
    UNIQUE INDEX `uk_supplier_code` (`supplier_code`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_bin COMMENT = '供应商'
  ROW_FORMAT = DYNAMIC;

-- 供应商示例数据
INSERT INTO `supplier` (`supplier_code`, `supplier_name`, `contact`, `phone`, `address`, `status`, `remark`)
VALUES ('SUP001', '上海青禾包装有限公司', '陈敏', '021-55500101', '上海市嘉定区示例路18号', 1,
        '供应纸箱、封箱胶带及缓冲材料'),
       ('SUP002', '苏州云栈仓储设备有限公司', '周凯', '0512-55500102', '苏州市吴中区示例路26号', 1,
        '供应货架、周转箱及托盘'),
       ('SUP003', '杭州智签电子有限公司', '林悦', '0571-55500103', '杭州市余杭区示例路35号', 1,
        '供应条码打印机、标签纸及扫码设备'),
       ('SUP004', '宁波安勤劳保用品有限公司', '吴宁', '0574-55500104', '宁波市鄞州区示例路42号', 1,
        '供应防护手套、安全鞋及反光背心'),
       ('SUP005', '无锡衡准称重设备有限公司', '顾扬', '0510-55500105', '无锡市锡山区示例路16号', 1,
        '供应电子台秤、地磅及校准砝码'),
       ('SUP006', '常州运捷搬运设备有限公司', '沈佳', '0519-55500106', '常州市武进区示例路28号', 1,
        '供应手动叉车、液压升降台及配套脚轮'),
       ('SUP007', '嘉兴恒温冷链用品有限公司', '陆明', '0573-55500107', '嘉兴市秀洲区示例路39号', 1,
        '供应保温周转箱、冰袋及温度记录仪'),
       ('SUP008', '南京明仓照明有限公司', '许静', '025-55500108', '南京市江宁区示例路51号', 1,
        '供应仓库工矿灯、应急灯及感应开关'),
       ('SUP009', '南通固载物流器材有限公司', '季航', '0513-55500109', '南通市通州区示例路63号', 1,
        '供应货物捆绑带、防滑垫及护角'),
       ('SUP010', '合肥净川清洁设备有限公司', '方琳', '0551-55500110', '合肥市蜀山区示例路75号', 1,
        '供应洗地机、工业吸尘器及替换刷盘');


DROP TABLE IF EXISTS `customer`;
CREATE TABLE `customer`
(
    `customer_id`   bigint                                                 NOT NULL AUTO_INCREMENT COMMENT '客户ID',
    `customer_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '客户名称',
    `contact`       varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin  NULL     DEFAULT NULL COMMENT '联系人',
    `phone`         varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin  NULL     DEFAULT NULL COMMENT '联系电话',
    `address`       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL     DEFAULT NULL COMMENT '地址',
    `status`        tinyint                                                NOT NULL DEFAULT 1 COMMENT '状态(0停用 1启用)',
    `create_by`     varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin  NULL     DEFAULT NULL COMMENT '创建人',
    `create_time`   datetime                                               NULL     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by`     varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin  NULL     DEFAULT NULL COMMENT '更新人',
    `update_time`   datetime                                               NULL     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark`        varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL     DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`customer_id`)
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_bin COMMENT = '客户'
  ROW_FORMAT = DYNAMIC;

-- 客户示例数据
INSERT INTO `customer` (`customer_name`, `contact`, `phone`, `address`, `status`, `remark`)
VALUES ('深圳中科智联电子有限公司', '刘明', '13811112222', '广东省深圳市南山区科技园科苑路15号', 1, '智能硬件合作客户'),
       ('杭州云路信息技术有限公司', '王芳', '13922223333', '浙江省杭州市西湖区文三路98号', 1, '软件服务客户'),
       ('成都锦程商贸有限公司', '李建国', '13633334444', '四川省成都市武侯区天府大道北段1700号', 1, '日用百货客户'),
       ('北京华宇建设工程有限公司', '张德福', '13544445555', '北京市大兴区经济技术开发区荣华中路10号', 1,
        '项目采购客户'),
       ('上海禾辰供应链有限公司', '陈晨', '13755556666', '上海市浦东新区张杨路88号', 1, '仓配一体客户'),
       ('苏州明川精密制造有限公司', '周悦', '13866667777', '江苏省苏州市工业园区星湖街28号', 1, '精密零件客户'),
       ('南京青禾食品有限公司', '许宁', '13977778888', '江苏省南京市江宁区双龙大道36号', 1, '食品配送客户'),
       ('武汉远景服饰有限公司', '赵敏', '13688889999', '湖北省武汉市江汉区新华路66号', 1, '服装电商客户'),
       ('宁波海川进出口有限公司', '吴涛', '13799990000', '浙江省宁波市鄞州区天童南路58号', 0, '暂停合作，待重新确认'),
       ('合肥新源家居有限公司', '孙静', '13500001111', '安徽省合肥市蜀山区望江西路128号', 1, '家居用品客户');

-- 商品分类
DROP TABLE IF EXISTS `goods`;
DROP TABLE IF EXISTS `goods_category`;
CREATE TABLE `goods_category`
(
    `category_id`   bigint                                                 NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `parent_id`     bigint                                                 NOT NULL DEFAULT 0 COMMENT '父分类ID(0=顶级分类)',
    `category_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '分类名称',
    `sort`          int                                                    NOT NULL DEFAULT 0 COMMENT '显示排序',
    `create_time`   datetime                                               NULL     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark`        varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL     DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`category_id`) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_bin COMMENT = '商品分类'
  ROW_FORMAT = DYNAMIC;

-- 分类示例数据
INSERT INTO `goods_category` (`category_id`, `parent_id`, `category_name`, `sort`, `create_time`, `remark`)
VALUES (13, 1, '电脑配件', 3, '2026-10-30 09:12:00', '键盘、鼠标、内存及硬盘'),
       (14, 1, '数码设备', 4, '2026-10-30 09:13:00', '相机、摄像机及配套设备'),
       (15, 4, '服装辅料', 3, '2026-10-30 09:14:00', '纽扣、拉链及缝纫线'),
       (16, 7, '饮用水', 2, '2026-10-30 09:15:00', '瓶装水及桶装水'),
       (17, 7, '饮料', 3, '2026-10-30 09:16:00', '果汁、茶饮料及碳酸饮料'),
       (18, 9, '缓冲材料', 3, '2026-10-30 09:17:00', '气泡膜、珍珠棉及泡沫护角'),
       (19, 12, '紧固件', 1, '2026-10-30 09:18:00', '螺栓、螺母及垫片'),
       (20, 12, '电动工具', 2, '2026-10-30 09:19:00', '电钻、角磨机及配套耗材'),
       (21, 0, '办公用品', 6, '2026-10-30 09:20:00', '日常办公使用的文具和耗材'),
       (22, 21, '办公文具', 1, '2026-10-30 09:21:00', '签字笔、笔记本及文件夹'),
       (23, 21, '打印耗材', 2, '2026-10-30 09:22:00', '打印纸、墨盒及硒鼓'),
       (24, 0, '劳保用品', 7, '2026-10-30 09:23:00', '仓储作业使用的劳动防护用品'),
       (25, 24, '防护手套', 1, '2026-10-30 09:24:00', '棉纱手套、涂胶手套及防切割手套'),
       (26, 24, '安全防护', 2, '2026-10-30 09:25:00', '安全帽、安全鞋及反光背心');

-- 商品
CREATE TABLE `goods`
(
    `goods_id`    bigint                                                 NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    `goods_code`  varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin  NOT NULL COMMENT '商品编码',
    `goods_name`  varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '商品名称',
    `category_id` bigint                                                 NOT NULL COMMENT '商品分类ID',
    `spec`        varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL     DEFAULT NULL COMMENT '规格型号',
    `unit`        varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin  NULL     DEFAULT NULL COMMENT '基本单位(个/条/盒)',
    `min_stock`   int                                                    NOT NULL DEFAULT 0 COMMENT '安全库存下限(低库存预警依据)',
    `max_stock`   int                                                    NULL     DEFAULT NULL COMMENT '库存上限(超储预警依据，NULL=不设上限)',
    `status`      tinyint                                                NOT NULL DEFAULT 1 COMMENT '状态(0停用 1启用)',
    `create_by`   varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin  NULL     DEFAULT NULL COMMENT '创建人',
    `create_time` datetime                                               NULL     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by`   varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin  NULL     DEFAULT NULL COMMENT '更新人',
    `update_time` datetime                                               NULL     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark`      varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL     DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`goods_id`) USING BTREE,
    UNIQUE INDEX `uk_goods_code` (`goods_code`) USING BTREE,
    INDEX `idx_goods_category` (`category_id`) USING BTREE,
    CONSTRAINT `fk_goods_category` FOREIGN KEY (`category_id`) REFERENCES `goods_category` (`category_id`)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_bin COMMENT = '商品'
  ROW_FORMAT = DYNAMIC;

-- 商品示例数据
INSERT INTO `goods` (`goods_code`, `goods_name`, `category_id`, `spec`, `unit`, `min_stock`, `max_stock`, `status`,
                     `remark`)
VALUES ('GOODS001', '无线蓝牙鼠标', 13, '蓝牙5.3/黑色', '个', 20, 500, 1, '适用于日常办公'),
       ('GOODS002', '机械键盘', 13, '87键/红轴/USB-C', '个', 10, 200, 1, '附带USB-C连接线'),
       ('GOODS003', '固态硬盘', 13, '1TB/M.2/NVMe', '块', 10, 100, 1, '电脑存储配件'),
       ('GOODS004', '运动相机', 14, '4K/防抖/黑色', '台', 5, 50, 1, '含标准安装配件'),
       ('GOODS005', '隐形拉链', 15, '32cm/黑色', '条', 100, 5000, 1, '服装辅料'),
       ('GOODS006', '瓶装饮用水', 16, '550ml×24瓶', '箱', 50, 1000, 1, '整箱存储'),
       ('GOODS007', '茉莉花茶饮料', 17, '500ml×15瓶', '箱', 30, 500, 1, '常温保存'),
       ('GOODS008', '气泡膜', 18, '宽50cm/长100m', '卷', 20, 300, 1, '易碎品包装缓冲材料'),
       ('GOODS009', '六角螺栓', 19, 'M8×30/镀锌/100只', '盒', 20, 800, 1, '标准紧固件'),
       ('GOODS010', '充电式电钻', 20, '20V/双电池', '套', 5, 100, 1, '含充电器及收纳箱'),
       ('GOODS011', '中性签字笔', 22, '0.5mm/黑色/12支', '盒', 30, 500, 1, '办公文具'),
       ('GOODS012', 'A4打印纸', 23, '80g/500张', '包', 50, 1000, 1, '打印复印通用'),
       ('GOODS013', '棉纱防护手套', 25, '均码/12双', '包', 50, 2000, 1, '常用劳保耗材，库存上限2000包'),
       ('GOODS014', '反光安全背心', 26, 'XL/荧光黄', '件', 10, 200, 0, '停用商品示例');


-- 仓储基础信息
DROP TABLE IF EXISTS `location`;
DROP TABLE IF EXISTS `area`;
DROP TABLE IF EXISTS `warehouse`;

-- 仓库
CREATE TABLE `warehouse`
(
    `warehouse_id`   bigint                                                 NOT NULL AUTO_INCREMENT COMMENT '仓库ID',
    `warehouse_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin  NOT NULL COMMENT '仓库编码',
    `warehouse_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '仓库名称',
    `address`        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '仓库地址',
    `create_time`    datetime                                               NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark`         varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`warehouse_id`) USING BTREE,
    UNIQUE INDEX `uk_warehouse_code` (`warehouse_code` ASC) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_bin COMMENT = '仓库'
  ROW_FORMAT = DYNAMIC;

-- 仓库示例数据
INSERT INTO `warehouse` (`warehouse_id`, `warehouse_code`, `warehouse_name`, `address`, `create_time`, `remark`)
VALUES (1, 'WH001', '中央仓', '四川省成都市新都区工业大道东段520号', '2026-10-30 09:00:00',
        '核心枢纽仓，面积最大，处理全省调拨'),
       (2, 'WH002', '高新分仓', '四川省成都市郫都区高新西区西芯大道', '2026-10-30 09:01:00',
        '辐射高新区，主要处理电商急件及前置仓补货');

-- 库区
CREATE TABLE `area`
(
    `area_id`      bigint                                                 NOT NULL AUTO_INCREMENT COMMENT '库区ID',
    `warehouse_id` bigint                                                 NOT NULL COMMENT '所属仓库ID',
    `area_code`    varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin  NOT NULL COMMENT '库区编码(仓库内唯一)',
    `area_name`    varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '库区名称',
    `area_type`    tinyint                                                NOT NULL COMMENT '库区类型(1存储区 2拣货区 3暂存区 4不合格品区 5退货区)',
    `create_time`  datetime                                               NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark`       varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`area_id`) USING BTREE,
    INDEX `idx_area_warehouse` (`warehouse_id`),
    CONSTRAINT `fk_area_warehouse` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouse` (`warehouse_id`) ON DELETE RESTRICT,
    UNIQUE INDEX `uk_area_code` (`warehouse_id` ASC, `area_code` ASC) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_bin COMMENT = '库区'
  ROW_FORMAT = DYNAMIC;

-- 库区示例数据
INSERT INTO `area` (`area_id`, `warehouse_id`, `area_code`, `area_name`, `area_type`, `create_time`, `remark`)
VALUES (1, 1, 'A01', '存储一区', 1, '2026-10-30 09:05:00', '存放常温小件商品'),
       (2, 1, 'A02', '存储二区', 1, '2026-10-30 09:06:00', '存放重货及大件商品'),
       (3, 1, 'P01', '拣货区', 2, '2026-10-30 09:07:00', '高频次拣货动线，靠近打包台'),
       (4, 1, 'S01', '收货暂存区', 3, '2026-10-30 09:08:00', '供应商送货临时停放及清点'),
       (5, 1, 'N01', '不合格品隔离区', 4, '2026-10-30 09:09:00', '待质检及破损商品暂存'),
       (6, 2, 'B01', '存储区', 1, '2026-10-30 09:10:00', '高新仓综合存储区'),
       (7, 2, 'R01', '退货处置区', 5, '2026-10-30 09:11:00', '电商退货分拣与二次上架处理');

-- 库位
CREATE TABLE `location`
(
    `location_id`   bigint                                                 NOT NULL AUTO_INCREMENT COMMENT '库位ID',
    `area_id`       bigint                                                 NOT NULL COMMENT '所属库区ID',
    `location_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin  NOT NULL COMMENT '库位编码(库区内唯一)',
    `location_type` tinyint                                                NOT NULL COMMENT '库位类型(1存储 2拣货 3暂存 4不合格)',
    `create_time`   datetime                                               NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark`        varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`location_id`) USING BTREE,
    INDEX `idx_location_area` (`area_id`),
    CONSTRAINT `fk_location_area` FOREIGN KEY (`area_id`) REFERENCES `area` (`area_id`) ON DELETE RESTRICT,
    UNIQUE INDEX `uk_location_code` (`area_id` ASC, `location_code` ASC) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_bin COMMENT = '库位'
  ROW_FORMAT = DYNAMIC;

-- 库位示例数据
INSERT INTO `location` (`location_id`, `area_id`, `location_code`, `location_type`, `create_time`, `remark`)
VALUES (1, 1, 'A-01-01', 1, '2026-10-30 09:15:00', '左一通道-底层'),
       (2, 1, 'A-01-02', 1, '2026-10-30 09:16:00', '左一通道-中层'),
       (3, 1, 'A-01-03', 1, '2026-10-30 09:17:00', '左一通道-顶层'),
       (4, 2, 'A-02-01', 1, '2026-10-30 09:18:00', '重货区专用地堆位'),
       (5, 3, 'P-01-01', 2, '2026-10-30 09:19:00', '爆款商品拣货位A'),
       (6, 3, 'P-01-02', 2, '2026-10-30 09:20:00', '爆款商品拣货位B'),
       (7, 4, 'S-01-01', 3, '2026-10-30 09:21:00', '临时收货地牛停放位'),
       (8, 5, 'N-01-01', 4, '2026-10-30 09:22:00', '待退供应商商品存放'),
       (9, 6, 'B-01-01', 1, '2026-10-30 09:23:00', '高新仓标准货架-底层'),
       (10, 6, 'B-01-02', 1, '2026-10-30 09:24:00', '高新仓标准货架-二层'),
       (11, 7, 'R-01-01', 1, '2026-10-30 09:25:00', '退货良品重新上架暂存');

-- 入库单、出库单、实时库存、库存冻结记录、库存流水、库存调整单、移库单与盘点单
DROP TABLE IF EXISTS `stock_check_item`;
DROP TABLE IF EXISTS `stock_check`;
DROP TABLE IF EXISTS `stock_move`;
DROP TABLE IF EXISTS `stock_adjust`;
DROP TABLE IF EXISTS `stock_freeze`;
DROP TABLE IF EXISTS `inventory_log`;
DROP TABLE IF EXISTS `inventory`;
DROP TABLE IF EXISTS `stock_out_item`;
DROP TABLE IF EXISTS `stock_out`;
DROP TABLE IF EXISTS `stock_in_item`;
DROP TABLE IF EXISTS `stock_in`;

CREATE TABLE `stock_in` (
    `stock_in_id` bigint NOT NULL AUTO_INCREMENT COMMENT '入库单ID',
    `stock_in_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '入库单号(RK+日期+4位流水)',
    `in_type` int NOT NULL COMMENT '入库类型(1采购入库 2销售退货入库 3调拨入库 4其他入库)',
    `biz_id` bigint NULL DEFAULT NULL COMMENT '往来对象ID(采购=供应商ID，退货=客户ID，调拨/其他=NULL)',
    `warehouse_id` bigint NOT NULL COMMENT '仓库ID(关联warehouse.warehouse_id)',
    `total_qty` int NOT NULL DEFAULT 0 COMMENT '总数量(明细汇总)',
    `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态(0草稿 1待审核 2已审核 3已入库 4已取消)',
    `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '制单人',
    `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`stock_in_id`) USING BTREE,
    UNIQUE INDEX `uk_stock_in_no` (`stock_in_no` ASC) USING BTREE,
    INDEX `idx_stock_in_warehouse` (`warehouse_id` ASC) USING BTREE,
    INDEX `idx_stock_in_status` (`status` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '入库单' ROW_FORMAT = DYNAMIC;

INSERT INTO `stock_in` (`stock_in_id`, `stock_in_no`, `in_type`, `biz_id`, `warehouse_id`, `total_qty`, `status`, `create_by`, `create_time`, `remark`)
VALUES (1, 'RK202610300001', 1, 1, 1, 35, 3, 'admin', '2026-10-30 10:00:00', '中央仓采购入库'),
       (2, 'RK202610300002', 2, 1, 2, 12, 2, 'admin', '2026-10-30 11:00:00', '高新分仓客户退货待上架'),
       (3, 'RK202610300003', 1, 2, 1, 12, 0, 'admin', '2026-10-30 11:30:00', '草稿：可修改、提交、取消或删除'),
       (4, 'RK202610300004', 1, 1, 1, 15, 1, 'admin', '2026-10-30 12:00:00', '待审核：可审核通过、驳回或取消'),
       (5, 'RK202610300005', 2, 2, 2, 8, 1, 'admin', '2026-10-30 12:30:00', '客户退货待审核'),
       (8, 'RK202610300008', 1, 2, 2, 18, 3, 'admin', '2026-10-30 14:00:00', '已入库：对应库存与流水已初始化');

-- 调拨/其他入库不填写往来对象ID，由字段默认值处理。
INSERT INTO `stock_in` (`stock_in_id`, `stock_in_no`, `in_type`, `warehouse_id`, `total_qty`, `status`, `create_by`, `create_time`, `remark`)
VALUES (6, 'RK202610300006', 3, 1, 15, 2, 'admin', '2026-10-30 13:00:00', '已审核：可执行入库'),
       (7, 'RK202610300007', 4, 2, 6, 4, 'admin', '2026-10-30 13:30:00', '已取消：仅可查看明细');

CREATE TABLE `stock_in_item` (
    `item_id` bigint NOT NULL AUTO_INCREMENT COMMENT '明细ID',
    `stock_in_id` bigint NOT NULL COMMENT '入库单ID',
    `goods_id` bigint NOT NULL COMMENT '商品ID',
    `qty` int NOT NULL COMMENT '入库数量',
    `price` decimal(12,2) NULL DEFAULT NULL COMMENT '单价(选填)',
    `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '' COMMENT '批次号',
    `production_date` date NULL DEFAULT NULL COMMENT '生产日期(选填)',
    `expire_date` date NULL DEFAULT NULL COMMENT '失效日期(选填)',
    `location_id` bigint NOT NULL COMMENT '上架库位ID(关联location.location_id)',
    PRIMARY KEY (`item_id`) USING BTREE,
    INDEX `idx_item_stock_in` (`stock_in_id` ASC) USING BTREE,
    INDEX `idx_item_goods` (`goods_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '入库单明细' ROW_FORMAT = DYNAMIC;

INSERT INTO `stock_in_item` (`item_id`, `stock_in_id`, `goods_id`, `qty`, `price`, `batch_no`, `production_date`, `expire_date`, `location_id`)
VALUES (1, 1, 1, 20, 49.90, 'B20261030A', '2026-10-20', '2031-10-20', 1),
       (2, 1, 2, 15, 129.00, 'B20261030B', '2026-10-21', '2031-10-21', 2),
       (3, 2, 6, 12, 29.90, 'B20261030C', '2026-10-25', '2027-10-25', 9),
       (4, 3, 3, 12, 259.00, 'B20261030D', '2026-10-20', '2031-10-20', 3),
       (5, 4, 1, 10, 49.90, 'B20261030E', '2026-10-22', '2031-10-22', 1),
       (6, 4, 2, 5, 129.00, 'B20261030F', '2026-10-22', '2031-10-22', 2),
       (7, 5, 7, 8, 36.00, 'B20261030G', '2026-10-24', '2027-10-24', 11),
       (8, 6, 9, 15, 22.50, 'B20261030H', '2026-10-26', '2031-10-26', 4),
       (9, 7, 8, 6, 38.00, 'B20261030I', '2026-10-26', '2031-10-26', 10),
       (10, 8, 3, 18, 259.00, 'B20261030J', '2026-10-27', '2031-10-27', 9);

CREATE TABLE `stock_out` (
    `stock_out_id` bigint NOT NULL AUTO_INCREMENT COMMENT '出库单ID',
    `stock_out_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '出库单号(CK+日期+4位流水)',
    `out_type` int NOT NULL COMMENT '出库类型(1销售出库 2采购退货出库 3调拨出库 4其他出库)',
    `biz_id` bigint NULL DEFAULT NULL COMMENT '往来对象ID(销售=客户ID，采购退货=供应商ID，调拨/其他=NULL)',
    `warehouse_id` bigint NOT NULL COMMENT '仓库ID(关联warehouse.warehouse_id)',
    `total_qty` int NOT NULL DEFAULT 0 COMMENT '总数量(明细汇总)',
    `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态(0草稿 1待审核 2已审核 3已出库 4已取消)',
    `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '制单人',
    `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`stock_out_id`) USING BTREE,
    UNIQUE INDEX `uk_stock_out_no` (`stock_out_no` ASC) USING BTREE,
    INDEX `idx_stock_out_warehouse` (`warehouse_id` ASC) USING BTREE,
    INDEX `idx_stock_out_status` (`status` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '出库单' ROW_FORMAT = DYNAMIC;

-- 出库单
INSERT INTO `stock_out` (`stock_out_id`, `stock_out_no`, `out_type`, `biz_id`, `warehouse_id`, `total_qty`, `status`, `create_by`, `create_time`, `remark`)
VALUES (1, 'CK202610300001', 1, 1, 1, 5, 0, 'admin', '2026-10-30 15:00:00', '销售出库草稿'),
       (2, 'CK202610300002', 2, 1, 1, 3, 1, 'admin', '2026-10-30 15:10:00', '采购退货待审核'),
       (3, 'CK202610300003', 1, 2, 2, 4, 2, 'admin', '2026-10-30 15:20:00', '销售出库已审核');

INSERT INTO `stock_out` (`stock_out_id`, `stock_out_no`, `out_type`, `warehouse_id`, `total_qty`, `status`, `create_by`, `create_time`, `remark`)
VALUES (4, 'CK202610300004', 4, 1, 2, 4, 'admin', '2026-10-30 15:30:00', '其他出库已取消');

CREATE TABLE `stock_out_item` (
    `item_id` bigint NOT NULL AUTO_INCREMENT COMMENT '明细ID',
    `stock_out_id` bigint NOT NULL COMMENT '出库单ID',
    `goods_id` bigint NOT NULL COMMENT '商品ID',
    `qty` int NOT NULL COMMENT '出库数量',
    `price` decimal(12,2) NULL DEFAULT NULL COMMENT '单价(选填)',
    `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '' COMMENT '批次号',
    `production_date` date NULL DEFAULT NULL COMMENT '生产日期(选填)',
    `expire_date` date NULL DEFAULT NULL COMMENT '失效日期(选填)',
    `location_id` bigint NOT NULL COMMENT '拣货库位ID(关联location.location_id)',
    PRIMARY KEY (`item_id`) USING BTREE,
    INDEX `idx_item_stock_out` (`stock_out_id` ASC) USING BTREE,
    INDEX `idx_item_goods` (`goods_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '出库单明细' ROW_FORMAT = DYNAMIC;

INSERT INTO `stock_out_item` (`item_id`, `stock_out_id`, `goods_id`, `qty`, `price`, `batch_no`, `production_date`, `expire_date`, `location_id`)
VALUES (1, 1, 1, 5, 49.90, 'B20261030A', '2026-10-20', '2031-10-20', 1),
       (2, 2, 1, 3, 49.90, 'B20261030A', '2026-10-20', '2031-10-20', 1),
       (3, 3, 3, 4, 259.00, 'B20261030J', '2026-10-27', '2031-10-27', 9),
       (4, 4, 2, 2, 129.00, 'B20261030B', '2026-10-21', '2031-10-21', 2);

CREATE TABLE `inventory` (
    `inventory_id` bigint NOT NULL AUTO_INCREMENT COMMENT '库存ID',
    `warehouse_id` bigint NOT NULL COMMENT '仓库ID',
    `location_id` bigint NOT NULL COMMENT '库位ID',
    `goods_id` bigint NOT NULL COMMENT '商品ID',
    `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '' COMMENT '批次号',
    `qty` int NOT NULL DEFAULT 0 COMMENT '在库数量',
    `frozen_qty` int NOT NULL DEFAULT 0 COMMENT '冻结数量(可用量=qty-frozen_qty)',
    `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`inventory_id`) USING BTREE,
    UNIQUE INDEX `uk_inv` (`warehouse_id` ASC, `location_id` ASC, `goods_id` ASC, `batch_no` ASC) USING BTREE,
    INDEX `idx_inv_goods` (`goods_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '实时库存' ROW_FORMAT = DYNAMIC;

INSERT INTO `inventory` (`inventory_id`, `warehouse_id`, `location_id`, `goods_id`, `batch_no`, `qty`, `frozen_qty`, `create_time`)
VALUES (1, 1, 1, 1, 'B20261030A', 20, 3, '2026-10-30 10:10:00'),
       (2, 1, 2, 2, 'B20261030B', 15, 0, '2026-10-30 10:10:00'),
       (3, 2, 9, 3, 'B20261030J', 18, 0, '2026-10-30 14:10:00');

-- 库存冻结记录
CREATE TABLE `stock_freeze` (
    `freeze_id` bigint NOT NULL AUTO_INCREMENT COMMENT '冻结单ID',
    `freeze_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '冻结单号',
    `warehouse_id` bigint NOT NULL COMMENT '仓库ID(关联warehouse.warehouse_id)',
    `location_id` bigint NOT NULL COMMENT '库位ID(关联location.location_id)',
    `goods_id` bigint NOT NULL COMMENT '商品ID(关联goods.goods_id)',
    `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '' COMMENT '批次号(无批次填空字符串)',
    `qty` int NOT NULL COMMENT '冻结数量(正数)',
    `unfreeze_qty` int NOT NULL DEFAULT 0 COMMENT '累计已解冻数量(0至冻结数量之间)',
    `freeze_type` tinyint NOT NULL COMMENT '冻结类型(1质量存疑 2客诉 3待报废 4其他)',
    `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '冻结原因',
    `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态(0冻结中 1已解冻)',
    `unfreeze_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '解冻人',
    `unfreeze_time` datetime NULL DEFAULT NULL COMMENT '解冻时间(最后一次解冻)',
    `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '冻结人',
    `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '冻结时间',
    `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`freeze_id`) USING BTREE,
    UNIQUE INDEX `uk_freeze_no` (`freeze_no` ASC) USING BTREE,
    INDEX `idx_freeze_goods` (`goods_id` ASC) USING BTREE,
    INDEX `idx_freeze_warehouse` (`warehouse_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '库存冻结记录' ROW_FORMAT = DYNAMIC;

-- 冻结示例数据：进行中记录的剩余冻结量为3，与inventory.inventory_id=1的frozen_qty一致。
INSERT INTO `stock_freeze` (`freeze_id`, `freeze_no`, `warehouse_id`, `location_id`, `goods_id`, `batch_no`,
                            `qty`, `unfreeze_qty`, `freeze_type`, `reason`, `status`, `unfreeze_by`, `unfreeze_time`,
                            `create_by`, `create_time`, `remark`)
VALUES (1, 'DJ202610300001', 1, 1, 1, 'B20261030A', 5, 2, 1, '抽检发现外包装破损，待质量复核', 0, 'admin', '2026-10-30 11:30:00', 'admin', '2026-10-30 10:30:00', '已解冻2件，剩余3件冻结中'),
       (2, 'DJ202610300002', 1, 2, 2, 'B20261030B', 4, 4, 2, '客户投诉批次待确认', 1, 'admin', '2026-10-30 12:00:00', 'admin', '2026-10-30 11:00:00', '复核通过，已全部解冻'),
       (3, 'DJ202610300003', 2, 9, 3, 'B20261030J', 2, 2, 4, '临时封存等待复核', 1, 'admin', '2026-10-30 15:30:00', 'admin', '2026-10-30 14:30:00', '复核完成，已全部解冻');

CREATE TABLE `inventory_log` (
    `log_id` bigint NOT NULL AUTO_INCREMENT COMMENT '流水ID',
    `biz_type` tinyint NOT NULL COMMENT '业务类型(1入库 2出库 3调整 4移库 5盘点)',
    `biz_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '业务单号',
    `warehouse_id` bigint NOT NULL COMMENT '仓库ID',
    `location_id` bigint NOT NULL COMMENT '库位ID',
    `goods_id` bigint NOT NULL COMMENT '商品ID',
    `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '' COMMENT '批次号',
    `before_qty` int NOT NULL COMMENT '变动前数量',
    `change_qty` int NOT NULL COMMENT '变动数量(入库+ 出库-)',
    `after_qty` int NOT NULL COMMENT '变动后数量',
    `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`log_id`) USING BTREE,
    INDEX `idx_log_goods_time` (`goods_id` ASC, `create_time` ASC) USING BTREE,
    INDEX `idx_log_biz_no` (`biz_no` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '库存流水' ROW_FORMAT = DYNAMIC;

INSERT INTO `inventory_log` (`log_id`, `biz_type`, `biz_no`, `warehouse_id`, `location_id`, `goods_id`, `batch_no`, `before_qty`, `change_qty`, `after_qty`, `create_time`)
VALUES (1, 1, 'RK202610300001', 1, 1, 1, 'B20261030A', 0, 20, 20, '2026-10-30 10:10:00'),
       (2, 1, 'RK202610300001', 1, 2, 2, 'B20261030B', 0, 15, 15, '2026-10-30 10:10:00'),
       (3, 1, 'RK202610300008', 2, 9, 3, 'B20261030J', 0, 18, 18, '2026-10-30 14:10:00');

CREATE TABLE `stock_adjust` (
    `adjust_id` bigint NOT NULL AUTO_INCREMENT COMMENT '调整单ID',
    `adjust_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '调整单号(TZ+yyyyMMdd+4位流水)',
    `adjust_type` tinyint NOT NULL COMMENT '调整类型(1报损 2报溢 3赠品 4盘盈 5盘亏 6其他)',
    `warehouse_id` bigint NOT NULL COMMENT '仓库ID(关联warehouse.warehouse_id)',
    `location_id` bigint NOT NULL COMMENT '库位ID(关联location.location_id)',
    `goods_id` bigint NOT NULL COMMENT '商品ID(关联goods.goods_id)',
    `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '' COMMENT '批次号(无批次填空字符串)',
    `qty` int NOT NULL COMMENT '调整数量(带符号：报损/盘亏为负，报溢/赠品/盘盈为正)',
    `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '调整原因',
    `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态(0草稿 1待审核 2已审核 3已执行 4已取消)',
    `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '制单人',
    `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`adjust_id`) USING BTREE,
    UNIQUE INDEX `uk_adjust_no` (`adjust_no` ASC) USING BTREE,
    INDEX `idx_adjust_goods` (`goods_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '库存调整单' ROW_FORMAT = DYNAMIC;

-- 示例
INSERT INTO `stock_adjust` (`adjust_id`, `adjust_no`, `adjust_type`, `warehouse_id`, `location_id`, `goods_id`, `batch_no`, `qty`, `reason`, `status`, `create_by`, `create_time`, `remark`)
VALUES (1, 'TZ202610300001', 1, 1, 1, 1, 'B20261030A', -2, '抽检发现包装破损', 0, 'admin', '2026-10-30 15:00:00', '草稿：待核实'),
       (2, 'TZ202610300002', 2, 1, 2, 2, 'B20261030B', 5, '实物盘点数量多于系统记录', 1, 'admin', '2026-10-30 15:10:00', '待审核'),
       (3, 'TZ202610300003', 3, 2, 9, 3, 'B20261030J', 3, '供应商赠送样品', 2, 'admin', '2026-10-30 15:20:00', '已审核：可执行调整'),
       (4, 'TZ202610300004', 4, 2, 9, 3, 'B20261030J', 2, '盘点发现账外库存', 0, 'admin', '2026-10-30 15:30:00', '盘盈草稿'),
       (5, 'TZ202610300005', 5, 1, 1, 1, 'B20261030A', -1, '盘点差异复核后取消', 4, 'admin', '2026-10-30 15:40:00', '已取消：未影响库存'),
       (6, 'TZ202610300006', 6, 1, 2, 2, 'B20261030B', -1, '其他原因调整示例', 1, 'admin', '2026-10-30 15:50:00', '待审核');

-- 移库单
CREATE TABLE `stock_move` (
    `move_id` bigint NOT NULL AUTO_INCREMENT COMMENT '移库单ID',
    `move_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '移库单号',
    `warehouse_id` bigint NOT NULL COMMENT '仓库ID(关联warehouse.warehouse_id)',
    `goods_id` bigint NOT NULL COMMENT '商品ID(关联goods.goods_id)',
    `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '' COMMENT '批次号(无批次填空字符串)',
    `from_location_id` bigint NOT NULL COMMENT '源库位ID(关联location.location_id)',
    `to_location_id` bigint NOT NULL COMMENT '目标库位ID(关联location.location_id)',
    `qty` int NOT NULL COMMENT '移库数量(正数)',
    `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态(0待移库 1已完成 2已取消)',
    `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '制单人',
    `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`move_id`) USING BTREE,
    UNIQUE INDEX `uk_move_no` (`move_no` ASC) USING BTREE,
    INDEX `idx_move_goods` (`goods_id` ASC) USING BTREE,
    INDEX `idx_move_warehouse` (`warehouse_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '移库单' ROW_FORMAT = DYNAMIC;

-- 示例
INSERT INTO `stock_move` (`move_id`, `move_no`, `warehouse_id`, `goods_id`, `batch_no`, `from_location_id`, `to_location_id`, `qty`, `status`, `create_by`, `create_time`, `remark`)
VALUES (1, 'YK202610300001', 1, 1, 'B20261030A', 1, 3, 4, 0, 'admin', '2026-10-30 16:00:00', '中央仓货架内移库，待执行'),
       (2, 'YK202610300002', 1, 2, 'B20261030B', 2, 4, 3, 0, 'admin', '2026-10-30 16:10:00', '中央仓库区间移库，待执行'),
       (3, 'YK202610300003', 2, 3, 'B20261030J', 9, 10, 2, 2, 'admin', '2026-10-30 16:20:00', '高新分仓移库计划已取消');

-- 盘点单
CREATE TABLE `stock_check` (
    `check_id` bigint NOT NULL AUTO_INCREMENT COMMENT '盘点单ID',
    `check_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '盘点单号',
    `scope` tinyint NOT NULL COMMENT '盘点范围(1全仓 2按库区 3按商品分类 4按指定商品)',
    `warehouse_id` bigint NOT NULL COMMENT '仓库ID(关联warehouse.warehouse_id)',
    `area_id` bigint NULL DEFAULT NULL COMMENT '库区ID(scope=2时填写，关联area.area_id)',
    `category_id` bigint NULL DEFAULT NULL COMMENT '商品分类ID(scope=3时填写，含子分类)',
    `goods_ids` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '指定商品ID列表(scope=4时填写，逗号分隔)',
    `total_items` int NOT NULL DEFAULT 0 COMMENT '盘点明细条数(快照生成后)',
    `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态(0待盘点 1盘点中 2待审核 3已完成 4已取消)',
    `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '制单人',
    `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`check_id`) USING BTREE,
    UNIQUE INDEX `uk_check_no` (`check_no` ASC) USING BTREE,
    INDEX `idx_check_warehouse` (`warehouse_id` ASC) USING BTREE,
    INDEX `idx_check_status` (`status` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '盘点单' ROW_FORMAT = DYNAMIC;


INSERT INTO `stock_check` (`check_id`, `check_no`, `scope`, `warehouse_id`, `area_id`, `category_id`, `goods_ids`, `total_items`, `status`, `create_by`, `create_time`, `remark`)
VALUES (1, 'PD202610300001', 1, 1, NULL, NULL, NULL, 2, 0, 'admin', '2026-10-30 17:00:00', '中央仓全仓盘点，待开始'),
       (2, 'PD202610300002', 2, 1, 1, NULL, NULL, 2, 1, 'admin', '2026-10-30 17:10:00', '中央仓存储一区正在盘点'),
       (3, 'PD202610300003', 3, 2, NULL, 13, NULL, 1, 2, 'admin', '2026-10-30 17:20:00', '高新分仓数码配件分类待审核'),
       (4, 'PD202610300004', 4, 1, NULL, NULL, '2', 1, 3, 'admin', '2026-10-30 17:30:00', '指定商品盘点完成，数量一致'),
       (5, 'PD202610300005', 4, 1, NULL, NULL, '1,2', 0, 4, 'admin', '2026-10-30 17:40:00', '指定商品盘点计划已取消');

-- 盘点明细
CREATE TABLE `stock_check_item` (
    `item_id` bigint NOT NULL AUTO_INCREMENT COMMENT '明细ID',
    `check_id` bigint NOT NULL COMMENT '盘点单ID(关联stock_check.check_id)',
    `goods_id` bigint NOT NULL COMMENT '商品ID(关联goods.goods_id)',
    `location_id` bigint NOT NULL COMMENT '库位ID(关联location.location_id)',
    `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '' COMMENT '批次号(无批次填空字符串)',
    `book_qty` int NOT NULL COMMENT '账面数量(创建时快照固化)',
    `actual_qty` int NULL DEFAULT NULL COMMENT '实盘数量(未盘点时为NULL)',
    `diff_qty` int NULL DEFAULT NULL COMMENT '差异数量(实盘-账面，提交时计算)',
    PRIMARY KEY (`item_id`) USING BTREE,
    INDEX `idx_item_check` (`check_id` ASC) USING BTREE,
    INDEX `idx_item_goods` (`goods_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '盘点单明细' ROW_FORMAT = DYNAMIC;

INSERT INTO `stock_check_item` (`item_id`, `check_id`, `goods_id`, `location_id`, `batch_no`, `book_qty`, `actual_qty`, `diff_qty`)
VALUES (1, 1, 1, 1, 'B20261030A', 20, NULL, NULL),
       (2, 1, 2, 2, 'B20261030B', 15, NULL, NULL),
       (3, 2, 1, 1, 'B20261030A', 20, 19, NULL),
       (4, 2, 2, 2, 'B20261030B', 15, NULL, NULL),
       (5, 3, 3, 9, 'B20261030J', 18, 20, 2),
       (6, 4, 2, 2, 'B20261030B', 15, 15, 0);
