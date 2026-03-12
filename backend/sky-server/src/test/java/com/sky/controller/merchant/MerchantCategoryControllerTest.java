package com.sky.controller.merchant;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.CategoryDTO;
import com.sky.entity.Category;
import com.sky.handler.GlobalExceptionHandler;
import com.sky.mapper.CategoryMapper;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import com.sky.vo.CategoryVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MerchantCategoryControllerTest {

    private final CategoryService categoryService = Mockito.mock(CategoryService.class);
    private final CategoryMapper categoryMapper = Mockito.mock(CategoryMapper.class);

    private MerchantCategoryController controller;
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        controller = new MerchantCategoryController();
        ReflectionTestUtils.setField(controller, "categoryService", categoryService);
        ReflectionTestUtils.setField(controller, "categoryMapper", categoryMapper);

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
    void listShouldReturnCurrentMerchantCategories() throws Exception {
        BaseContext.setCurrentId(91L);
        when(categoryMapper.selectList(any())).thenReturn(List.of(
                categoryEntity(9101L, 91L, "Hot"),
                categoryEntity(9102L, 91L, "Cold")
        ));

        mockMvc.perform(get("/merchant/category/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(9101))
                .andExpect(jsonPath("$.data[1].name").value("Cold"));
    }

    @Test
    void getByIdShouldReturnOwnedCategory() throws Exception {
        BaseContext.setCurrentId(92L);
        when(categoryService.getCategoryById(9200L)).thenReturn(Result.success(categoryVo(9200L, 92L, "Owned")));

        mockMvc.perform(get("/merchant/category/9200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(9200))
                .andExpect(jsonPath("$.data.name").value("Owned"));
    }

    @Test
    void getByIdShouldRejectCrossMerchantAccess() throws Exception {
        BaseContext.setCurrentId(92L);
        when(categoryService.getCategoryById(9201L)).thenReturn(Result.success(categoryVo(9201L, 99L, "Other")));

        mockMvc.perform(get("/merchant/category/9201"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value(MessageConstant.CATEGORY_NOT_FOUND));
    }

    @Test
    void requireOwnedCategoryShouldRejectNullResultPayloads() {
        when(categoryService.getCategoryById(9701L)).thenReturn(null);
        assertThatThrownBy(() -> ReflectionTestUtils.invokeMethod(controller, "requireOwnedCategory", 97L, 9701L))
                .isInstanceOf(com.sky.exception.BaseException.class);

        when(categoryService.getCategoryById(9702L)).thenReturn(Result.success(null));
        assertThatThrownBy(() -> ReflectionTestUtils.invokeMethod(controller, "requireOwnedCategory", 97L, 9702L))
                .isInstanceOf(com.sky.exception.BaseException.class);

        CategoryVO noMerchant = categoryVo(9703L, 97L, "No Merchant");
        noMerchant.setMerchantId(null);
        when(categoryService.getCategoryById(9703L)).thenReturn(Result.success(noMerchant));
        assertThatThrownBy(() -> ReflectionTestUtils.invokeMethod(controller, "requireOwnedCategory", 97L, 9703L))
                .isInstanceOf(com.sky.exception.BaseException.class);
    }

    @Test
    void requireOwnedCategoryShouldRejectNonSuccessCode() {
        when(categoryService.getCategoryById(9704L)).thenReturn(Result.error("query failed"));

        assertThatThrownBy(() -> ReflectionTestUtils.invokeMethod(controller, "requireOwnedCategory", 97L, 9704L))
                .isInstanceOf(com.sky.exception.BaseException.class);
    }

    @Test
    void addShouldInjectCurrentMerchantId() throws Exception {
        BaseContext.setCurrentId(93L);
        when(categoryService.addCategory(any(CategoryDTO.class))).thenReturn(Result.success());

        mockMvc.perform(post("/merchant/category")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoryDto(0L, "Snacks", 1))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        ArgumentCaptor<CategoryDTO> captor = ArgumentCaptor.forClass(CategoryDTO.class);
        verify(categoryService).addCategory(captor.capture());
        assertThat(captor.getValue().getMerchantId()).isEqualTo(93L);
    }

    @Test
    void updateShouldInjectCurrentMerchantId() throws Exception {
        BaseContext.setCurrentId(94L);
        when(categoryService.getCategoryById(9401L)).thenReturn(Result.success(categoryVo(9401L, 94L, "Soup")));
        when(categoryService.updateCategory(any(CategoryDTO.class))).thenReturn(Result.success());

        CategoryDTO dto = categoryDto(0L, "Soup", 2);
        dto.setId(9401L);

        mockMvc.perform(put("/merchant/category")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        ArgumentCaptor<CategoryDTO> captor = ArgumentCaptor.forClass(CategoryDTO.class);
        verify(categoryService).updateCategory(captor.capture());
        assertThat(captor.getValue().getMerchantId()).isEqualTo(94L);
    }

    @Test
    void deleteShouldDelegateOwnedCategory() throws Exception {
        BaseContext.setCurrentId(95L);
        when(categoryService.getCategoryById(9501L)).thenReturn(Result.success(categoryVo(9501L, 95L, "Rice")));
        when(categoryService.deleteCategory(9501L)).thenReturn(Result.success());

        mockMvc.perform(delete("/merchant/category/9501"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(categoryService).deleteCategory(9501L);
    }

    @Test
    void updateStatusShouldDelegateOwnedCategory() throws Exception {
        BaseContext.setCurrentId(96L);
        when(categoryService.getCategoryById(9601L)).thenReturn(Result.success(categoryVo(9601L, 96L, "Noodles")));
        when(categoryService.updateStatus(9601L, 0)).thenReturn(Result.success());

        mockMvc.perform(put("/merchant/category/status/9601").param("status", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(categoryService).updateStatus(9601L, 0);
    }

    private CategoryDTO categoryDto(Long merchantId, String name, Integer sort) {
        CategoryDTO dto = new CategoryDTO();
        dto.setMerchantId(merchantId);
        dto.setName(name);
        dto.setSort(sort);
        dto.setStatus(1);
        return dto;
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

    private Category categoryEntity(Long id, Long merchantId, String name) {
        Category category = new Category();
        category.setId(id);
        category.setMerchantId(merchantId);
        category.setName(name);
        category.setSort(1);
        category.setStatus(1);
        category.setIsDeleted(0);
        return category;
    }
}
