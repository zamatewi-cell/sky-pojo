package com.sky.service.impl;

import com.sky.dto.UserLoginDTO;
import com.sky.entity.Merchant;
import com.sky.exception.BaseException;
import com.sky.mapper.MerchantMapper;
import com.sky.vo.UserLoginVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BackofficeAuthServiceImplTest {

    @Mock
    private MerchantMapper merchantMapper;

    private BackofficeAuthServiceImpl backofficeAuthService;

    @BeforeEach
    void setUp() {
        backofficeAuthService = new BackofficeAuthServiceImpl();
        ReflectionTestUtils.setField(backofficeAuthService, "merchantMapper", merchantMapper);
        ReflectionTestUtils.setField(backofficeAuthService, "adminUsername", "admin");
        ReflectionTestUtils.setField(backofficeAuthService, "adminPassword", "admin123456");
        ReflectionTestUtils.setField(backofficeAuthService, "merchantPassword", "merchant123456");
    }

    @Test
    void adminLoginShouldReturnTokenWhenCredentialMatched() {
        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("admin");
        dto.setPassword("admin123456");

        UserLoginVO loginVO = backofficeAuthService.adminLogin(dto);

        Assertions.assertNotNull(loginVO);
        Assertions.assertNotNull(loginVO.getToken());
        Assertions.assertEquals("admin", loginVO.getUsername());
    }

    @Test
    void adminLoginShouldThrowWhenCredentialNotMatched() {
        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("admin");
        dto.setPassword("wrong-password");

        Assertions.assertThrows(BaseException.class, () -> backofficeAuthService.adminLogin(dto));
    }

    @Test
    void merchantLoginShouldReturnTokenWhenCredentialMatched() {
        Merchant merchant = new Merchant();
        merchant.setId(1001L);
        merchant.setName("测试商家");
        merchant.setStatus(1);

        when(merchantMapper.selectOne(any())).thenReturn(merchant);

        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("测试商家");
        dto.setPassword("merchant123456");

        UserLoginVO loginVO = backofficeAuthService.merchantLogin(dto);

        Assertions.assertEquals(1001L, loginVO.getId());
        Assertions.assertNotNull(loginVO.getToken());
    }

    @Test
    void merchantLoginShouldThrowWhenMerchantLocked() {
        Merchant merchant = new Merchant();
        merchant.setId(1001L);
        merchant.setName("测试商家");
        merchant.setStatus(0);

        when(merchantMapper.selectOne(any())).thenReturn(merchant);

        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("测试商家");
        dto.setPassword("merchant123456");

        Assertions.assertThrows(BaseException.class, () -> backofficeAuthService.merchantLogin(dto));
    }
}
