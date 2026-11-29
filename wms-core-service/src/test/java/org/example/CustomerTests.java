package org.example;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.example.controller.CustomerController;
import org.example.entity.Customer;
import org.example.exception.GlobalExceptionHandler;
import org.example.mapper.CustomerMapper;
import org.example.service.impl.CustomerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CustomerTests {
    CustomerMapper mapper;
    MockMvc mvc;
    @BeforeEach
    void setup() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), Customer.class);
        mapper = mock(CustomerMapper.class);
        var service = new CustomerServiceImpl();
        ReflectionTestUtils.setField(service, "customerMapper", mapper);
        mvc = MockMvcBuilders.standaloneSetup(new CustomerController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }
    @Test
    void missingDetailReturnsCustomer404() throws Exception {
        mvc.perform(get("/wms/customer/99")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(40402))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("客户不存在")));
    }
    @Test
    void emptyPageHasStableResponseShape() throws Exception {
        when(mapper.selectPage(any(Page.class), any())).thenAnswer(call -> call.getArgument(0));
        mvc.perform(get("/wms/customer")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records").isEmpty())
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.pageNum").value(1));
    }
    @Test
    void listExposesCustomerFieldsWithoutCode() throws Exception {
        var row = new Customer(); row.setCustomerId(1L); row.setCustomerName("客户甲"); row.setStatus(1);
        when(mapper.selectPage(any(Page.class), any())).thenAnswer(call -> {
            Page<Customer> page = call.getArgument(0); page.setTotal(1); page.setRecords(List.of(row)); return page;
        });
        mvc.perform(get("/wms/customer").param("customerName", "客户"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.records[0].customerName").value("客户甲"))
                .andExpect(jsonPath("$.data.records[0].customerId").value(1))
                .andExpect(jsonPath("$.data.records[0].customerCode").doesNotExist());
    }
    @Test
    void createRequiresNameAndClearsClientAuditFields() throws Exception {
        mvc.perform(post("/wms/customer").contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/wms/customer").contentType("application/json")
                .content("{\"customerName\":\" 客户甲 \",\"customerId\":99,\"createBy\":\"forged\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.customerName").value("客户甲"))
                .andExpect(jsonPath("$.data.customerId").isEmpty()).andExpect(jsonPath("$.data.createBy").isEmpty());
    }
}
