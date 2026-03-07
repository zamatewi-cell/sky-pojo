package com.sky.controller.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sky.exception.BaseException;
import com.sky.handler.GlobalExceptionHandler;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import com.sky.vo.CategoryVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserCategoryControllerTest {

    private final CategoryService categoryService = Mockito.mock(CategoryService.class);

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        UserCategoryController controller = new UserCategoryController();
        ReflectionTestUtils.setField(controller, "categoryService", categoryService);

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void listByMerchantIdShouldReturnCategories() throws Exception {
        when(categoryService.listByMerchantId(9101L)).thenReturn(Result.success(List.of(categoryVo(1L, 9101L, "Main"))));

        mockMvc.perform(get("/user/category/list").param("merchantId", "9101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].name").value("Main"));

        verify(categoryService).listByMerchantId(9101L);
    }

    @Test
    void listByMerchantIdShouldReturnBadRequestWhenMerchantIdMissing() throws Exception {
        mockMvc.perform(get("/user/category/list"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("merchantId不能为空"));
    }

    @Test
    void listByMerchantIdShouldMapBusinessExceptionThroughAdvice() throws Exception {
        when(categoryService.listByMerchantId(9102L)).thenThrow(new BaseException("category list unavailable"));

        mockMvc.perform(get("/user/category/list").param("merchantId", "9102"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("category list unavailable"));
    }

    private CategoryVO categoryVo(Long id, Long merchantId, String name) {
        CategoryVO vo = new CategoryVO();
        vo.setId(id);
        vo.setMerchantId(merchantId);
        vo.setName(name);
        vo.setSort(1);
        vo.setStatus(1);
        return vo;
    }
}
