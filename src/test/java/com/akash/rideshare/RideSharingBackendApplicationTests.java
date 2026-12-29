package com.akash.rideshare;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
@SpringBootTest(properties = {
        "spring.mail.username=test@example.com",
        "spring.mail.password=test-password"
})
class RideSharingBackendApplicationTests {

    @Test
    void contextLoads() {
    }

}
