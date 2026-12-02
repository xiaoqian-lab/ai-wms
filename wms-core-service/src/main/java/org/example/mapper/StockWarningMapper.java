package org.example.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.example.entity.StockWarning;

public interface StockWarningMapper {

    Page<StockWarning> selectStockWarning(@Param("page") Page<StockWarning> page, @Param("query") StockWarning query);

}
