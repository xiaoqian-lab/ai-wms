package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.exception.ExcelAnalysisException;
import org.example.dto.SupplierImportDto;
import org.example.vo.SupplierImportResultVo;
import org.example.exception.SupplierException;
import org.springframework.web.multipart.MultipartFile;
import java.util.ArrayList;
import java.util.Map;
import com.alibaba.excel.write.style.column.SimpleColumnWidthStyleStrategy;
import jakarta.servlet.http.HttpServletResponse;
import org.example.vo.SupplierExportVo;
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
import org.example.entity.Supplier;
import org.example.dto.SupplierBatchDeleteDto;
import org.example.enums.BaseCode;
import org.example.service.SupplierService;
import org.example.vo.PageVo;
import org.springframework.web.bind.annotation.*;

@Tag(name = "供应商管理", description = "供应商信息查询相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("/wms/supplier")
public class SupplierController {

    private final SupplierService supplierService;

    /**
     * 查询供应商列表
     */
    @Operation(summary = "查询供应商列表", description = "支持按供应商编码、名称等字段模糊筛选，条件 AND 组合，分页返回")
    @GetMapping
    public ApiResponse<PageVo<Supplier>> listSuppliers(
            Supplier supplier,
            @RequestParam(name = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") int pageSize) {
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(),
                supplierService.listSuppliers(supplier, pageNum, pageSize));
    }

    /**
     * 根据供应商Id查询供应商信息
     */
    @Operation(summary = "根据供应商ID查询供应商信息")
    @GetMapping("/{supplierId}")
    public ApiResponse<Supplier> selectSupplierById(@PathVariable("supplierId") Long supplierId) {
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(),
                supplierService.selectSupplierById(supplierId));
    }

    /**
     * 新增供应商
     */
    @Operation(summary = "新增供应商", description = "创建供应商，供应商编码需唯一")
    @PostMapping
    public ApiResponse<Supplier> insertSupplier(@RequestBody Supplier supplier) {
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(),
                supplierService.insertSupplier(supplier));
    }

    @Operation(summary = "修改供应商")
    @PutMapping("/{supplierId}")
    public ApiResponse<Supplier> updateSupplier(@PathVariable("supplierId") Long supplierId,
                                                @RequestBody Supplier supplier) {
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(),
                supplierService.updateSupplier(supplierId, supplier));
    }

    @Operation(summary = "删除供应商")
    @DeleteMapping("/{supplierId}")
    public ApiResponse<Void> deleteSupplier(@PathVariable("supplierId") Long supplierId) {
        supplierService.deleteSupplier(supplierId);
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(), null);
    }

    @Operation(summary = "批量删除供应商", description = "全部ID校验通过后一次删除，任一供应商不存在则返回404且不删除其他数据")
    @DeleteMapping("/batch")
    public ApiResponse<Void> deleteSuppliers(@RequestBody SupplierBatchDeleteDto request) {
        supplierService.deleteSuppliers(request.getSupplierIds());
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(), null);
    }

    /**
     * 导出供应商Excel表
     */
    @Operation(summary = "导出供应商Excel", description = "按列表相同条件筛选，导出全部匹配供应商，不受分页限制")
    @GetMapping("/export")
    public void exportSuppliers(Supplier supplier, HttpServletResponse response) throws IOException {
        List<SupplierExportVo> list = supplierService.exportSuppliers(supplier);

        // 设置响应头，指定文件名称
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("供应商数据", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename*=utf-8''" + fileName + ".xlsx");

        EasyExcel.write(response.getOutputStream(), SupplierExportVo.class)
                .autoCloseStream(false).sheet("供应商").doWrite(list);
    }

    /**
     * 下载导入模板
     */
    @Operation(summary = "下载供应商导入模板")
    @GetMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("供应商导入模板", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename*=utf-8''" + fileName + ".xlsx");

        // 构造一条示例数据
        SupplierExportVo demo = new SupplierExportVo();
        demo.setSupplierCode("DEMO_SUP001");
        demo.setSupplierName("示例供应商有限公司");
        demo.setContact("张三");
        demo.setPhone("13699996666");
        demo.setAddress("xx省xx市xx区xx路xx号");
        demo.setStatus(1);
        demo.setRemark("示例备注，导入前请删除此示例行");

        List<List<String>> notes = List.of(
                List.of("供应商编码、供应商名称必填。编码最多50字且必须唯一，名称最多100字。"),
                List.of("状态填写“启用”或“停用”；联系人最多50字、电话20字、地址255字、备注500字。"),
                List.of("非必填项可留空，电话按文本填写。创建时间、更新时间无需填写。"),
                List.of("在“供应商”页填写数据，保留首行表头，不修改列名或顺序；导入前删除示例行。")
        );
        try (var writer = EasyExcel.write(response.getOutputStream()).autoCloseStream(false).build()) {
            writer.write(notes, EasyExcel.writerSheet(0, "填写说明")
                    .head(List.of(List.of("填写注意事项"))).registerWriteHandler(new SimpleColumnWidthStyleStrategy(110)).build());
            writer.write(Collections.singletonList(demo), EasyExcel.writerSheet(1, "供应商")
                    .head(SupplierExportVo.class).registerWriteHandler(new SimpleColumnWidthStyleStrategy(24)).build());
        }
    }

    /**
     * 导入供应商Excel，合法行入库，失败行返回明细。
     */
    @Operation(summary = "导入供应商Excel", description = "上传模板文件，读取供应商工作表，逐行校验并返回成功/失败数量及错误明细")
    @PostMapping(value = "/import", consumes = "multipart/form-data")
    public ApiResponse<SupplierImportResultVo> importSuppliers(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new SupplierException(BaseCode.INVALID_ARGUMENT, "请选择非空Excel文件");
        }
        if (file.getSize() > 5L * 1024 * 1024) {
            throw new SupplierException(BaseCode.FILE_TOO_LARGE);
        }
        var rows = new ArrayList<SupplierImportDto>();
        boolean[] supplierSheetFound = {false};
        try (var input = new BufferedInputStream(file.getInputStream())) {
            var magic = FileMagic.valueOf(input);
            if (magic != FileMagic.OOXML && magic != FileMagic.OLE2) {
                throw new SupplierException(BaseCode.INVALID_ARGUMENT, "文件格式无效，请上传xls或xlsx文件");
            }
            EasyExcel.read(input, SupplierImportDto.class, new AnalysisEventListener<SupplierImportDto>() {
                @Override
                public void invokeHeadMap(Map<Integer, String> head, AnalysisContext context) {
                    supplierSheetFound[0] = true;
                    String[] names = {"供应商编码", "供应商名称", "联系人", "联系电话", "地址", "状态", "备注"};
                    for (int i = 0; i < names.length; i++) {
                        if (!names[i].equals(head.get(i))) {
                            throw new SupplierException(BaseCode.INVALID_ARGUMENT, "模板表头不正确，请下载最新模板填写");
                        }
                    }
                }

                @Override
                public void invoke(SupplierImportDto data, AnalysisContext context) {
                    if (rows.size() >= 10000) {
                        throw new SupplierException(BaseCode.INVALID_ARGUMENT, "单次最多导入10000条数据，请拆分文件");
                    }
                    data.setRowNumber(context.readRowHolder().getRowIndex() + 1);
                    rows.add(data);
                }

                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {}
            }).headRowNumber(1).sheet("供应商").doRead();
        } catch (ExcelAnalysisException | IOException e) {
            throw new SupplierException(BaseCode.INVALID_ARGUMENT, "Excel读取失败，请使用最新模板填写有效数据");
        }
        if (!supplierSheetFound[0]) {
            throw new SupplierException(BaseCode.INVALID_ARGUMENT, "未找到供应商工作表，请使用最新模板");
        }
        var result = supplierService.importSuppliers(rows);
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(),
                "导入完成：成功" + result.success() + "条，失败" + result.failed() + "条", result);
    }
}
