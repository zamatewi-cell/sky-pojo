package com.sky.controller.merchant;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sky.context.BaseContext;
import com.sky.dto.MerchantUpdateDTO;
import com.sky.dto.UserLoginDTO;
import com.sky.exception.BaseException;
import com.sky.exception.RateLimitException;
import com.sky.handler.GlobalExceptionHandler;
import com.sky.service.BackofficeAuthService;
import com.sky.vo.UserLoginVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.math.BigDecimal;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MerchantAuthControllerTest {

    private final BackofficeAuthService backofficeAuthService = Mockito.mock(BackofficeAuthService.class);

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        MerchantAuthController controller = new MerchantAuthController();
        ReflectionTestUtils.setField(controller, "backofficeAuthService", backofficeAuthService);

        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @AfterEach
    void tearDown() {
        BaseContext.removeCurrentId();
        validator.close();
    }

    @Test
    void loginShouldReturnWrappedMerchantInfo() throws Exception {
        when(backofficeAuthService.merchantLogin(any(UserLoginDTO.class))).thenReturn(UserLoginVO.builder()
                .id(11L)
                .username("merchant")
                .nickname("Merchant")
                .token("merchant-token")
                .build());

        mockMvc.perform(post("/merchant/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDto("merchant", "123456"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(11))
                .andExpect(jsonPath("$.data.username").value("merchant"))
                .andExpect(jsonPath("$.data.token").value("merchant-token"));

        verify(backofficeAuthService).merchantLogin(any(UserLoginDTO.class));
    }

    @Test
    void loginShouldReturnBadRequestForBlankPayload() throws Exception {
        mockMvc.perform(post("/merchant/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDto("", ""))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void loginShouldMaskAuthenticationFailureReason() throws Exception {
        when(backofficeAuthService.merchantLogin(any(UserLoginDTO.class))).thenThrow(new BaseException("密码错误"));

        mockMvc.perform(post("/merchant/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDto("merchant", "123456"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("登录失败"));
    }

    @Test
    void loginShouldPreserveRateLimitResponse() throws Exception {
        when(backofficeAuthService.merchantLogin(any(UserLoginDTO.class)))
                .thenThrow(new RateLimitException("请求过于频繁，请稍后再试"));

        mockMvc.perform(post("/merchant/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDto("merchant", "123456"))))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value(429));
    }

    @Test
    void getMerchantInfoShouldDelegateWithCurrentMerchantId() throws Exception {
        BaseContext.setCurrentId(901L);
        when(backofficeAuthService.getMerchantInfo(901L)).thenReturn(Map.of("merchantId", 901L, "name", "merchant-a"));

        mockMvc.perform(get("/merchant/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("merchant-a"))
                .andExpect(jsonPath("$.data.merchantId").value(901));

        verify(backofficeAuthService).getMerchantInfo(901L);
    }

    @Test
    void updateMerchantInfoShouldDelegateWithCurrentMerchantId() throws Exception {
        BaseContext.setCurrentId(902L);

        mockMvc.perform(put("/merchant/info")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(backofficeAuthService).updateMerchantInfo(eq(902L), any(MerchantUpdateDTO.class));
    }

    @Test
    void updateMerchantInfoShouldMapBusinessExceptionThroughAdvice() throws Exception {
        BaseContext.setCurrentId(903L);
        doThrow(new BaseException("merchant profile locked"))
                .when(backofficeAuthService)
                .updateMerchantInfo(eq(903L), any(MerchantUpdateDTO.class));

        mockMvc.perform(put("/merchant/info")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("merchant profile locked"));
    }

    private UserLoginDTO loginDto(String username, String password) {
        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername(username);
        dto.setPassword(password);
        return dto;
    }

    private MerchantUpdateDTO updateDto() {
        MerchantUpdateDTO dto = new MerchantUpdateDTO();
        dto.setName("Merchant Name");
        dto.setPhone("13800000010");
        dto.setAddress("road 1");
        dto.setDeliveryFee(new BigDecimal("3.00"));
        dto.setMinDeliveryAmount(new BigDecimal("20.00"));
        return dto;
    }
}
