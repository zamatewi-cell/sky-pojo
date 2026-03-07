package com.sky.controller.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sky.dto.CategoryDTO;
import com.sky.exception.BaseException;
import com.sky.handler.GlobalExceptionHandler;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import com.sky.vo.CategoryVO;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminCategoryControllerTest {

    private final CategoryService categoryService = Mockito.mock(CategoryService.class);

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        AdminCategoryController controller = new AdminCategoryController();
        ReflectionTestUtils.setField(controller, "categoryService", categoryService);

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
        validator.close();
    }

    @Test
    void addShouldDelegateValidatedPayload() throws Exception {
        when(categoryService.addCategory(any(CategoryDTO.class))).thenReturn(Result.success());

        mockMvc.perform(post("/admin/category")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoryDto(11L, "Staples", 1))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(categoryService).addCategory(any(CategoryDTO.class));
    }

    @Test
    void addShouldReturnBadRequestForInvalidPayload() throws Exception {
        mockMvc.perform(post("/admin/category")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CategoryDTO())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void updateShouldDelegateValidatedPayload() throws Exception {
        when(categoryService.updateCategory(any(CategoryDTO.class))).thenReturn(Result.success());

        CategoryDTO dto = categoryDto(12L, "Beverages", 2);
        dto.setId(1201L);

        mockMvc.perform(put("/admin/category")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(categoryService).updateCategory(any(CategoryDTO.class));
    }

    @Test
    void deleteShouldDelegateId() throws Exception {
        when(categoryService.deleteCategory(1301L)).thenReturn(Result.success());

        mockMvc.perform(delete("/admin/category/1301"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(categoryService).deleteCategory(1301L);
    }

    @Test
    void getByIdShouldReturnWrappedCategory() throws Exception {
        when(categoryService.getCategoryById(1401L)).thenReturn(Result.success(categoryVo(1401L, "Fruit")));

        mockMvc.perform(get("/admin/category/1401"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1401))
                .andExpect(jsonPath("$.data.name").value("Fruit"));
    }

    @Test
    void listByMerchantIdShouldReturnCollection() throws Exception {
        when(categoryService.listByMerchantId(15L)).thenReturn(Result.success(List.of(
                categoryVo(1501L, "Cold"),
                categoryVo(1502L, "Hot")
        )));

        mockMvc.perform(get("/admin/category/list").param("merchantId", "15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(1501))
                .andExpect(jsonPath("$.data[1].name").value("Hot"));
    }

    @Test
    void listByMerchantIdShouldReturnBadRequestWhenMerchantIdMissing() throws Exception {
        mockMvc.perform(get("/admin/category/list"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("merchantId不能为空"));
    }

    @Test
    void updateStatusShouldMapBusinessExceptionThroughAdvice() throws Exception {
        when(categoryService.updateStatus(1601L, 0)).thenThrow(new BaseException("category in use"));

        mockMvc.perform(put("/admin/category/status/1601").param("status", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("category in use"))
                .andExpect(jsonPath("$.msg").value("category in use"));
    }

    @Test
    void updateStatusShouldDelegateSuccessPath() throws Exception {
        when(categoryService.updateStatus(1602L, 1)).thenReturn(Result.success());

        mockMvc.perform(put("/admin/category/status/1602").param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(categoryService).updateStatus(1602L, 1);
    }

    private CategoryDTO categoryDto(Long merchantId, String name, Integer sort) {
        CategoryDTO dto = new CategoryDTO();
        dto.setMerchantId(merchantId);
        dto.setName(name);
        dto.setSort(sort);
        dto.setStatus(1);
        return dto;
    }

    private CategoryVO categoryVo(Long id, String name) {
        CategoryVO vo = new CategoryVO();
        vo.setId(id);
        vo.setMerchantId(11L);
        vo.setName(name);
        vo.setSort(1);
        vo.setStatus(1);
        return vo;
    }
}
