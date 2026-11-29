package org.example.service;

import org.example.entity.Supplier;
import org.example.dto.SupplierImportDto;
import org.example.vo.SupplierImportResultVo;
import org.example.vo.PageVo;
import org.example.vo.SupplierExportVo;
import java.util.List;

public interface SupplierService {

    PageVo<Supplier> listSuppliers(Supplier supplier, int pageNum, int pageSize);

    List<SupplierExportVo> exportSuppliers(Supplier filter);

    Supplier selectSupplierById(Long id);

    Supplier insertSupplier(Supplier supplier);
    Supplier updateSupplier(Long id, Supplier supplier);

    void deleteSupplier(Long id);

    void deleteSuppliers(List<Long> supplierIds);

    SupplierImportResultVo importSuppliers(List<SupplierImportDto> list);
}
