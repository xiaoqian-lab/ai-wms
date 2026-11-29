package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.exception.ExcelAnalysisException;
import org.example.dto.CustomerImportDto;
import org.example.vo.CustomerImportResultVo;
import org.example.exception.CustomerException;
import org.springframework.web.multipart.MultipartFile;
import java.util.ArrayList;
import java.util.Map;
import com.alibaba.excel.write.style.column.SimpleColumnWidthStyleStrategy;
import jakarta.servlet.http.HttpServletResponse;
import org.example.vo.CustomerExportVo;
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
import org.example.entity.Customer;
import org.example.dto.CustomerBatchDeleteDto;
import org.example.enums.BaseCode;
import org.example.service.CustomerService;
import org.example.vo.PageVo;
import org.springframework.web.bind.annotation.*;

@Tag(name = "客户管理", description = "客户信息查询相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("/wms/customer")
public class CustomerController {

    private final CustomerService customerService;

    /**
     * 查询客户列表
     */
    @Operation(summary = "查询客户列表", description = "支持按客户名称等字段模糊筛选，条件 AND 组合，分页返回")
    @GetMapping
    public ApiResponse<PageVo<Customer>> listCustomers(
            Customer customer,
            @RequestParam(name = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") int pageSize) {
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(),
                customerService.listCustomers(customer, pageNum, pageSize));
    }

    /**
     * 根据客户Id查询客户信息
     */
    @Operation(summary = "根据客户ID查询客户信息")
    @GetMapping("/{customerId}")
    public ApiResponse<Customer> selectCustomerById(@PathVariable("customerId") Long customerId) {
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(),
                customerService.selectCustomerById(customerId));
    }

    /**
     * 新增客户
     */
    @Operation(summary = "新增客户", description = "创建客户，客户名称必填")
    @PostMapping
    public ApiResponse<Customer> insertCustomer(@RequestBody Customer customer) {
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(),
                customerService.insertCustomer(customer));
    }

    @Operation(summary = "修改客户")
    @PutMapping("/{customerId}")
    public ApiResponse<Customer> updateCustomer(@PathVariable("customerId") Long customerId,
                                                @RequestBody Customer customer) {
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(),
                customerService.updateCustomer(customerId, customer));
    }

    @Operation(summary = "删除客户")
    @DeleteMapping("/{customerId}")
    public ApiResponse<Void> deleteCustomer(@PathVariable("customerId") Long customerId) {
        customerService.deleteCustomer(customerId);
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(), null);
    }

    @Operation(summary = "批量删除客户", description = "全部ID校验通过后一次删除，任一客户不存在则返回404且不删除其他数据")
    @DeleteMapping("/batch")
    public ApiResponse<Void> deleteCustomers(@RequestBody CustomerBatchDeleteDto request) {
        customerService.deleteCustomers(request.getCustomerIds());
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(), null);
    }

    /**
     * 导出客户Excel表
     */
    @Operation(summary = "导出客户Excel", description = "按列表相同条件筛选，导出全部匹配客户，不受分页限制")
    @GetMapping("/export")
    public void exportCustomers(Customer customer, HttpServletResponse response) throws IOException {
        List<CustomerExportVo> list = customerService.exportCustomers(customer);

        // 设置响应头，指定文件名称
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("客户数据", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename*=utf-8''" + fileName + ".xlsx");

        EasyExcel.write(response.getOutputStream(), CustomerExportVo.class)
                .autoCloseStream(false).sheet("客户").doWrite(list);
    }

    /**
     * 下载导入模板
     */
    @Operation(summary = "下载客户导入模板")
    @GetMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("客户导入模板", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename*=utf-8''" + fileName + ".xlsx");

        // 构造一条示例数据
        CustomerExportVo demo = new CustomerExportVo();
        demo.setCustomerName("示例客户有限公司");
        demo.setContact("张三");
        demo.setPhone("13699996666");
        demo.setAddress("xx省xx市xx区xx路xx号");
        demo.setStatus(1);
        demo.setRemark("示例备注，导入前请删除此示例行");

        List<List<String>> notes = List.of(
                List.of("客户名称必填，名称最多100字。"),
                List.of("状态填写“启用”或“停用”；联系人最多50字、电话20字、地址255字、备注500字。"),
                List.of("非必填项可留空，电话按文本填写。创建时间、更新时间无需填写。"),
                List.of("在“客户”页填写数据，保留首行表头，不修改列名或顺序；导入前删除示例行。")
        );
        try (var writer = EasyExcel.write(response.getOutputStream()).autoCloseStream(false).build()) {
            writer.write(notes, EasyExcel.writerSheet(0, "填写说明")
                    .head(List.of(List.of("填写注意事项"))).registerWriteHandler(new SimpleColumnWidthStyleStrategy(110)).build());
            writer.write(Collections.singletonList(demo), EasyExcel.writerSheet(1, "客户")
                    .head(CustomerExportVo.class).registerWriteHandler(new SimpleColumnWidthStyleStrategy(24)).build());
        }
    }

    /**
     * 导入客户Excel，合法行入库，失败行返回明细。
     */
    @Operation(summary = "导入客户Excel", description = "上传模板文件，读取客户工作表，逐行校验并返回成功/失败数量及错误明细")
    @PostMapping(value = "/import", consumes = "multipart/form-data")
    public ApiResponse<CustomerImportResultVo> importCustomers(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new CustomerException(BaseCode.INVALID_ARGUMENT, "请选择非空Excel文件");
        }
        if (file.getSize() > 5L * 1024 * 1024) {
            throw new CustomerException(BaseCode.FILE_TOO_LARGE);
        }
        var rows = new ArrayList<CustomerImportDto>();
        boolean[] customerSheetFound = {false};
        try (var input = new BufferedInputStream(file.getInputStream())) {
            var magic = FileMagic.valueOf(input);
            if (magic != FileMagic.OOXML && magic != FileMagic.OLE2) {
                throw new CustomerException(BaseCode.INVALID_ARGUMENT, "文件格式无效，请上传xls或xlsx文件");
            }
            EasyExcel.read(input, CustomerImportDto.class, new AnalysisEventListener<CustomerImportDto>() {
                @Override
                public void invokeHeadMap(Map<Integer, String> head, AnalysisContext context) {
                    customerSheetFound[0] = true;
                    String[] names = {"客户名称", "联系人", "联系电话", "地址", "状态", "备注"};
                    for (int i = 0; i < names.length; i++) {
                        if (!names[i].equals(head.get(i))) {
                            throw new CustomerException(BaseCode.INVALID_ARGUMENT, "模板表头不正确，请下载最新模板填写");
                        }
                    }
                }

                @Override
                public void invoke(CustomerImportDto data, AnalysisContext context) {
                    if (rows.size() >= 10000) {
                        throw new CustomerException(BaseCode.INVALID_ARGUMENT, "单次最多导入10000条数据，请拆分文件");
                    }
                    data.setRowNumber(context.readRowHolder().getRowIndex() + 1);
                    rows.add(data);
                }

                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {}
            }).headRowNumber(1).sheet("客户").doRead();
        } catch (ExcelAnalysisException | IOException e) {
            throw new CustomerException(BaseCode.INVALID_ARGUMENT, "Excel读取失败，请使用最新模板填写有效数据");
        }
        if (!customerSheetFound[0]) {
            throw new CustomerException(BaseCode.INVALID_ARGUMENT, "未找到客户工作表，请使用最新模板");
        }
        var result = customerService.importCustomers(rows);
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(),
                "导入完成：成功" + result.success() + "条，失败" + result.failed() + "条", result);
    }
}
