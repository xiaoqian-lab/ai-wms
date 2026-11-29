package org.example.service;

import org.example.entity.Goods;
import org.example.dto.GoodsImportDto;
import org.example.vo.GoodsImportResultVo;
import org.example.vo.PageVo;
import org.example.vo.GoodsExportVo;
import java.util.List;

public interface GoodsService {

    PageVo<Goods> listGoods(Goods goods, int pageNum, int pageSize);

    List<GoodsExportVo> exportGoods(Goods filter);

    Goods selectGoodsById(Long id);

    Goods insertGoods(Goods goods);
    Goods updateGoods(Long id, Goods goods);


    void deleteGoods(Long[] id);

    GoodsImportResultVo importGoods(List<GoodsImportDto> list);
}
