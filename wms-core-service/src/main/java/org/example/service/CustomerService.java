package org.example.service;

import org.example.entity.Customer;
import org.example.dto.CustomerImportDto;
import org.example.vo.CustomerImportResultVo;
import org.example.vo.PageVo;
import org.example.vo.CustomerExportVo;
import java.util.List;

public interface CustomerService {

    PageVo<Customer> listCustomers(Customer customer, int pageNum, int pageSize);

    List<CustomerExportVo> exportCustomers(Customer filter);

    Customer selectCustomerById(Long id);

    Customer insertCustomer(Customer customer);
    Customer updateCustomer(Long id, Customer customer);

    void deleteCustomer(Long id);

    void deleteCustomers(List<Long> customerIds);

    CustomerImportResultVo importCustomers(List<CustomerImportDto> list);
}
