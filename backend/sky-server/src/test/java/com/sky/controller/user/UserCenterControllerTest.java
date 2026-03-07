package com.sky.controller.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sky.context.BaseContext;
import com.sky.dto.PasswordChangeDTO;
import com.sky.dto.UserUpdateDTO;
import com.sky.exception.BaseException;
import com.sky.handler.GlobalExceptionHandler;
import com.sky.result.Result;
import com.sky.service.UserService;
import com.sky.vo.UserVO;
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
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserCenterControllerTest {

    private final UserService userService = Mockito.mock(UserService.class);

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        UserCenterController controller = new UserCenterController();
        ReflectionTestUtils.setField(controller, "userService", userService);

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
    void getCurrentUserShouldReturnProfile() throws Exception {
        BaseContext.setCurrentId(601L);
        when(userService.getUserInfo(601L)).thenReturn(Result.success(user(601L, "user601")));

        mockMvc.perform(get("/user/center/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(601))
                .andExpect(jsonPath("$.data.username").value("user601"));
    }

    @Test
    void updateUserInfoShouldDelegateWithCurrentUserId() throws Exception {
        BaseContext.setCurrentId(602L);
        when(userService.updateUserInfo(eq(602L), any(UserUpdateDTO.class))).thenReturn(Result.success());

        mockMvc.perform(put("/user/center/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userUpdateDto("Tester", "13800000008", 1))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(userService).updateUserInfo(eq(602L), any(UserUpdateDTO.class));
    }

    @Test
    void updateUserInfoShouldReturnBadRequestForInvalidPayload() throws Exception {
        BaseContext.setCurrentId(603L);

        mockMvc.perform(put("/user/center/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userUpdateDto("Tester", "bad-phone", 9))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void changePasswordShouldDelegateWithCurrentUserId() throws Exception {
        BaseContext.setCurrentId(604L);
        when(userService.changePassword(eq(604L), any(PasswordChangeDTO.class))).thenReturn(Result.success());

        mockMvc.perform(put("/user/center/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(passwordDto("old123", "new123456", "new123456"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(userService).changePassword(eq(604L), any(PasswordChangeDTO.class));
    }

    @Test
    void changePasswordShouldReturnBadRequestForInvalidPayload() throws Exception {
        BaseContext.setCurrentId(605L);

        mockMvc.perform(put("/user/center/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(passwordDto("", "123", ""))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void uploadAvatarShouldDelegateWithCurrentUserId() throws Exception {
        BaseContext.setCurrentId(606L);
        when(userService.updateAvatar(606L, "base64-image")).thenReturn(Result.success("https://cdn/avatar.png"));

        mockMvc.perform(post("/user/center/avatar").param("file", "base64-image"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value("https://cdn/avatar.png"));

        verify(userService).updateAvatar(606L, "base64-image");
    }

    @Test
    void uploadAvatarShouldMapBusinessExceptionThroughAdvice() throws Exception {
        BaseContext.setCurrentId(607L);
        when(userService.updateAvatar(607L, "bad-image")).thenThrow(new BaseException("avatar too large"));

        mockMvc.perform(post("/user/center/avatar").param("file", "bad-image"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("avatar too large"));
    }

    private UserUpdateDTO userUpdateDto(String nickname, String phone, Integer gender) {
        UserUpdateDTO dto = new UserUpdateDTO();
        dto.setNickname(nickname);
        dto.setPhone(phone);
        dto.setGender(gender);
        return dto;
    }

    private PasswordChangeDTO passwordDto(String oldPassword, String newPassword, String confirmPassword) {
        PasswordChangeDTO dto = new PasswordChangeDTO();
        dto.setOldPassword(oldPassword);
        dto.setNewPassword(newPassword);
        dto.setConfirmPassword(confirmPassword);
        return dto;
    }

    private UserVO user(Long id, String username) {
        UserVO vo = new UserVO();
        vo.setId(id);
        vo.setUsername(username);
        vo.setPhone("13800000009");
        vo.setNickname("Profile");
        vo.setGender(1);
        vo.setBirthday(LocalDate.of(1998, 1, 1));
        vo.setLevel(2);
        vo.setPoints(88);
        vo.setTotalAmount(new BigDecimal("199.00"));
        return vo;
    }
}
