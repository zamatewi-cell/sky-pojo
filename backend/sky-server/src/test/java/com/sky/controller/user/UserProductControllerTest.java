package com.sky.controller.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sky.exception.BaseException;
import com.sky.handler.GlobalExceptionHandler;
import com.sky.result.Result;
import com.sky.service.ProductService;
import com.sky.vo.ProductListVO;
import com.sky.vo.ProductVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserProductControllerTest {

    private final ProductService productService = Mockito.mock(ProductService.class);

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        UserProductController controller = new UserProductController();
        ReflectionTestUtils.setField(controller, "productService", productService);

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void getByIdShouldReturnProductDetail() throws Exception {
        when(productService.getProductById(8101L)).thenReturn(Result.success(productVo(8101L, "Spicy Noodles")));

        mockMvc.perform(get("/user/product/8101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(8101))
                .andExpect(jsonPath("$.data.name").value("Spicy Noodles"));
    }

    @Test
    void listByCategoryIdShouldDelegateCategoryFilter() throws Exception {
        when(productService.listByCategoryId(8201L)).thenReturn(Result.success(List.of(productListVo(8202L, "Rice Bowl"))));

        mockMvc.perform(get("/user/product/list").param("categoryId", "8201"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(8202))
                .andExpect(jsonPath("$.data[0].name").value("Rice Bowl"));

        verify(productService).listByCategoryId(8201L);
    }

    @Test
    void listByCategoryIdShouldReturnBadRequestWhenCategoryIdMissing() throws Exception {
        mockMvc.perform(get("/user/product/list"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("categoryId不能为空"));
    }

    @Test
    void listRecommendShouldUseDefaultLimitWhenMissing() throws Exception {
        when(productService.listRecommend(6)).thenReturn(Result.success(List.of(productListVo(8301L, "Recommend"))));

        mockMvc.perform(get("/user/product/recommend"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(8301));

        verify(productService).listRecommend(6);
    }

    @Test
    void listNewShouldDelegateCustomLimit() throws Exception {
        when(productService.listNew(3)).thenReturn(Result.success(List.of(productListVo(8401L, "New Product"))));

        mockMvc.perform(get("/user/product/new").param("limit", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].name").value("New Product"));

        verify(productService).listNew(3);
    }

    @Test
    void listHotShouldUseDefaultLimitWhenMissing() throws Exception {
        when(productService.listHot(6)).thenReturn(Result.success(List.of(productListVo(8501L, "Hot Product"))));

        mockMvc.perform(get("/user/product/hot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(8501))
                .andExpect(jsonPath("$.data[0].name").value("Hot Product"));

        verify(productService).listHot(6);
    }

    @Test
    void listHotShouldMapBusinessExceptionThroughAdvice() throws Exception {
        when(productService.listHot(4)).thenThrow(new BaseException("hot list unavailable"));

        mockMvc.perform(get("/user/product/hot").param("limit", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("hot list unavailable"));
    }

    private ProductVO productVo(Long id, String name) {
        ProductVO vo = new ProductVO();
        vo.setId(id);
        vo.setMerchantId(9001L);
        vo.setCategoryId(8201L);
        vo.setName(name);
        vo.setDescription("detail");
        vo.setImage("product.png");
        vo.setPrice(new BigDecimal("19.90"));
        vo.setStock(10);
        vo.setStatus(1);
        return vo;
    }

    private ProductListVO productListVo(Long id, String name) {
        ProductListVO vo = new ProductListVO();
        vo.setId(id);
        vo.setName(name);
        vo.setImage("list.png");
        vo.setPrice(new BigDecimal("15.00"));
        vo.setSales(20);
        vo.setIsRecommend(1);
        vo.setIsNew(1);
        vo.setIsHot(0);
        return vo;
    }
}
