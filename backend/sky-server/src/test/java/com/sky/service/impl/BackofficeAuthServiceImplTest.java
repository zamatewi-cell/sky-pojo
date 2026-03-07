package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.dto.MerchantUpdateDTO;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.Merchant;
import com.sky.exception.BaseException;
import com.sky.mapper.MerchantMapper;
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
    void getAdminInfoShouldExposeConfiguredAdminIdentity() {
        Map<String, Object> info = backofficeAuthService.getAdminInfo();

        Assertions.assertEquals(0L, info.get("id"));
        Assertions.assertEquals("admin", info.get("username"));
        Assertions.assertEquals("admin", info.get("role"));
        Assertions.assertNotNull(info.get("nickname"));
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
    void merchantLoginShouldThrowWhenAccountBlank() {
        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername(" ");
        dto.setPassword("merchant123456");

        BaseException exception = Assertions.assertThrows(BaseException.class, () -> backofficeAuthService.merchantLogin(dto));

        Assertions.assertEquals(MessageConstant.ACCOUNT_NOT_FOUND, exception.getMessage());
        verifyNoInteractions(merchantMapper);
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

    @Test
    void merchantLoginShouldThrowWhenPasswordWrong() {
        Merchant merchant = new Merchant();
        merchant.setId(1001L);
        merchant.setName("测试商家");
        merchant.setStatus(1);

        when(merchantMapper.selectOne(any())).thenReturn(merchant);

        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("1001");
        dto.setPassword("wrong-password");

        BaseException exception = Assertions.assertThrows(BaseException.class, () -> backofficeAuthService.merchantLogin(dto));

        Assertions.assertEquals(MessageConstant.PASSWORD_ERROR, exception.getMessage());
    }

    @Test
    void getMerchantInfoShouldReturnMappedMerchantProfile() {
        Merchant merchant = buildMerchant();
        when(merchantMapper.selectById(1001L)).thenReturn(merchant);

        Map<String, Object> info = backofficeAuthService.getMerchantInfo(1001L);

        Assertions.assertEquals(1001L, info.get("id"));
        Assertions.assertEquals("测试商家", info.get("name"));
        Assertions.assertEquals("13800000000", info.get("phone"));
        Assertions.assertEquals("测试地址", info.get("address"));
        Assertions.assertEquals("https://cdn/logo.png", info.get("logo"));
        Assertions.assertEquals("08:00-21:00", info.get("businessHours"));
        Assertions.assertEquals(new BigDecimal("3.50"), info.get("deliveryFee"));
        Assertions.assertEquals(new BigDecimal("20.00"), info.get("minDeliveryAmount"));
        Assertions.assertEquals(1, info.get("status"));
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
    void updateMerchantInfoShouldTrimProvidedFieldsAndPersistBusinessHours() {
        Merchant merchant = buildMerchant();
        when(merchantMapper.selectById(1001L)).thenReturn(merchant);

        MerchantUpdateDTO dto = new MerchantUpdateDTO();
        dto.setName("  新商家  ");
        dto.setPhone(" 13900000000 ");
        dto.setAddress("  新地址 ");
        dto.setDescription("  新描述 ");
        dto.setLogo("  https://cdn/new-logo.png ");
        dto.setOpenTime(" 09:00 ");
        dto.setCloseTime(" 22:00 ");
        dto.setDeliveryFee(new BigDecimal("4.20"));
        dto.setMinDeliveryAmount(new BigDecimal("25.00"));

        backofficeAuthService.updateMerchantInfo(1001L, dto);

        ArgumentCaptor<Merchant> captor = ArgumentCaptor.forClass(Merchant.class);
        verify(merchantMapper).updateById(captor.capture());
        Merchant updated = captor.getValue();
        Assertions.assertEquals("新商家", updated.getName());
        Assertions.assertEquals("13900000000", updated.getPhone());
        Assertions.assertEquals("新地址", updated.getAddress());
        Assertions.assertEquals("新描述", updated.getDescription());
        Assertions.assertEquals("https://cdn/new-logo.png", updated.getLogo());
        Assertions.assertEquals("09:00-22:00", updated.getBusinessHours());
        Assertions.assertEquals(new BigDecimal("4.20"), updated.getDeliveryFee());
        Assertions.assertEquals(new BigDecimal("25.00"), updated.getMinDeliveryPrice());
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
        Assertions.assertEquals("测试商家", updated.getName());
        Assertions.assertEquals("13800000000", updated.getPhone());
        Assertions.assertEquals("测试地址", updated.getAddress());
        Assertions.assertEquals("测试描述", updated.getDescription());
        Assertions.assertEquals("https://cdn/logo.png", updated.getLogo());
        Assertions.assertEquals("08:00-21:00", updated.getBusinessHours());
        Assertions.assertEquals(new BigDecimal("3.50"), updated.getDeliveryFee());
        Assertions.assertEquals(new BigDecimal("20.00"), updated.getMinDeliveryPrice());
    }

    private Merchant buildMerchant() {
        Merchant merchant = new Merchant();
        merchant.setId(1001L);
        merchant.setName("测试商家");
        merchant.setPhone("13800000000");
        merchant.setAddress("测试地址");
        merchant.setLogo("https://cdn/logo.png");
        merchant.setDescription("测试描述");
        merchant.setBusinessHours("08:00-21:00");
        merchant.setDeliveryFee(new BigDecimal("3.50"));
        merchant.setMinDeliveryPrice(new BigDecimal("20.00"));
        merchant.setStatus(1);
        merchant.setIsDeleted(0);
        return merchant;
    }
}
