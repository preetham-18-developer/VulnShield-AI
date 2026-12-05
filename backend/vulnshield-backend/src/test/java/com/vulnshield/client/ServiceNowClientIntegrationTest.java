package com.vulnshield.client;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ServiceNowClientIntegrationTest {

    @Autowired
    private ServiceNowClient client;

    @Value("${app.servicenow.base-url}")
    private String baseUrl;

    @Value("${app.servicenow.username}")
    private String username;

    @Value("${app.servicenow.password}")
    private String password;

    @Value("${SERVICENOW_TEST_SYS_ID}")
    private String sysId;

    @Test
    void testServiceNowConnection() {

        var response = client.getRecord(
                baseUrl,
                username,
                password,
                "sys_user",
                sysId,
                "vulnshield-connection-test"
        );

        assertNotNull(response);
        assertEquals(sysId, response.sysId());

        System.out.println("ServiceNow connection successful!");
    }
}