package org.example;

import org.example.enums.BaseCode;
import org.example.exception.StockInException;
import org.example.utils.SecurityUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class SecurityUtilsTests {
    @AfterEach
    void clearRequest() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void readsUsernameFromAuthenticatedRbacResponse() {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var securityUtils = new SecurityUtils(builder, "http://localhost:8081");
        var request = new MockHttpServletRequest();
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer signed-token");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        server.expect(once(), requestTo("http://localhost:8081/api/me"))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer signed-token"))
                .andRespond(withSuccess("{\"code\":200,\"data\":{\"username\":\"tester\"}}", MediaType.APPLICATION_JSON));

        assertEquals("tester", securityUtils.getCurrentUsername());
        server.verify();
    }

    @Test
    void refusesMissingBearerToken() {
        var securityUtils = new SecurityUtils(RestClient.builder(), "http://localhost:8081");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));

        var error = assertThrows(StockInException.class, securityUtils::getCurrentUsername);
        assertEquals(BaseCode.UNAUTHORIZED, error.getBaseCode());
    }
}
