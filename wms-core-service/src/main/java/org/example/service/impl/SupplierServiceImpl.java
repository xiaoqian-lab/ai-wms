package org.example.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.entity.Supplier;
import org.example.enums.BaseCode;
import org.example.exception.SupplierException;
import org.example.mapper.SupplierMapper;
import org.example.service.SupplierService;
import org.example.vo.PageVo;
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

        Page<Supplier> page = supplierMapper.selectPage(new Page<>(pageNum, pageSize), query);
        return new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getPages(), page.getRecords());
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

    private void containsIfPresent(LambdaQueryWrapper<Supplier> query, SFunction<Supplier, String> field, String value) {
        if (StrUtil.isNotBlank(value)) {
            query.like(field, StrUtil.trim(value));
        }
    }
}
