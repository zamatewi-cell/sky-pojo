package com.sky.controller.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sky.context.BaseContext;
import com.sky.dto.CartDTO;
import com.sky.exception.BaseException;
import com.sky.handler.GlobalExceptionHandler;
import com.sky.result.Result;
import com.sky.service.CartService;
import com.sky.vo.CartVO;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CartControllerTest {

    private final CartService cartService = Mockito.mock(CartService.class);

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        CartController controller = new CartController();
        ReflectionTestUtils.setField(controller, "cartService", cartService);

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
    void addShouldDelegateWithCurrentUserId() throws Exception {
        BaseContext.setCurrentId(401L);
        when(cartService.addToCart(eq(401L), any(CartDTO.class))).thenReturn(Result.success());

        mockMvc.perform(post("/user/cart/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cartDto(9001L, 8001L, 2))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(cartService).addToCart(eq(401L), any(CartDTO.class));
    }

    @Test
    void addShouldReturnBadRequestForInvalidPayload() throws Exception {
        BaseContext.setCurrentId(402L);

        mockMvc.perform(post("/user/cart/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cartDto(null, 8002L, null))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void listShouldReturnCartItems() throws Exception {
        BaseContext.setCurrentId(403L);
        when(cartService.listCart(403L)).thenReturn(Result.success(List.of(cartVo(1L, 7001L, "Noodles", 2, 1))));

        mockMvc.perform(get("/user/cart/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].productName").value("Noodles"))
                .andExpect(jsonPath("$.data[0].quantity").value(2));
    }

    @Test
    void updateQuantityShouldDelegateWithCurrentUserId() throws Exception {
        BaseContext.setCurrentId(404L);
        when(cartService.updateQuantity(404L, 1004L, 5)).thenReturn(Result.success());

        mockMvc.perform(put("/user/cart/quantity/1004").param("quantity", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(cartService).updateQuantity(404L, 1004L, 5);
    }

    @Test
    void deleteShouldDelegateWithCurrentUserId() throws Exception {
        BaseContext.setCurrentId(405L);
        when(cartService.deleteCartItem(405L, 1005L)).thenReturn(Result.success());

        mockMvc.perform(delete("/user/cart/1005"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(cartService).deleteCartItem(405L, 1005L);
    }

    @Test
    void clearShouldDelegateWithCurrentUserId() throws Exception {
        BaseContext.setCurrentId(406L);
        when(cartService.clearCart(406L)).thenReturn(Result.success());

        mockMvc.perform(delete("/user/cart/clear"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(cartService).clearCart(406L);
    }

    @Test
    void clearShouldMapBusinessExceptionThroughAdvice() throws Exception {
        BaseContext.setCurrentId(411L);
        when(cartService.clearCart(411L)).thenThrow(new BaseException("cart locked"));

        mockMvc.perform(delete("/user/cart/clear"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("cart locked"));
    }

    @Test
    void updateSelectedShouldDelegateWithCurrentUserId() throws Exception {
        BaseContext.setCurrentId(407L);
        when(cartService.updateSelected(407L, 1007L, 1)).thenReturn(Result.success());

        mockMvc.perform(put("/user/cart/selected/1007").param("selected", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(cartService).updateSelected(407L, 1007L, 1);
    }

    @Test
    void updateAllSelectedShouldDelegateWithCurrentUserId() throws Exception {
        BaseContext.setCurrentId(408L);
        when(cartService.updateAllSelected(408L, 0)).thenReturn(Result.success());

        mockMvc.perform(put("/user/cart/selected/all").param("selected", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(cartService).updateAllSelected(408L, 0);
    }

    @Test
    void updateAllSelectedShouldReturnBadRequestWhenSelectedMissing() throws Exception {
        BaseContext.setCurrentId(408L);

        mockMvc.perform(put("/user/cart/selected/all"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("selected不能为空"));
    }

    @Test
    void getCountShouldReturnCurrentValue() throws Exception {
        BaseContext.setCurrentId(409L);
        when(cartService.getCartCount(409L)).thenReturn(Result.success(7));

        mockMvc.perform(get("/user/cart/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(7));
    }

    @Test
    void listSelectedShouldReturnSelectedItems() throws Exception {
        BaseContext.setCurrentId(410L);
        when(cartService.listSelectedCart(410L)).thenReturn(Result.success(List.of(cartVo(2L, 7002L, "Rice", 1, 1))));

        mockMvc.perform(get("/user/cart/selected"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].productId").value(7002))
                .andExpect(jsonPath("$.data[0].selected").value(1));
    }

    private CartDTO cartDto(Long merchantId, Long productId, Integer quantity) {
        CartDTO dto = new CartDTO();
        dto.setMerchantId(merchantId);
        dto.setProductId(productId);
        dto.setQuantity(quantity);
        dto.setSelected(1);
        return dto;
    }

    private CartVO cartVo(Long id, Long productId, String productName, Integer quantity, Integer selected) {
        CartVO vo = new CartVO();
        vo.setId(id);
        vo.setMerchantId(9001L);
        vo.setMerchantName("Merchant");
        vo.setProductId(productId);
        vo.setProductName(productName);
        vo.setProductPrice(new BigDecimal("12.50"));
        vo.setQuantity(quantity);
        vo.setSelected(selected);
        return vo;
    }
}
