package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.exception.ExcelAnalysisException;
import org.example.dto.GoodsImportDto;
import org.example.vo.GoodsImportResultVo;
import org.example.exception.GoodsException;
import org.springframework.web.multipart.MultipartFile;
import java.util.ArrayList;
import java.util.Map;
import com.alibaba.excel.write.style.column.SimpleColumnWidthStyleStrategy;
import jakarta.servlet.http.HttpServletResponse;
import org.example.vo.GoodsExportVo;
import org.springframework.http.HttpHeaders;
import java.io.IOException;
import java.io.BufferedInputStream;
import org.apache.poi.poifs.filesystem.FileMagic;
import java.nio.charset.StandardCharsets;
import java.net.URLEncoder;
import java.util.List;
import java.util.Collections;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.common.ApiResponse;
import org.example.entity.Goods;
import org.example.enums.BaseCode;
import org.example.service.GoodsService;
import org.example.vo.PageVo;
import org.springframework.web.bind.annotation.*;

@Tag(name = "商品管理", description = "商品信息查询相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("/wms/goods")
public class GoodsController {

    private final GoodsService goodsService;

    /**
     * 查询商品列表
     */
    @Operation(summary = "查询商品列表", description = "支持按商品编码、名称等字段模糊筛选，条件 AND 组合，分页返回")
    @GetMapping
    public ApiResponse<PageVo<Goods>> listGoods(
            Goods goods,
            @RequestParam(name = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") int pageSize) {
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(),
                goodsService.listGoods(goods, pageNum, pageSize));
    }

    /**
     * 根据商品Id查询商品信息
     */
    @Operation(summary = "根据商品ID查询商品信息")
    @GetMapping("/{goodsId}")
    public ApiResponse<Goods> selectGoodsById(@PathVariable("goodsId") Long goodsId) {
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(),
                goodsService.selectGoodsById(goodsId));
    }

    /**
     * 新增商品
     */
    @Operation(summary = "新增商品", description = "创建商品，商品编码需唯一")
    @PostMapping
    public ApiResponse<Goods> insertGoods(@RequestBody Goods goods) {
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(),
                goodsService.insertGoods(goods));
    }

    @Operation(summary = "修改商品")
    @PutMapping("/{goodsId}")
    public ApiResponse<Goods> updateGoods(@PathVariable("goodsId") Long goodsId,
                                                @RequestBody Goods goods) {
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(),
                goodsService.updateGoods(goodsId, goods));
    }

    @Operation(summary = "删除商品", description = "单条和批量共用，多个ID用逗号分隔；整批校验并删除")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteGoods(@PathVariable("id") Long[] id) {
        goodsService.deleteGoods(id);
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(), null);
    }

    /**
     * 导出商品Excel表
     */
    @Operation(summary = "导出商品Excel", description = "按列表相同条件筛选，导出全部匹配商品，不受分页限制")
    @GetMapping("/export")
    public void exportGoods(Goods goods, HttpServletResponse response) throws IOException {
        List<GoodsExportVo> list = goodsService.exportGoods(goods);

        // 设置响应头，指定文件名称
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("商品数据", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename*=utf-8''" + fileName + ".xlsx");

        EasyExcel.write(response.getOutputStream(), GoodsExportVo.class)
                .autoCloseStream(false).sheet("商品").doWrite(list);
    }

    /**
     * 下载导入模板
     */
    @Operation(summary = "下载商品导入模板")
    @GetMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("商品导入模板", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename*=utf-8''" + fileName + ".xlsx");

        // 构造一条示例数据
        GoodsExportVo demo = new GoodsExportVo();
        demo.setGoodsCode("DEMO_GOODS001");
        demo.setGoodsName("示例商品");
        demo.setCategoryId(null);
        demo.setSpec("标准型号");
        demo.setUnit("个");
        demo.setMinStock(10);
        demo.setMaxStock(100);
        demo.setStatus(1);
        demo.setRemark("示例备注，导入前请删除此示例行");

        List<List<String>> notes = List.of(
                List.of("商品编码、商品名称、分类ID必填。编码最多50字且唯一，名称最多100字。"),
                List.of("分类ID必须是系统中已存在的分类，请在商品管理分类选择器中查询ID；示例行分类ID需自行填写。"),
                List.of("规格型号最多100字，基本单位20字，备注500字。状态填写启用、停用、0或1，留空默认启用。"),
                List.of("安全库存下限为非负整数，留空默认0；库存上限留空表示不限，否则必须不小于下限。整数最大2147483647。"),
                List.of("在商品工作表填写数据，保留首行表头与列顺序，导入前删除示例行；合法行入库，失败行返回原因。")
        );
        try (var writer = EasyExcel.write(response.getOutputStream()).autoCloseStream(false).build()) {
            writer.write(notes, EasyExcel.writerSheet(0, "填写说明")
                    .head(List.of(List.of("填写注意事项"))).registerWriteHandler(new SimpleColumnWidthStyleStrategy(110)).build());
            writer.write(Collections.singletonList(demo), EasyExcel.writerSheet(1, "商品")
                    .head(GoodsExportVo.class).registerWriteHandler(new SimpleColumnWidthStyleStrategy(24)).build());
        }
    }

    /**
     * 导入商品Excel，合法行入库，失败行返回明细。
     */
    @Operation(summary = "导入商品Excel", description = "上传模板文件，读取商品工作表，逐行校验并返回成功/失败数量及错误明细")
    @PostMapping(value = "/import", consumes = "multipart/form-data")
    public ApiResponse<GoodsImportResultVo> importGoods(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new GoodsException(BaseCode.INVALID_ARGUMENT, "请选择非空Excel文件");
        }
        if (file.getSize() > 5L * 1024 * 1024) {
            throw new GoodsException(BaseCode.FILE_TOO_LARGE);
        }
        var rows = new ArrayList<GoodsImportDto>();
        boolean[] goodsSheetFound = {false};
        try (var input = new BufferedInputStream(file.getInputStream())) {
            var magic = FileMagic.valueOf(input);
            if (magic != FileMagic.OOXML && magic != FileMagic.OLE2) {
                throw new GoodsException(BaseCode.INVALID_ARGUMENT, "文件格式无效，请上传xls或xlsx文件");
            }
            EasyExcel.read(input, GoodsImportDto.class, new AnalysisEventListener<GoodsImportDto>() {
                @Override
                public void invokeHeadMap(Map<Integer, String> head, AnalysisContext context) {
                    goodsSheetFound[0] = true;
                    String[] names = {"商品编码", "商品名称", "分类ID", "规格型号", "基本单位", "安全库存下限", "库存上限", "状态", "备注"};
                    for (int i = 0; i < names.length; i++) {
                        if (!names[i].equals(head.get(i))) {
                            throw new GoodsException(BaseCode.INVALID_ARGUMENT, "模板表头不正确，请下载最新模板填写");
                        }
                    }
                }

                @Override
                public void invoke(GoodsImportDto data, AnalysisContext context) {
                    if (rows.size() >= 10000) {
                        throw new GoodsException(BaseCode.INVALID_ARGUMENT, "单次最多导入10000条数据，请拆分文件");
                    }
                    data.setRowNumber(context.readRowHolder().getRowIndex() + 1);
                    rows.add(data);
                }

                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {}
            }).headRowNumber(1).sheet("商品").doRead();
        } catch (ExcelAnalysisException | IOException e) {
            throw new GoodsException(BaseCode.INVALID_ARGUMENT, "Excel读取失败，请使用最新模板填写有效数据");
        }
        if (!goodsSheetFound[0]) {
            throw new GoodsException(BaseCode.INVALID_ARGUMENT, "未找到商品工作表，请使用最新模板");
        }
        var result = goodsService.importGoods(rows);
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(),
                "导入完成：成功" + result.success() + "条，失败" + result.failed() + "条", result);
    }
}
