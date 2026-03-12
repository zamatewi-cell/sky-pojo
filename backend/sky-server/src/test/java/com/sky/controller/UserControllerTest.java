package com.sky.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sky.constant.MessageConstant;
import com.sky.dto.UserLoginDTO;
import com.sky.dto.UserRegisterDTO;
import com.sky.exception.BaseException;
import com.sky.exception.RateLimitException;
import com.sky.handler.GlobalExceptionHandler;
import com.sky.service.UserService;
import com.sky.vo.UserLoginVO;
import com.sky.vo.UserVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerTest {

    private final UserService userService = Mockito.mock(UserService.class);

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        UserController controller = new UserController();
        ReflectionTestUtils.setField(controller, "userService", userService);

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void registerShouldReturnWrappedLoginPayload() throws Exception {
        when(userService.register(any(UserRegisterDTO.class))).thenReturn(UserLoginVO.builder()
                .id(1201L)
                .username("user1201")
                .token("token-1201")
                .build());

        mockMvc.perform(post("/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerDto())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1201))
                .andExpect(jsonPath("$.data.username").value("user1201"));
    }

    @Test
    void registerShouldMaskBusinessFailureReason() throws Exception {
        when(userService.register(any(UserRegisterDTO.class))).thenThrow(new BaseException("用户名已存在"));

        mockMvc.perform(post("/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerDto())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value(MessageConstant.REGISTER_FAILED));
    }

    @Test
    void registerShouldMaskDuplicateKeyFailureReason() throws Exception {
        when(userService.register(any(UserRegisterDTO.class)))
                .thenThrow(new DuplicateKeyException("Duplicate entry 'user1201' for key 'uk_username'"));

        mockMvc.perform(post("/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerDto())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value(MessageConstant.REGISTER_FAILED));
    }

    @Test
    void registerShouldPreserveRateLimitResponse() throws Exception {
        when(userService.register(any(UserRegisterDTO.class))).thenThrow(new RateLimitException("请求过于频繁，请稍后再试"));

        mockMvc.perform(post("/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerDto())))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value(429));
    }

    @Test
    void loginShouldReturnWrappedLoginPayload() throws Exception {
        when(userService.login(any(UserLoginDTO.class))).thenReturn(UserLoginVO.builder()
                .id(1202L)
                .username("user1202")
                .token("token-1202")
                .build());

        mockMvc.perform(post("/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDto())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1202))
                .andExpect(jsonPath("$.data.token").value("token-1202"));
    }

    @Test
    void loginShouldMaskAuthenticationFailureReason() throws Exception {
        when(userService.login(any(UserLoginDTO.class))).thenThrow(new BaseException("账号不存在"));

        mockMvc.perform(post("/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDto())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value(MessageConstant.LOGIN_FAILED));
    }

    @Test
    void loginShouldPreserveRateLimitResponse() throws Exception {
        when(userService.login(any(UserLoginDTO.class))).thenThrow(new RateLimitException("请求过于频繁，请稍后再试"));

        mockMvc.perform(post("/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDto())))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value(429));
    }

    @Test
    void getUserInfoShouldReturnCurrentProfile() throws Exception {
        when(userService.getUserInfo()).thenReturn(userVo());

        mockMvc.perform(get("/user/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("user-info"))
                .andExpect(jsonPath("$.data.points").value(12));
    }

    @Test
    void updateUserInfoShouldMapBusinessExceptionThroughAdvice() throws Exception {
        doThrow(new BaseException("legacy update blocked")).when(userService).updateUserInfo(any(UserVO.class));

        mockMvc.perform(put("/user/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userVo())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("legacy update blocked"));
    }

    @Test
    void updateUserInfoShouldDelegateOnSuccess() throws Exception {
        mockMvc.perform(put("/user/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userVo())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(userService).updateUserInfo(any(UserVO.class));
    }

    private UserRegisterDTO registerDto() {
        UserRegisterDTO dto = new UserRegisterDTO();
        dto.setUsername("user1201");
        dto.setPassword("123456");
        dto.setPhone("13800000011");
        dto.setNickname("tester");
        return dto;
    }

    private UserLoginDTO loginDto() {
        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("user1202");
        dto.setPassword("123456");
        return dto;
    }

    private UserVO userVo() {
        UserVO vo = new UserVO();
        vo.setId(1203L);
        vo.setUsername("user-info");
        vo.setNickname("info");
        vo.setPoints(12);
        vo.setTotalAmount(new BigDecimal("66.00"));
        return vo;
    }
}
