package org.example.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record PageVo<T>(
        @Schema(description = "当前页码") long pageNum,
        @Schema(description = "每页条数") long pageSize,
        @Schema(description = "总记录数") long total,
        @Schema(description = "总页数") long pages,
        @Schema(description = "当前页数据") List<T> records) {}
