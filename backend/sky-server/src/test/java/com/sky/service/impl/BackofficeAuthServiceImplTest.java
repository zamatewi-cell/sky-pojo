package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.dto.MerchantUpdateDTO;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.Merchant;
import com.sky.exception.BaseException;
import com.sky.mapper.MerchantMapper;
import com.sky.security.AuthFailureTracker;
import com.sky.utils.JwtUtil;
import com.sky.utils.PasswordUtil;
import com.sky.vo.UserLoginVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BackofficeAuthServiceImplTest {

    @Mock
    private MerchantMapper merchantMapper;

    @Mock
    private AuthFailureTracker authFailureTracker;

    private BackofficeAuthServiceImpl backofficeAuthService;

    @BeforeEach
    void setUp() {
        JwtUtil.configure("backoffice-auth-service-test-secret", 86400000L);
        backofficeAuthService = new BackofficeAuthServiceImpl();
        ReflectionTestUtils.setField(backofficeAuthService, "merchantMapper", merchantMapper);
        ReflectionTestUtils.setField(backofficeAuthService, "authFailureTracker", authFailureTracker);
        ReflectionTestUtils.setField(backofficeAuthService, "adminUsername", "admin");
        ReflectionTestUtils.setField(backofficeAuthService, "adminPassword", PasswordUtil.hashPassword("admin123456"));
        ReflectionTestUtils.setField(backofficeAuthService, "merchantPassword", PasswordUtil.hashPassword("merchant123456"));
    }

    @Test
    void adminLoginShouldReturnAdminRoleTokenWhenCredentialMatched() {
        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("admin");
        dto.setPassword("admin123456");

        UserLoginVO loginVO = backofficeAuthService.adminLogin(dto);

        Assertions.assertNotNull(loginVO);
        Assertions.assertEquals("admin", loginVO.getUsername());
        Assertions.assertEquals("admin", JwtUtil.getRole(loginVO.getToken()));
        Assertions.assertEquals(0L, JwtUtil.getUserId(loginVO.getToken()));
        verify(authFailureTracker).assertNotLocked("admin", "admin");
        verify(authFailureTracker).recordSuccess("admin", "admin");
    }

    @Test
    void adminLoginShouldThrowWhenCredentialNotMatched() {
        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("admin");
        dto.setPassword("wrong-password");

        BaseException exception = Assertions.assertThrows(BaseException.class, () -> backofficeAuthService.adminLogin(dto));

        Assertions.assertEquals(MessageConstant.LOGIN_FAILED, exception.getMessage());
        verify(authFailureTracker).assertNotLocked("admin", "admin");
        verify(authFailureTracker).recordFailure("admin", "admin");
    }

    @Test
    void adminLoginShouldThrowWhenUsernameWrongEvenIfPasswordMatched() {
        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("other-admin");
        dto.setPassword("admin123456");

        BaseException exception = Assertions.assertThrows(BaseException.class, () -> backofficeAuthService.adminLogin(dto));

        Assertions.assertEquals(MessageConstant.LOGIN_FAILED, exception.getMessage());
        verify(authFailureTracker).assertNotLocked("admin", "other-admin");
        verify(authFailureTracker).recordFailure("admin", "other-admin");
    }

    @Test
    void adminLoginShouldSupportPlainConfiguredPassword() {
        ReflectionTestUtils.setField(backofficeAuthService, "adminPassword", "admin123456");

        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("admin");
        dto.setPassword("admin123456");

        UserLoginVO loginVO = backofficeAuthService.adminLogin(dto);

        Assertions.assertEquals("admin", JwtUtil.getRole(loginVO.getToken()));
        Assertions.assertEquals(0L, JwtUtil.getUserId(loginVO.getToken()));
    }

    @Test
    void getAdminInfoShouldExposeConfiguredAdminIdentity() {
        Map<String, Object> info = backofficeAuthService.getAdminInfo();

        Assertions.assertEquals(0L, info.get("id"));
        Assertions.assertEquals("admin", info.get("username"));
        Assertions.assertEquals("admin", info.get("role"));
        Assertions.assertNotNull(info.get("nickname"));
    }

    @Test
    void merchantLoginShouldReturnMerchantRoleTokenWhenCredentialMatched() {
        Merchant merchant = buildMerchant();
        when(merchantMapper.selectOne(any())).thenReturn(merchant);

        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("merchant-a");
        dto.setPassword("merchant123456");

        UserLoginVO loginVO = backofficeAuthService.merchantLogin(dto);

        Assertions.assertEquals(1001L, loginVO.getId());
        Assertions.assertEquals("merchant", JwtUtil.getRole(loginVO.getToken()));
        Assertions.assertEquals(1001L, JwtUtil.getUserId(loginVO.getToken()));
        verify(authFailureTracker).assertNotLocked("merchant", "merchant-a");
        verify(authFailureTracker).recordSuccess("merchant", "merchant-a");
    }

    @Test
    void merchantLoginShouldSupportLookupByNumericId() {
        Merchant merchant = buildMerchant();
        when(merchantMapper.selectOne(any())).thenReturn(merchant);

        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("1001");
        dto.setPassword("merchant123456");

        UserLoginVO loginVO = backofficeAuthService.merchantLogin(dto);

        Assertions.assertEquals(1001L, loginVO.getId());
        Assertions.assertEquals("merchant", JwtUtil.getRole(loginVO.getToken()));
    }

    @Test
    void merchantLoginShouldThrowWhenAccountBlank() {
        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername(" ");
        dto.setPassword("merchant123456");

        BaseException exception = Assertions.assertThrows(BaseException.class, () -> backofficeAuthService.merchantLogin(dto));

        Assertions.assertEquals(MessageConstant.ACCOUNT_NOT_FOUND, exception.getMessage());
        verify(authFailureTracker).assertNotLocked("merchant", "");
        verifyNoInteractions(merchantMapper);
    }

    @Test
    void merchantLoginShouldThrowWhenMerchantLocked() {
        Merchant merchant = buildMerchant();
        merchant.setStatus(0);
        when(merchantMapper.selectOne(any())).thenReturn(merchant);

        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("merchant-a");
        dto.setPassword("merchant123456");

        BaseException exception = Assertions.assertThrows(BaseException.class, () -> backofficeAuthService.merchantLogin(dto));

        Assertions.assertEquals(MessageConstant.ACCOUNT_LOCKED, exception.getMessage());
    }

    @Test
    void merchantLoginShouldAllowMerchantWithNullStatus() {
        Merchant merchant = buildMerchant();
        merchant.setStatus(null);
        when(merchantMapper.selectOne(any())).thenReturn(merchant);

        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("merchant-a");
        dto.setPassword("merchant123456");

        UserLoginVO loginVO = backofficeAuthService.merchantLogin(dto);

        Assertions.assertEquals(1001L, loginVO.getId());
        Assertions.assertEquals("merchant", JwtUtil.getRole(loginVO.getToken()));
    }

    @Test
    void merchantLoginShouldThrowWhenPasswordWrong() {
        Merchant merchant = buildMerchant();
        when(merchantMapper.selectOne(any())).thenReturn(merchant);

        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("1001");
        dto.setPassword("wrong-password");

        BaseException exception = Assertions.assertThrows(BaseException.class, () -> backofficeAuthService.merchantLogin(dto));

        Assertions.assertEquals(MessageConstant.PASSWORD_ERROR, exception.getMessage());
        verify(authFailureTracker).assertNotLocked("merchant", "1001");
        verify(authFailureTracker).recordFailure("merchant", "1001");
    }

    @Test
    void merchantLoginShouldThrowWhenConfiguredPasswordBlank() {
        Merchant merchant = buildMerchant();
        when(merchantMapper.selectOne(any())).thenReturn(merchant);
        ReflectionTestUtils.setField(backofficeAuthService, "merchantPassword", " ");

        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("merchant-a");
        dto.setPassword("merchant123456");

        BaseException exception = Assertions.assertThrows(BaseException.class, () -> backofficeAuthService.merchantLogin(dto));

        Assertions.assertEquals(MessageConstant.PASSWORD_ERROR, exception.getMessage());
        verify(authFailureTracker).assertNotLocked("merchant", "merchant-a");
        verify(authFailureTracker).recordFailure("merchant", "merchant-a");
    }

    @Test
    void getMerchantInfoShouldReturnMappedMerchantProfile() {
        Merchant merchant = buildMerchant();
        when(merchantMapper.selectById(1001L)).thenReturn(merchant);

        Map<String, Object> info = backofficeAuthService.getMerchantInfo(1001L);

        Assertions.assertEquals(1001L, info.get("id"));
        Assertions.assertEquals("merchant-a", info.get("name"));
        Assertions.assertEquals("13800000000", info.get("phone"));
        Assertions.assertEquals("shop street", info.get("address"));
        Assertions.assertEquals("https://cdn/logo.png", info.get("logo"));
        Assertions.assertEquals("08:00-21:00", info.get("businessHours"));
        Assertions.assertEquals(new BigDecimal("3.50"), info.get("deliveryFee"));
        Assertions.assertEquals(new BigDecimal("20.00"), info.get("minDeliveryAmount"));
        Assertions.assertEquals(1, info.get("status"));
        Assertions.assertEquals("merchant", info.get("role"));
    }

    @Test
    void getMerchantInfoShouldThrowWhenMerchantMissing() {
        when(merchantMapper.selectById(1001L)).thenReturn(null);

        BaseException exception = Assertions.assertThrows(BaseException.class, () -> backofficeAuthService.getMerchantInfo(1001L));

        Assertions.assertEquals(MessageConstant.ACCOUNT_NOT_FOUND, exception.getMessage());
    }

    @Test
    void getMerchantInfoShouldReturnWhenDeleteFlagNull() {
        Merchant merchant = buildMerchant();
        merchant.setIsDeleted(null);
        when(merchantMapper.selectById(1001L)).thenReturn(merchant);

        Map<String, Object> info = backofficeAuthService.getMerchantInfo(1001L);

        Assertions.assertEquals(1001L, info.get("id"));
        Assertions.assertEquals("merchant", info.get("role"));
    }

    @Test
    void getMerchantInfoShouldThrowWhenMerchantDeleted() {
        Merchant merchant = buildMerchant();
        merchant.setIsDeleted(1);
        when(merchantMapper.selectById(1001L)).thenReturn(merchant);

        BaseException exception = Assertions.assertThrows(BaseException.class, () -> backofficeAuthService.getMerchantInfo(1001L));

        Assertions.assertEquals(MessageConstant.ACCOUNT_NOT_FOUND, exception.getMessage());
    }

    @Test
    void updateMerchantInfoShouldThrowWhenMerchantMissing() {
        when(merchantMapper.selectById(1001L)).thenReturn(null);

        MerchantUpdateDTO dto = new MerchantUpdateDTO();

        BaseException exception = Assertions.assertThrows(
                BaseException.class,
                () -> backofficeAuthService.updateMerchantInfo(1001L, dto)
        );

        Assertions.assertEquals(MessageConstant.ACCOUNT_NOT_FOUND, exception.getMessage());
    }

    @Test
    void updateMerchantInfoShouldThrowWhenMerchantDeleted() {
        Merchant merchant = buildMerchant();
        merchant.setIsDeleted(1);
        when(merchantMapper.selectById(1001L)).thenReturn(merchant);

        MerchantUpdateDTO dto = new MerchantUpdateDTO();

        BaseException exception = Assertions.assertThrows(
                BaseException.class,
                () -> backofficeAuthService.updateMerchantInfo(1001L, dto)
        );

        Assertions.assertEquals(MessageConstant.ACCOUNT_NOT_FOUND, exception.getMessage());
    }

    @Test
    void updateMerchantInfoShouldTrimProvidedFieldsAndPersistBusinessHours() {
        Merchant merchant = buildMerchant();
        when(merchantMapper.selectById(1001L)).thenReturn(merchant);

        MerchantUpdateDTO dto = new MerchantUpdateDTO();
        dto.setName("  updated-shop  ");
        dto.setPhone(" 13900000000 ");
        dto.setAddress("  updated-street ");
        dto.setDescription("  new-description ");
        dto.setLogo("  https://cdn/new-logo.png ");
        dto.setOpenTime(" 09:00 ");
        dto.setCloseTime(" 22:00 ");
        dto.setDeliveryFee(new BigDecimal("4.20"));
        dto.setMinDeliveryAmount(new BigDecimal("25.00"));

        backofficeAuthService.updateMerchantInfo(1001L, dto);

        ArgumentCaptor<Merchant> captor = ArgumentCaptor.forClass(Merchant.class);
        verify(merchantMapper).updateById(captor.capture());
        Merchant updated = captor.getValue();
        Assertions.assertEquals("updated-shop", updated.getName());
        Assertions.assertEquals("13900000000", updated.getPhone());
        Assertions.assertEquals("updated-street", updated.getAddress());
        Assertions.assertEquals("new-description", updated.getDescription());
        Assertions.assertEquals("https://cdn/new-logo.png", updated.getLogo());
        Assertions.assertEquals("09:00-22:00", updated.getBusinessHours());
        Assertions.assertEquals(new BigDecimal("4.20"), updated.getDeliveryFee());
        Assertions.assertEquals(new BigDecimal("25.00"), updated.getMinDeliveryPrice());
    }

    @Test
    void updateMerchantInfoShouldPersistCloseTimeWhenOpenTimeMissingAndDeleteFlagNull() {
        Merchant merchant = buildMerchant();
        merchant.setIsDeleted(null);
        when(merchantMapper.selectById(1001L)).thenReturn(merchant);

        MerchantUpdateDTO dto = new MerchantUpdateDTO();
        dto.setOpenTime(null);
        dto.setCloseTime(" 22:00 ");

        backofficeAuthService.updateMerchantInfo(1001L, dto);

        ArgumentCaptor<Merchant> captor = ArgumentCaptor.forClass(Merchant.class);
        verify(merchantMapper).updateById(captor.capture());
        Merchant updated = captor.getValue();
        Assertions.assertEquals("-22:00", updated.getBusinessHours());
    }

    @Test
    void updateMerchantInfoShouldPersistOpenTimeWhenCloseTimeMissing() {
        Merchant merchant = buildMerchant();
        when(merchantMapper.selectById(1001L)).thenReturn(merchant);

        MerchantUpdateDTO dto = new MerchantUpdateDTO();
        dto.setOpenTime(" 09:30 ");
        dto.setCloseTime(null);

        backofficeAuthService.updateMerchantInfo(1001L, dto);

        ArgumentCaptor<Merchant> captor = ArgumentCaptor.forClass(Merchant.class);
        verify(merchantMapper).updateById(captor.capture());
        Merchant updated = captor.getValue();
        Assertions.assertEquals("09:30-", updated.getBusinessHours());
    }

    @Test
    void updateMerchantInfoShouldIgnoreBlankTextAndNullNumbers() {
        Merchant merchant = buildMerchant();
        when(merchantMapper.selectById(1001L)).thenReturn(merchant);

        MerchantUpdateDTO dto = new MerchantUpdateDTO();
        dto.setName(" ");
        dto.setPhone(" ");
        dto.setAddress(" ");
        dto.setDescription(" ");
        dto.setLogo(" ");
        dto.setOpenTime(" ");
        dto.setCloseTime(null);

        backofficeAuthService.updateMerchantInfo(1001L, dto);

        ArgumentCaptor<Merchant> captor = ArgumentCaptor.forClass(Merchant.class);
        verify(merchantMapper).updateById(captor.capture());
        Merchant updated = captor.getValue();
        Assertions.assertEquals("merchant-a", updated.getName());
        Assertions.assertEquals("13800000000", updated.getPhone());
        Assertions.assertEquals("shop street", updated.getAddress());
        Assertions.assertEquals("default-description", updated.getDescription());
        Assertions.assertEquals("https://cdn/logo.png", updated.getLogo());
        Assertions.assertEquals("08:00-21:00", updated.getBusinessHours());
        Assertions.assertEquals(new BigDecimal("3.50"), updated.getDeliveryFee());
        Assertions.assertEquals(new BigDecimal("20.00"), updated.getMinDeliveryPrice());
    }

    private Merchant buildMerchant() {
        Merchant merchant = new Merchant();
        merchant.setId(1001L);
        merchant.setName("merchant-a");
        merchant.setPhone("13800000000");
        merchant.setAddress("shop street");
        merchant.setLogo("https://cdn/logo.png");
        merchant.setDescription("default-description");
        merchant.setBusinessHours("08:00-21:00");
        merchant.setDeliveryFee(new BigDecimal("3.50"));
        merchant.setMinDeliveryPrice(new BigDecimal("20.00"));
        merchant.setStatus(1);
        merchant.setIsDeleted(0);
        return merchant;
    }
}
