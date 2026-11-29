package org.example.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.entity.Customer;
import org.example.dto.CustomerImportDto;
import org.example.vo.CustomerImportResultVo;
import java.util.ArrayList;
import org.example.enums.BaseCode;
import org.example.exception.CustomerException;
import org.example.mapper.CustomerMapper;
import org.example.service.CustomerService;
import org.example.vo.PageVo;
import org.example.vo.CustomerExportVo;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private CustomerMapper customerMapper;

    @Override
    public PageVo<Customer> listCustomers(Customer filter, int pageNum, int pageSize) {
        if (pageNum < 1 || pageSize < 1 || pageSize > 100) {
            throw new CustomerException(BaseCode.INVALID_ARGUMENT,"pageNum 必须大于 0，pageSize 必须在 1 到 100 之间");
        }
        Page<Customer> page = customerMapper.selectPage(new Page<>(pageNum, pageSize), customerQuery(filter));
        return new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getPages(), page.getRecords());
    }

    @Override
    public List<CustomerExportVo> exportCustomers(Customer filter) {
        return customerMapper.selectList(customerQuery(filter)).stream()
                .map(CustomerExportVo::fromCustomer).toList();
    }

    private LambdaQueryWrapper<Customer> customerQuery(Customer filter) {
        Integer status = filter.getStatus();
        if (status != null && status != 0 && status != 1) {
            throw new CustomerException(BaseCode.INVALID_ARGUMENT,"status 仅支持 0（停用）或 1（启用）");
        }
        var query = Wrappers.lambdaQuery(Customer.class)
                .eq(filter.getCustomerId() != null, Customer::getCustomerId, filter.getCustomerId())
                .eq(status != null, Customer::getStatus, status)
                .eq(filter.getCreateTime() != null, Customer::getCreateTime, filter.getCreateTime())
                .eq(filter.getUpdateTime() != null, Customer::getUpdateTime, filter.getUpdateTime())
                .orderByAsc(Customer::getCustomerId);
        containsIfPresent(query, Customer::getCustomerName, filter.getCustomerName());
        containsIfPresent(query, Customer::getContact, filter.getContact());
        containsIfPresent(query, Customer::getPhone, filter.getPhone());
        containsIfPresent(query, Customer::getAddress, filter.getAddress());
        containsIfPresent(query, Customer::getCreateBy, filter.getCreateBy());
        containsIfPresent(query, Customer::getUpdateBy, filter.getUpdateBy());
        containsIfPresent(query, Customer::getRemark, filter.getRemark());

        return query;
    }

    @Override
    public Customer selectCustomerById(Long id) {
        if (id == null || id <= 0) {
            throw new CustomerException(BaseCode.INVALID_ARGUMENT,"customerId 必须为正整数");
        }
        Customer customer = customerMapper.selectById(id);
        if (customer == null) {
            throw new CustomerException(BaseCode.CUSTOMER_NOT_FOUND, BaseCode.CUSTOMER_NOT_FOUND.getMsg() + "（ID " + id + "）");
        }
        return customer;
    }

    @Override
    public Customer insertCustomer(Customer customer) {
        validateFields(customer);
        String name = StrUtil.trim(customer.getCustomerName());
        if (StrUtil.isBlank(name)) {
            throw new CustomerException(BaseCode.INVALID_ARGUMENT,"客户名称不能为空");
        }
        Integer status = customer.getStatus();
        if (status != null && status != 0 && status != 1) {
            throw new CustomerException(BaseCode.INVALID_ARGUMENT,"status 仅支持 0（停用）或 1（启用）");
        }

        customer.setCustomerName(name);
        customer.setContact(StrUtil.trim(customer.getContact()));
        customer.setPhone(StrUtil.trim(customer.getPhone()));
        customer.setAddress(StrUtil.trim(customer.getAddress()));
        customer.setRemark(StrUtil.trim(customer.getRemark()));
        if (status == null) {
            customer.setStatus(1);
        }
        // 重置自动生成/审计字段，避免客户端传入
        customer.setCustomerId(null);
        customer.setCreateBy(null);
        customer.setUpdateBy(null);
        customer.setCreateTime(null);
        customer.setUpdateTime(null);

        customerMapper.insert(customer);
        return customer;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public Customer updateCustomer(Long id, Customer input) {
        selectCustomerById(id);
        validateFields(input);
        // 仅更新可编辑字段；空文本可清除，审计字段不接受客户端覆盖。
        var update = Wrappers.lambdaUpdate(Customer.class)
                .eq(Customer::getCustomerId, id)
                .set(Customer::getCustomerName, StrUtil.trim(input.getCustomerName()))
                .set(Customer::getContact, StrUtil.trim(input.getContact()))
                .set(Customer::getPhone, StrUtil.trim(input.getPhone()))
                .set(Customer::getAddress, StrUtil.trim(input.getAddress()))
                .set(Customer::getRemark, StrUtil.trim(input.getRemark()))
                .set(input.getStatus() != null, Customer::getStatus, input.getStatus());
        customerMapper.update(null, update);
        return selectCustomerById(id);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void deleteCustomer(Long id) {
        selectCustomerById(id);
        if (customerMapper.deleteById(id) == 0) {
            throw new CustomerException(BaseCode.CUSTOMER_NOT_FOUND);
        }
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void deleteCustomers(List<Long> customerIds) {
        if (customerIds == null || customerIds.isEmpty() || customerIds.size() > 1000
                || customerIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new CustomerException(BaseCode.INVALID_ARGUMENT, "customerIds 必须包含1到1000个正整数ID");
        }
        var ids = new java.util.LinkedHashSet<>(customerIds);
        long found = customerMapper.selectCount(Wrappers.lambdaQuery(Customer.class)
                .in(Customer::getCustomerId, ids));
        if (found != ids.size()) {
            throw new CustomerException(BaseCode.CUSTOMER_NOT_FOUND, "部分客户不存在，请刷新后重试");
        }
        int deleted = customerMapper.delete(Wrappers.lambdaQuery(Customer.class)
                .in(Customer::getCustomerId, ids));
        if (deleted != ids.size()) {
            // 并发删除导致数量变化时抛出异常，由事务回滚整批删除。
            throw new CustomerException(BaseCode.CUSTOMER_NOT_FOUND, "客户数据已发生变化，请刷新后重试");
        }
    }

    @Override
    public CustomerImportResultVo importCustomers(List<CustomerImportDto> list) {
        if (list == null || list.isEmpty()) {
            throw new CustomerException(BaseCode.INVALID_ARGUMENT, "导入失败，Excel中没有数据");
        }
        var errors = new ArrayList<String>();
        int success = 0;
        for (int i = 0; i < list.size(); i++) {
            CustomerImportDto input = list.get(i);
            int row = input.getRowNumber() == null ? i + 2 : input.getRowNumber();
            String status = StrUtil.trim(input.getStatus());
            if (StrUtil.isNotBlank(status) && !List.of("启用", "停用", "0", "1").contains(status)) {
                errors.add("第" + row + "行：状态只能填写启用、停用、0或1");
                continue;
            }
            Customer customer = new Customer();
            customer.setCustomerName(input.getCustomerName());
            customer.setContact(input.getContact());
            customer.setPhone(input.getPhone());
            customer.setAddress(input.getAddress());
            customer.setRemark(input.getRemark());
            customer.setStatus("停用".equals(status) || "0".equals(status) ? 0 : 1);
            try {
                insertCustomer(customer);
                success++;
            } catch (CustomerException e) {
                errors.add("第" + row + "行：" + e.getMessage());
            }
        }
        return new CustomerImportResultVo(success, errors.size(), List.copyOf(errors));
    }

    private void validateFields(Customer input) {
        if (StrUtil.isBlank(input.getCustomerName())) {
            throw new CustomerException(BaseCode.INVALID_ARGUMENT, "客户名称不能为空");
        }
        if (input.getStatus() != null && input.getStatus() != 0 && input.getStatus() != 1) {
            throw new CustomerException(BaseCode.INVALID_ARGUMENT, "状态仅支持 0 或 1");
        }
        checkLength(input.getCustomerName(), 100);
        checkLength(input.getContact(), 50);
        checkLength(input.getPhone(), 20);
        checkLength(input.getAddress(), 255);
        checkLength(input.getRemark(), 500);
    }

    private void checkLength(String value, int limit) {
        if (value != null && value.trim().length() > limit) {
            throw new CustomerException(BaseCode.INVALID_ARGUMENT, "字段长度超过上限 " + limit);
        }
    }

    private void containsIfPresent(LambdaQueryWrapper<Customer> query, SFunction<Customer, String> field, String value) {
        if (StrUtil.isNotBlank(value)) {
            query.like(field, StrUtil.trim(value));
        }
    }
}
