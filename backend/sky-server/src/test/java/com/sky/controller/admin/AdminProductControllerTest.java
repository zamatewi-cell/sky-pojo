package com.sky.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sky.dto.ProductDTO;
import com.sky.entity.Merchant;
import com.sky.entity.Product;
import com.sky.exception.BaseException;
import com.sky.handler.GlobalExceptionHandler;
import com.sky.mapper.MerchantMapper;
import com.sky.mapper.ProductMapper;
import com.sky.result.Result;
import com.sky.service.ProductService;
import com.sky.vo.ProductVO;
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

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminProductControllerTest {

    private final ProductService productService = Mockito.mock(ProductService.class);
    private final ProductMapper productMapper = Mockito.mock(ProductMapper.class);
    private final MerchantMapper merchantMapper = Mockito.mock(MerchantMapper.class);

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        AdminProductController controller = new AdminProductController();
        ReflectionTestUtils.setField(controller, "productService", productService);
        ReflectionTestUtils.setField(controller, "productMapper", productMapper);
        ReflectionTestUtils.setField(controller, "merchantMapper", merchantMapper);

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

    @Test
    void addShouldDelegateValidatedPayload() throws Exception {
        when(productService.addProduct(any(ProductDTO.class))).thenReturn(Result.success());

        mockMvc.perform(post("/admin/product")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDto(21L, 2101L, "Orange Juice"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(productService).addProduct(any(ProductDTO.class));
    }

    @Test
    void addShouldReturnBadRequestForInvalidPayload() throws Exception {
        mockMvc.perform(post("/admin/product")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProductDTO())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void updateShouldDelegateValidatedPayload() throws Exception {
        when(productService.updateProduct(any(ProductDTO.class))).thenReturn(Result.success());

        ProductDTO dto = productDto(22L, 2201L, "Latte");
        dto.setId(2202L);

        mockMvc.perform(put("/admin/product")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(productService).updateProduct(any(ProductDTO.class));
    }

    @Test
    void deleteShouldDelegateId() throws Exception {
        when(productService.deleteProduct(2301L)).thenReturn(Result.success());

        mockMvc.perform(delete("/admin/product/2301"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(productService).deleteProduct(2301L);
    }

    @Test
    void getByIdShouldReturnWrappedProduct() throws Exception {
        when(productService.getProductById(2401L)).thenReturn(Result.success(productVo(2401L, "Burger")));

        mockMvc.perform(get("/admin/product/2401"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(2401))
                .andExpect(jsonPath("$.data.name").value("Burger"));
    }

    @Test
    void listShouldReturnPagedProductsWithMerchantName() throws Exception {
        Page<Product> pageData = new Page<>(2, 1);
        pageData.setRecords(List.of(productEntity(2501L, 25L, "Noodle")));
        pageData.setTotal(3L);

        when(productMapper.selectPage(any(Page.class), any())).thenReturn(pageData);
        when(merchantMapper.selectBatchIds(List.of(25L))).thenReturn(List.of(merchant(25L, "Sky Demo Kitchen")));

        mockMvc.perform(get("/admin/product/list")
                        .param("keyword", "Noodle")
                        .param("page", "2")
                        .param("pageSize", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(3))
                .andExpect(jsonPath("$.data.page").value(2))
                .andExpect(jsonPath("$.data.pageSize").value(1))
                .andExpect(jsonPath("$.data.list[0].id").value(2501))
                .andExpect(jsonPath("$.data.list[0].name").value("Noodle"))
                .andExpect(jsonPath("$.data.list[0].merchantName").value("Sky Demo Kitchen"));

        ArgumentCaptor<Page<Product>> pageCaptor = ArgumentCaptor.forClass(Page.class);
        verify(productMapper).selectPage(pageCaptor.capture(), any());
        assertThat(pageCaptor.getValue().getCurrent()).isEqualTo(2L);
        assertThat(pageCaptor.getValue().getSize()).isEqualTo(1L);
    }

    @Test
    void listShouldUseDefaultPagingWhenInputMissing() {
        Page<Product> pageData = new Page<>(1, 10);
        pageData.setRecords(List.of(productEntity(2502L, 26L, "Soup")));
        pageData.setTotal(1L);

        when(productMapper.selectPage(any(Page.class), any())).thenReturn(pageData);
        when(merchantMapper.selectBatchIds(List.of(26L))).thenReturn(List.of(merchant(26L, "Merchant 26")));

        var result = new AdminProductController();
        ReflectionTestUtils.setField(result, "productService", productService);
        ReflectionTestUtils.setField(result, "productMapper", productMapper);
        ReflectionTestUtils.setField(result, "merchantMapper", merchantMapper);

        var response = result.list(null, "  ", null, null);

        assertThat(response.getData().getPage()).isEqualTo(1L);
        assertThat(response.getData().getPageSize()).isEqualTo(10L);
        assertThat(response.getData().getList()).hasSize(1);
        assertThat(response.getData().getList().get(0).getMerchantName()).isEqualTo("Merchant 26");
    }

    @Test
    void updateStatusShouldDelegateParams() throws Exception {
        when(productService.updateStatus(2601L, 1)).thenReturn(Result.success());

        mockMvc.perform(put("/admin/product/status/2601").param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(productService).updateStatus(2601L, 1);
    }

    @Test
    void updateRecommendShouldDelegateParams() throws Exception {
        when(productService.updateRecommend(2701L, 1)).thenReturn(Result.success());

        mockMvc.perform(put("/admin/product/recommend/2701").param("isRecommend", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(productService).updateRecommend(2701L, 1);
    }

    @Test
    void updateNewShouldDelegateParams() throws Exception {
        when(productService.updateNew(2801L, 1)).thenReturn(Result.success());

        mockMvc.perform(put("/admin/product/new/2801").param("isNew", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(productService).updateNew(2801L, 1);
    }

    @Test
    void updateHotShouldDelegateParams() throws Exception {
        when(productService.updateHot(2901L, 1)).thenReturn(Result.success());

        mockMvc.perform(put("/admin/product/hot/2901").param("isHot", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(productService).updateHot(2901L, 1);
    }

    @Test
    void updateHotShouldMapBusinessExceptionThroughAdvice() throws Exception {
        when(productService.updateHot(2902L, 0)).thenThrow(new BaseException("cannot mark hot"));

        mockMvc.perform(put("/admin/product/hot/2902").param("isHot", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("cannot mark hot"))
                .andExpect(jsonPath("$.msg").value("cannot mark hot"));
    }

    private ProductDTO productDto(Long merchantId, Long categoryId, String name) {
        ProductDTO dto = new ProductDTO();
        dto.setMerchantId(merchantId);
        dto.setCategoryId(categoryId);
        dto.setName(name);
        dto.setDescription(name + " desc");
        dto.setImage("https://example.test/" + name);
        dto.setPrice(new BigDecimal("18.50"));
        dto.setOriginalPrice(new BigDecimal("22.00"));
        dto.setStock(30);
        dto.setIsRecommend(1);
        dto.setIsNew(1);
        dto.setIsHot(0);
        dto.setStatus(1);
        return dto;
    }

    private ProductVO productVo(Long id, String name) {
        ProductVO vo = new ProductVO();
        vo.setId(id);
        vo.setMerchantId(21L);
        vo.setCategoryId(2101L);
        vo.setName(name);
        vo.setDescription(name + " desc");
        vo.setPrice(new BigDecimal("19.90"));
        vo.setStock(50);
        vo.setStatus(1);
        return vo;
    }

    private Product productEntity(Long id, Long merchantId, String name) {
        Product product = new Product();
        product.setId(id);
        product.setMerchantId(merchantId);
        product.setCategoryId(2101L);
        product.setName(name);
        product.setDescription(name + " desc");
        product.setPrice(new BigDecimal("19.90"));
        product.setStock(50);
        product.setStatus(1);
        product.setIsDeleted(0);
        return product;
    }

    private Merchant merchant(Long id, String name) {
        Merchant merchant = new Merchant();
        merchant.setId(id);
        merchant.setName(name);
        return merchant;
    }
}
