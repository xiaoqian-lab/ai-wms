package org.example.service;

import org.example.entity.Supplier;
import org.example.vo.PageVo;

public interface SupplierService {

    PageVo<Supplier> listSuppliers(Supplier supplier, int pageNum, int pageSize);

    Supplier selectSupplierById(Long id);

    Supplier insertSupplier(Supplier supplier);
}
