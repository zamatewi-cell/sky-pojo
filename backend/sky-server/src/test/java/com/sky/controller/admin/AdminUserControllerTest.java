package com.sky.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sky.constant.MessageConstant;
import com.sky.entity.User;
import com.sky.handler.GlobalExceptionHandler;
import com.sky.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminUserControllerTest {

    private final UserMapper userMapper = Mockito.mock(UserMapper.class);

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        AdminUserController controller = new AdminUserController();
        ReflectionTestUtils.setField(controller, "userMapper", userMapper);

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void listShouldReturnPagedUsers() throws Exception {
        Page<User> pageData = new Page<>(2, 1);
        pageData.setRecords(List.of(user(5101L, "demo_user", null, 1, 0)));
        pageData.setTotal(3L);
        when(userMapper.selectPage(any(Page.class), any())).thenReturn(pageData);

        mockMvc.perform(get("/admin/user/list")
                        .param("keyword", "demo")
                        .param("page", "2")
                        .param("pageSize", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(3))
                .andExpect(jsonPath("$.data.page").value(2))
                .andExpect(jsonPath("$.data.pageSize").value(1))
                .andExpect(jsonPath("$.data.list[0].id").value(5101))
                .andExpect(jsonPath("$.data.list[0].username").value("demo_user"))
                .andExpect(jsonPath("$.data.list[0].totalAmount").value(88.5))
                .andExpect(jsonPath("$.data.list[0].status").value(1));

        ArgumentCaptor<Page<User>> pageCaptor = ArgumentCaptor.forClass(Page.class);
        verify(userMapper).selectPage(pageCaptor.capture(), any());
        assertThat(pageCaptor.getValue().getCurrent()).isEqualTo(2L);
        assertThat(pageCaptor.getValue().getSize()).isEqualTo(1L);
    }

    @Test
    void listShouldUseDefaultPagingWhenInputsMissing() {
        Page<User> pageData = new Page<>(1, 10);
        pageData.setRecords(List.of(user(5102L, "null-page-user", null, 1, 0)));
        pageData.setTotal(1L);
        when(userMapper.selectPage(any(Page.class), any())).thenReturn(pageData);

        AdminUserController controller = new AdminUserController();
        ReflectionTestUtils.setField(controller, "userMapper", userMapper);

        var result = controller.list("  ", null, null);

        assertThat(result.getData().getPage()).isEqualTo(1L);
        assertThat(result.getData().getPageSize()).isEqualTo(10L);
        assertThat(result.getData().getList()).hasSize(1);
        assertThat(result.getData().getList().get(0).getUsername()).isEqualTo("null-page-user");
    }

    @Test
    void getByIdShouldReturnUserDetail() throws Exception {
        when(userMapper.selectById(5201L)).thenReturn(user(5201L, "detail_user", 0, 1, 12));

        mockMvc.perform(get("/admin/user/5201"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(5201))
                .andExpect(jsonPath("$.data.username").value("detail_user"))
                .andExpect(jsonPath("$.data.points").value(12));
    }

    @Test
    void getByIdShouldReturnBusinessErrorWhenUserMissing() throws Exception {
        when(userMapper.selectById(5202L)).thenReturn(null);

        mockMvc.perform(get("/admin/user/5202"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value(MessageConstant.USER_NOT_FOUND));
    }

    @Test
    void updateStatusShouldPersistStatusChange() throws Exception {
        when(userMapper.selectById(5301L)).thenReturn(user(5301L, "status_user", 0, 1, 0));

        mockMvc.perform(put("/admin/user/status/5301").param("status", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(userCaptor.capture());
        assertThat(userCaptor.getValue().getStatus()).isEqualTo(0);
        assertThat(userCaptor.getValue().getUpdateTime()).isNotNull();
    }

    @Test
    void deleteShouldSoftDeleteAndDisableUser() throws Exception {
        when(userMapper.selectById(5401L)).thenReturn(user(5401L, "delete_user", 0, 1, 0));

        mockMvc.perform(delete("/admin/user/5401"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(userCaptor.capture());
        assertThat(userCaptor.getValue().getIsDeleted()).isEqualTo(1);
        assertThat(userCaptor.getValue().getStatus()).isEqualTo(0);
        assertThat(userCaptor.getValue().getUpdateTime()).isNotNull();
    }

    private User user(Long id, String username, Integer isDeleted, Integer status, Integer points) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setNickname(username + "-nick");
        user.setPhone("13800000000");
        user.setAvatar("https://example.test/avatar.png");
        user.setLevel(2);
        user.setPoints(points);
        user.setTotalAmount(new BigDecimal("88.50"));
        user.setStatus(status);
        user.setIsDeleted(isDeleted);
        user.setLastLoginTime(LocalDateTime.now());
        return user;
    }
}
