package com.motiveschina.erp;

import com.motiveschina.erp.application.infra.DefaultCurrentUser;
import com.motiveschina.erp.domain.sys.user.context.CurrentUser;
import com.motiveschina.erp.domain.sys.user.context.CurrentUserReader;
import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@TestConfiguration
public class TestCurrentUserReader {

    @Bean
    @Primary
    public CurrentUserReader currentUserReader() {
        return new CurrentUserReader() {
            @Override
            public CurrentUser getCurrentUser() {
                DingUser testUser = new DingUser();
                testUser.setId(1L);
                testUser.setUserId("test-user-id");
                testUser.setName("测试用户");
                testUser.setDeptId(1L);
                testUser.setActive(true);
                return new DefaultCurrentUser(testUser, false, false);
            }
        };
    }
}