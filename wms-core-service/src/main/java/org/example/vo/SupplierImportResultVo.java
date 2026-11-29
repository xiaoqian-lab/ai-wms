package org.example.vo;

import java.util.List;

/** 导入统计及逐行失败明细。 */
public record SupplierImportResultVo(int success, int failed, List<String> errors) {}
