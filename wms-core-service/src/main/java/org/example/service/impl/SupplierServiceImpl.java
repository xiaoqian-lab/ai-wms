package org.example.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.entity.Supplier;
import org.example.dto.SupplierImportDto;
import org.example.vo.SupplierImportResultVo;
import java.util.ArrayList;
import java.util.HashSet;
import org.springframework.dao.DuplicateKeyException;
import org.example.enums.BaseCode;
import org.example.exception.SupplierException;
import org.example.mapper.SupplierMapper;
import org.example.service.SupplierService;
import org.example.vo.PageVo;
import org.example.vo.SupplierExportVo;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SupplierServiceImpl implements SupplierService {

    @Autowired
    private SupplierMapper supplierMapper;

    @Override
    public PageVo<Supplier> listSuppliers(Supplier filter, int pageNum, int pageSize) {
        if (pageNum < 1 || pageSize < 1 || pageSize > 100) {
            throw new SupplierException(BaseCode.INVALID_ARGUMENT,"pageNum 必须大于 0，pageSize 必须在 1 到 100 之间");
        }
        Page<Supplier> page = supplierMapper.selectPage(new Page<>(pageNum, pageSize), supplierQuery(filter));
        return new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getPages(), page.getRecords());
    }

    @Override
    public List<SupplierExportVo> exportSuppliers(Supplier filter) {
        return supplierMapper.selectList(supplierQuery(filter)).stream()
                .map(SupplierExportVo::fromSupplier).toList();
    }

    private LambdaQueryWrapper<Supplier> supplierQuery(Supplier filter) {
        Integer status = filter.getStatus();
        if (status != null && status != 0 && status != 1) {
            throw new SupplierException(BaseCode.INVALID_ARGUMENT,"status 仅支持 0（停用）或 1（启用）");
        }
        var query = Wrappers.lambdaQuery(Supplier.class)
                .eq(filter.getSupplierId() != null, Supplier::getSupplierId, filter.getSupplierId())
                .eq(status != null, Supplier::getStatus, status)
                .eq(filter.getCreateTime() != null, Supplier::getCreateTime, filter.getCreateTime())
                .eq(filter.getUpdateTime() != null, Supplier::getUpdateTime, filter.getUpdateTime())
                .orderByAsc(Supplier::getSupplierId);
        containsIfPresent(query, Supplier::getSupplierCode, filter.getSupplierCode());
        containsIfPresent(query, Supplier::getSupplierName, filter.getSupplierName());
        containsIfPresent(query, Supplier::getContact, filter.getContact());
        containsIfPresent(query, Supplier::getPhone, filter.getPhone());
        containsIfPresent(query, Supplier::getAddress, filter.getAddress());
        containsIfPresent(query, Supplier::getCreateBy, filter.getCreateBy());
        containsIfPresent(query, Supplier::getUpdateBy, filter.getUpdateBy());
        containsIfPresent(query, Supplier::getRemark, filter.getRemark());

        return query;
    }

    @Override
    public Supplier selectSupplierById(Long id) {
        if (id == null || id <= 0) {
            throw new SupplierException(BaseCode.INVALID_ARGUMENT,"supplierId 必须为正整数");
        }
        Supplier supplier = supplierMapper.selectById(id);
        if (supplier == null) {
            throw new SupplierException(BaseCode.SUPPLIER_NOT_FOUND, BaseCode.SUPPLIER_NOT_FOUND.getMsg() + "（ID " + id + "）");
        }
        return supplier;
    }

    @Override
    public Supplier insertSupplier(Supplier supplier) {
        validateFields(supplier);
        String code = StrUtil.trim(supplier.getSupplierCode());
        String name = StrUtil.trim(supplier.getSupplierName());
        if (StrUtil.isBlank(code)) {
            throw new SupplierException(BaseCode.INVALID_ARGUMENT,"供应商编码不能为空");
        }
        if (StrUtil.isBlank(name)) {
            throw new SupplierException(BaseCode.INVALID_ARGUMENT,"供应商名称不能为空");
        }
        Integer status = supplier.getStatus();
        if (status != null && status != 0 && status != 1) {
            throw new SupplierException(BaseCode.INVALID_ARGUMENT,"status 仅支持 0（停用）或 1（启用）");
        }
        if (supplierMapper.selectCount(Wrappers.lambdaQuery(Supplier.class)
                .eq(Supplier::getSupplierCode, code)) > 0) {
            throw new SupplierException(BaseCode.SUPPLIER_CODE_EXISTS, BaseCode.SUPPLIER_CODE_EXISTS.getMsg() + "（编码 " + code + "）");
        }

        supplier.setSupplierCode(code);
        supplier.setSupplierName(name);
        supplier.setContact(StrUtil.trim(supplier.getContact()));
        supplier.setPhone(StrUtil.trim(supplier.getPhone()));
        supplier.setAddress(StrUtil.trim(supplier.getAddress()));
        supplier.setRemark(StrUtil.trim(supplier.getRemark()));
        if (status == null) {
            supplier.setStatus(1);
        }
        // 重置自动生成/审计字段，避免客户端传入
        supplier.setSupplierId(null);
        supplier.setCreateBy(null);
        supplier.setUpdateBy(null);
        supplier.setCreateTime(null);
        supplier.setUpdateTime(null);

        supplierMapper.insert(supplier);
        return supplier;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public Supplier updateSupplier(Long id, Supplier input) {
        selectSupplierById(id);
        validateFields(input);
        String code = StrUtil.trim(input.getSupplierCode());
        if (supplierMapper.selectCount(Wrappers.lambdaQuery(Supplier.class)
                .eq(Supplier::getSupplierCode, code).ne(Supplier::getSupplierId, id)) > 0) {
            throw new SupplierException(BaseCode.SUPPLIER_CODE_EXISTS);
        }
        // 仅更新可编辑字段；空文本可清除，审计字段不接受客户端覆盖。
        var update = Wrappers.lambdaUpdate(Supplier.class)
                .eq(Supplier::getSupplierId, id)
                .set(Supplier::getSupplierCode, code)
                .set(Supplier::getSupplierName, StrUtil.trim(input.getSupplierName()))
                .set(Supplier::getContact, StrUtil.trim(input.getContact()))
                .set(Supplier::getPhone, StrUtil.trim(input.getPhone()))
                .set(Supplier::getAddress, StrUtil.trim(input.getAddress()))
                .set(Supplier::getRemark, StrUtil.trim(input.getRemark()))
                .set(input.getStatus() != null, Supplier::getStatus, input.getStatus());
        supplierMapper.update(null, update);
        return selectSupplierById(id);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void deleteSupplier(Long id) {
        selectSupplierById(id);
        if (supplierMapper.deleteById(id) == 0) {
            throw new SupplierException(BaseCode.SUPPLIER_NOT_FOUND);
        }
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void deleteSuppliers(List<Long> supplierIds) {
        if (supplierIds == null || supplierIds.isEmpty() || supplierIds.size() > 1000
                || supplierIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new SupplierException(BaseCode.INVALID_ARGUMENT, "supplierIds 必须包含1到1000个正整数ID");
        }
        var ids = new java.util.LinkedHashSet<>(supplierIds);
        long found = supplierMapper.selectCount(Wrappers.lambdaQuery(Supplier.class)
                .in(Supplier::getSupplierId, ids));
        if (found != ids.size()) {
            throw new SupplierException(BaseCode.SUPPLIER_NOT_FOUND, "部分供应商不存在，请刷新后重试");
        }
        int deleted = supplierMapper.delete(Wrappers.lambdaQuery(Supplier.class)
                .in(Supplier::getSupplierId, ids));
        if (deleted != ids.size()) {
            // 并发删除导致数量变化时抛出异常，由事务回滚整批删除。
            throw new SupplierException(BaseCode.SUPPLIER_NOT_FOUND, "供应商数据已发生变化，请刷新后重试");
        }
    }

    @Override
    public SupplierImportResultVo importSuppliers(List<SupplierImportDto> list) {
        if (list == null || list.isEmpty()) {
            throw new SupplierException(BaseCode.INVALID_ARGUMENT, "导入失败，Excel中没有数据");
        }
        var errors = new ArrayList<String>();
        var codes = new HashSet<String>();
        int success = 0;
        for (int i = 0; i < list.size(); i++) {
            SupplierImportDto input = list.get(i);
            int row = input.getRowNumber() == null ? i + 2 : input.getRowNumber();
            String code = StrUtil.trim(input.getSupplierCode());
            if (StrUtil.isBlank(code)) {
                errors.add("第" + row + "行：供应商编码不能为空");
                continue;
            }
            if (StrUtil.isBlank(input.getSupplierName())) {
                errors.add("第" + row + "行：供应商名称不能为空");
                continue;
            }
            if (!codes.add(code)) {
                errors.add("第" + row + "行：供应商编码“" + code + "”在文件中重复了");
                continue;
            }
            String status = StrUtil.trim(input.getStatus());
            if (StrUtil.isNotBlank(status) && !List.of("启用", "停用", "0", "1").contains(status)) {
                errors.add("第" + row + "行：状态只能填写启用、停用、0或1");
                continue;
            }
            Supplier supplier = new Supplier();
            supplier.setSupplierCode(code);
            supplier.setSupplierName(input.getSupplierName());
            supplier.setContact(input.getContact());
            supplier.setPhone(input.getPhone());
            supplier.setAddress(input.getAddress());
            supplier.setRemark(input.getRemark());
            supplier.setStatus("停用".equals(status) || "0".equals(status) ? 0 : 1);
            try {
                // 复用新增校验，包括长度、数据库编码重复和审计字段保护。
                insertSupplier(supplier);
                success++;
            } catch (SupplierException e) {
                errors.add("第" + row + "行：" + e.getMessage());
            } catch (DuplicateKeyException e) {
                errors.add("第" + row + "行：供应商编码“" + code + "”已存在");
            }
        }
        return new SupplierImportResultVo(success, errors.size(), List.copyOf(errors));
    }

    private void validateFields(Supplier input) {
        if (StrUtil.isBlank(input.getSupplierCode()) || StrUtil.isBlank(input.getSupplierName())) {
            throw new SupplierException(BaseCode.INVALID_ARGUMENT, "供应商编码和名称不能为空");
        }
        if (input.getStatus() != null && input.getStatus() != 0 && input.getStatus() != 1) {
            throw new SupplierException(BaseCode.INVALID_ARGUMENT, "状态仅支持 0 或 1");
        }
        checkLength(input.getSupplierCode(), 50);
        checkLength(input.getSupplierName(), 100);
        checkLength(input.getContact(), 50);
        checkLength(input.getPhone(), 20);
        checkLength(input.getAddress(), 255);
        checkLength(input.getRemark(), 500);
    }

    private void checkLength(String value, int limit) {
        if (value != null && value.trim().length() > limit) {
            throw new SupplierException(BaseCode.INVALID_ARGUMENT, "字段长度超过上限 " + limit);
        }
    }

    private void containsIfPresent(LambdaQueryWrapper<Supplier> query, SFunction<Supplier, String> field, String value) {
        if (StrUtil.isNotBlank(value)) {
            query.like(field, StrUtil.trim(value));
        }
    }
}
