package com.sky.controller.merchant;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.ProductDTO;
import com.sky.handler.GlobalExceptionHandler;
import com.sky.result.Result;
import com.sky.service.ProductService;
import com.sky.vo.ProductVO;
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

class MerchantProductControllerTest {

    private final ProductService productService = Mockito.mock(ProductService.class);

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        MerchantProductController controller = new MerchantProductController();
        ReflectionTestUtils.setField(controller, "productService", productService);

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
    void listShouldFilterAndPaginateCurrentMerchantProducts() throws Exception {
        BaseContext.setCurrentId(81L);
        when(productService.listByMerchantId(81L)).thenReturn(Result.success(List.of(
                productVo(8101L, 81L, 901L, "Noodle"),
                productVo(8102L, 81L, 902L, "Soup"),
                productVo(8103L, 81L, 901L, "Noodle Deluxe")
        )));

        mockMvc.perform(get("/merchant/product/list")
                        .param("categoryId", "901")
                        .param("keyword", "noodle")
                        .param("page", "1")
                        .param("pageSize", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(2))
                .andExpect(jsonPath("$.data.list[0].id").value(8101))
                .andExpect(jsonPath("$.data.pageSize").value(1));
    }

    @Test
    void getByIdShouldReturnOwnedProduct() throws Exception {
        BaseContext.setCurrentId(82L);
        when(productService.getProductById(8201L)).thenReturn(Result.success(productVo(8201L, 82L, 901L, "Rice")));

        mockMvc.perform(get("/merchant/product/8201"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(8201))
                .andExpect(jsonPath("$.data.name").value("Rice"));
    }

    @Test
    void getByIdShouldRejectCrossMerchantAccess() throws Exception {
        BaseContext.setCurrentId(82L);
        when(productService.getProductById(8202L)).thenReturn(Result.success(productVo(8202L, 99L, 901L, "Other Merchant Product")));

        mockMvc.perform(get("/merchant/product/8202"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value(MessageConstant.PRODUCT_NOT_FOUND));
    }

    @Test
    void addShouldInjectCurrentMerchantId() throws Exception {
        BaseContext.setCurrentId(83L);
        when(productService.addProduct(any(ProductDTO.class))).thenReturn(Result.success());

        mockMvc.perform(post("/merchant/product")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDto(0L, 903L, "Tea"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        ArgumentCaptor<ProductDTO> captor = ArgumentCaptor.forClass(ProductDTO.class);
        verify(productService).addProduct(captor.capture());
        assertThat(captor.getValue().getMerchantId()).isEqualTo(83L);
    }

    @Test
    void updateShouldInjectCurrentMerchantId() throws Exception {
        BaseContext.setCurrentId(84L);
        when(productService.getProductById(8401L)).thenReturn(Result.success(productVo(8401L, 84L, 904L, "Milk")));
        when(productService.updateProduct(any(ProductDTO.class))).thenReturn(Result.success());

        ProductDTO dto = productDto(0L, 904L, "Milk");
        dto.setId(8401L);

        mockMvc.perform(put("/merchant/product")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        ArgumentCaptor<ProductDTO> captor = ArgumentCaptor.forClass(ProductDTO.class);
        verify(productService).updateProduct(captor.capture());
        assertThat(captor.getValue().getMerchantId()).isEqualTo(84L);
    }

    @Test
    void deleteShouldRejectCrossMerchantAccess() throws Exception {
        BaseContext.setCurrentId(85L);
        when(productService.getProductById(8501L)).thenReturn(Result.success(productVo(8501L, 99L, 905L, "Hidden")));

        mockMvc.perform(delete("/merchant/product/8501"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value(MessageConstant.PRODUCT_NOT_FOUND));
    }

    @Test
    void updateStatusShouldDelegateOwnedProduct() throws Exception {
        BaseContext.setCurrentId(86L);
        when(productService.getProductById(8601L)).thenReturn(Result.success(productVo(8601L, 86L, 906L, "Cake")));
        when(productService.updateStatus(8601L, 0)).thenReturn(Result.success());

        mockMvc.perform(put("/merchant/product/status/8601").param("status", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(productService).updateStatus(8601L, 0);
    }

    @Test
    void updateRecommendShouldDelegateOwnedProduct() throws Exception {
        BaseContext.setCurrentId(87L);
        when(productService.getProductById(8701L)).thenReturn(Result.success(productVo(8701L, 87L, 907L, "Coffee")));
        when(productService.updateRecommend(8701L, 1)).thenReturn(Result.success());

        mockMvc.perform(put("/merchant/product/recommend/8701").param("isRecommend", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(productService).updateRecommend(8701L, 1);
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
        dto.setStatus(1);
        return dto;
    }

    private ProductVO productVo(Long id, Long merchantId, Long categoryId, String name) {
        ProductVO vo = new ProductVO();
        vo.setId(id);
        vo.setMerchantId(merchantId);
        vo.setCategoryId(categoryId);
        vo.setName(name);
        vo.setDescription(name + " desc");
        vo.setPrice(new BigDecimal("16.80"));
        vo.setStock(20);
        vo.setStatus(1);
        vo.setIsRecommend(0);
        return vo;
    }
}
