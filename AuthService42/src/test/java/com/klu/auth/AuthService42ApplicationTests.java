
package com.klu.auth;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class AuthService42ApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void basicAssertionTest() {
        String serviceName = "AuthService42";

        assertThat(serviceName).isNotNull();
        assertThat(serviceName).isEqualTo("AuthService42");
    }
}
