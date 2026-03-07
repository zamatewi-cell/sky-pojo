package com.sky.service.impl;

import com.sky.dto.CartDTO;
import com.sky.entity.Cart;
import com.sky.entity.Product;
import com.sky.exception.BaseException;
import com.sky.mapper.CartMapper;
import com.sky.mapper.ProductMapper;
import com.sky.result.Result;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    @Mock
    private CartMapper cartMapper;

    @Mock
    private ProductMapper productMapper;

    private CartServiceImpl cartService;

    @BeforeEach
    void setUp() {
        cartService = new CartServiceImpl();
        ReflectionTestUtils.setField(cartService, "baseMapper", cartMapper);
        ReflectionTestUtils.setField(cartService, "productMapper", productMapper);
    }

    @Test
    void addToCartShouldInsertNewCartWhenProductIsValid() {
        Long userId = 101L;
        CartDTO cartDTO = buildCartDTO(11L, 21L, 2, null);
        Product product = buildProduct(21L, 10, 1, 0);

        when(productMapper.selectById(21L)).thenReturn(product);
        when(cartMapper.selectByUserIdAndProductId(userId, 21L)).thenReturn(null);
        when(cartMapper.insert(any(Cart.class))).thenReturn(1);

        Result<Void> result = cartService.addToCart(userId, cartDTO);

        Assertions.assertEquals(200, result.getCode());
        ArgumentCaptor<Cart> cartCaptor = ArgumentCaptor.forClass(Cart.class);
        verify(cartMapper).insert(cartCaptor.capture());
        Cart savedCart = cartCaptor.getValue();
        Assertions.assertEquals(userId, savedCart.getUserId());
        Assertions.assertEquals(11L, savedCart.getMerchantId());
        Assertions.assertEquals(21L, savedCart.getProductId());
        Assertions.assertEquals(2, savedCart.getQuantity());
        Assertions.assertEquals(1, savedCart.getSelected());
        Assertions.assertNotNull(savedCart.getCreateTime());
        Assertions.assertNotNull(savedCart.getUpdateTime());
    }

    @Test
    void addToCartShouldIncreaseExistingQuantityWhenStockIsEnough() {
        Long userId = 102L;
        CartDTO cartDTO = buildCartDTO(12L, 22L, 2, 1);
        Product product = buildProduct(22L, 10, 1, 0);
        Cart existingCart = new Cart();
        existingCart.setId(301L);
        existingCart.setUserId(userId);
        existingCart.setProductId(22L);
        existingCart.setQuantity(3);

        when(productMapper.selectById(22L)).thenReturn(product);
        when(cartMapper.selectByUserIdAndProductId(userId, 22L)).thenReturn(existingCart);

        Result<Void> result = cartService.addToCart(userId, cartDTO);

        Assertions.assertEquals(200, result.getCode());
        verify(cartMapper).addQuantity(301L, 2);
        verify(cartMapper, never()).insert(any(Cart.class));
    }

    @Test
    void addToCartShouldThrowWhenRequestedQuantityExceedsStock() {
        Long userId = 103L;
        CartDTO cartDTO = buildCartDTO(13L, 23L, 6, 1);
        Product product = buildProduct(23L, 5, 1, 0);

        when(productMapper.selectById(23L)).thenReturn(product);

        Assertions.assertThrows(BaseException.class, () -> cartService.addToCart(userId, cartDTO));
        verify(cartMapper, never()).selectByUserIdAndProductId(userId, 23L);
        verify(cartMapper, never()).insert(any(Cart.class));
    }

    @Test
    void updateQuantityShouldRemoveCartWhenQuantityIsZero() {
        Long userId = 104L;
        Long cartId = 401L;
        Cart cart = new Cart();
        cart.setId(cartId);
        cart.setUserId(userId);
        cart.setProductId(24L);
        Product product = buildProduct(24L, 10, 1, 0);

        when(cartMapper.selectById(cartId)).thenReturn(cart);
        when(productMapper.selectById(24L)).thenReturn(product);
        when(cartMapper.deleteById(cartId)).thenReturn(1);

        Result<Void> result = cartService.updateQuantity(userId, cartId, 0);

        Assertions.assertEquals(200, result.getCode());
        verify(cartMapper).deleteById(cartId);
        verify(cartMapper, never()).updateById(any(Cart.class));
    }

    @Test
    void updateQuantityShouldPersistNewQuantityWhenPositive() {
        Long userId = 105L;
        Long cartId = 402L;
        Cart cart = new Cart();
        cart.setId(cartId);
        cart.setUserId(userId);
        cart.setProductId(25L);
        cart.setQuantity(1);
        Product product = buildProduct(25L, 10, 1, 0);

        when(cartMapper.selectById(cartId)).thenReturn(cart);
        when(productMapper.selectById(25L)).thenReturn(product);
        when(cartMapper.updateById(any(Cart.class))).thenReturn(1);

        Result<Void> result = cartService.updateQuantity(userId, cartId, 4);

        Assertions.assertEquals(200, result.getCode());
        ArgumentCaptor<Cart> cartCaptor = ArgumentCaptor.forClass(Cart.class);
        verify(cartMapper).updateById(cartCaptor.capture());
        Cart updatedCart = cartCaptor.getValue();
        Assertions.assertEquals(4, updatedCart.getQuantity());
        Assertions.assertNotNull(updatedCart.getUpdateTime());
    }

    @Test
    void getCartCountShouldFallbackToZeroWhenMapperReturnsNull() {
        when(cartMapper.selectTotalQuantityByUserId(106L)).thenReturn(null);

        Result<Integer> result = cartService.getCartCount(106L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(0, result.getData());
    }

    private CartDTO buildCartDTO(Long merchantId, Long productId, Integer quantity, Integer selected) {
        CartDTO cartDTO = new CartDTO();
        cartDTO.setMerchantId(merchantId);
        cartDTO.setProductId(productId);
        cartDTO.setQuantity(quantity);
        cartDTO.setSelected(selected);
        return cartDTO;
    }

    private Product buildProduct(Long productId, Integer stock, Integer status, Integer isDeleted) {
        Product product = new Product();
        product.setId(productId);
        product.setStock(stock);
        product.setStatus(status);
        product.setIsDeleted(isDeleted);
        return product;
    }
}
