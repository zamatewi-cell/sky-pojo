package com.sky.service.impl;

import com.sky.dto.CartDTO;
import com.sky.entity.Cart;
import com.sky.entity.Product;
import com.sky.exception.BaseException;
import com.sky.mapper.CartMapper;
import com.sky.mapper.ProductMapper;
import com.sky.result.Result;
import com.sky.vo.CartVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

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
    void addToCartShouldThrowWhenProductDoesNotExist() {
        Long userId = 1021L;
        CartDTO cartDTO = buildCartDTO(12L, 220L, 1, 1);

        when(productMapper.selectById(220L)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> cartService.addToCart(userId, cartDTO));
        verify(cartMapper, never()).selectByUserIdAndProductId(userId, 220L);
    }

    @Test
    void addToCartShouldThrowWhenProductIsDeleted() {
        Long userId = 1022L;
        CartDTO cartDTO = buildCartDTO(12L, 221L, 1, 1);
        Product product = buildProduct(221L, 10, 1, 1);

        when(productMapper.selectById(221L)).thenReturn(product);

        Assertions.assertThrows(BaseException.class, () -> cartService.addToCart(userId, cartDTO));
        verify(cartMapper, never()).selectByUserIdAndProductId(userId, 221L);
    }

    @Test
    void addToCartShouldThrowWhenProductIsDisabled() {
        Long userId = 1023L;
        CartDTO cartDTO = buildCartDTO(12L, 222L, 1, 1);
        Product product = buildProduct(222L, 10, 0, 0);

        when(productMapper.selectById(222L)).thenReturn(product);

        Assertions.assertThrows(BaseException.class, () -> cartService.addToCart(userId, cartDTO));
        verify(cartMapper, never()).selectByUserIdAndProductId(userId, 222L);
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
    void addToCartShouldThrowWhenExistingQuantityWouldExceedStock() {
        Long userId = 1031L;
        CartDTO cartDTO = buildCartDTO(13L, 231L, 2, 1);
        Product product = buildProduct(231L, 5, 1, 0);
        Cart existingCart = new Cart();
        existingCart.setId(302L);
        existingCart.setUserId(userId);
        existingCart.setProductId(231L);
        existingCart.setQuantity(4);

        when(productMapper.selectById(231L)).thenReturn(product);
        when(cartMapper.selectByUserIdAndProductId(userId, 231L)).thenReturn(existingCart);

        Assertions.assertThrows(BaseException.class, () -> cartService.addToCart(userId, cartDTO));
        verify(cartMapper, never()).addQuantity(302L, 2);
        verify(cartMapper, never()).insert(any(Cart.class));
    }

    @Test
    void addToCartShouldUseExplicitSelectedValueWhenInserting() {
        Long userId = 1032L;
        CartDTO cartDTO = buildCartDTO(14L, 232L, 1, 0);
        Product product = buildProduct(232L, 5, 1, 0);

        when(productMapper.selectById(232L)).thenReturn(product);
        when(cartMapper.selectByUserIdAndProductId(userId, 232L)).thenReturn(null);
        when(cartMapper.insert(any(Cart.class))).thenReturn(1);

        cartService.addToCart(userId, cartDTO);

        ArgumentCaptor<Cart> cartCaptor = ArgumentCaptor.forClass(Cart.class);
        verify(cartMapper).insert(cartCaptor.capture());
        Assertions.assertEquals(0, cartCaptor.getValue().getSelected());
    }

    @Test
    void listCartShouldReturnMapperResults() {
        CartVO cartVO = new CartVO();
        cartVO.setId(501L);
        List<CartVO> cartVOList = List.of(cartVO);
        when(cartMapper.selectCartVOListByUserId(200L)).thenReturn(cartVOList);

        Result<List<CartVO>> result = cartService.listCart(200L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertSame(cartVOList, result.getData());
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
    void updateQuantityShouldThrowWhenCartDoesNotExist() {
        when(cartMapper.selectById(403L)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> cartService.updateQuantity(1050L, 403L, 1));
        verify(productMapper, never()).selectById(any());
    }

    @Test
    void updateQuantityShouldThrowWhenCartBelongsToAnotherUser() {
        Cart cart = new Cart();
        cart.setId(404L);
        cart.setUserId(999L);
        cart.setProductId(25L);
        when(cartMapper.selectById(404L)).thenReturn(cart);

        Assertions.assertThrows(BaseException.class, () -> cartService.updateQuantity(1051L, 404L, 1));
        verify(productMapper, never()).selectById(any());
    }

    @Test
    void updateQuantityShouldThrowWhenProductDoesNotExist() {
        Long userId = 1052L;
        Long cartId = 405L;
        Cart cart = new Cart();
        cart.setId(cartId);
        cart.setUserId(userId);
        cart.setProductId(26L);

        when(cartMapper.selectById(cartId)).thenReturn(cart);
        when(productMapper.selectById(26L)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> cartService.updateQuantity(userId, cartId, 1));
    }

    @Test
    void updateQuantityShouldThrowWhenRequestedQuantityExceedsStock() {
        Long userId = 1053L;
        Long cartId = 406L;
        Cart cart = new Cart();
        cart.setId(cartId);
        cart.setUserId(userId);
        cart.setProductId(27L);
        Product product = buildProduct(27L, 2, 1, 0);

        when(cartMapper.selectById(cartId)).thenReturn(cart);
        when(productMapper.selectById(27L)).thenReturn(product);

        Assertions.assertThrows(BaseException.class, () -> cartService.updateQuantity(userId, cartId, 3));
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
    void deleteCartItemShouldThrowWhenCartDoesNotBelongToUser() {
        Cart cart = new Cart();
        cart.setId(407L);
        cart.setUserId(888L);
        when(cartMapper.selectById(407L)).thenReturn(cart);

        Assertions.assertThrows(BaseException.class, () -> cartService.deleteCartItem(107L, 407L));
        verify(cartMapper, never()).deleteById(407L);
    }

    @Test
    void deleteCartItemShouldThrowWhenCartDoesNotExist() {
        when(cartMapper.selectById(4071L)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> cartService.deleteCartItem(1071L, 4071L));
        verify(cartMapper, never()).deleteById(4071L);
    }

    @Test
    void deleteCartItemShouldRemoveCartWhenOwned() {
        Cart cart = new Cart();
        cart.setId(408L);
        cart.setUserId(108L);
        when(cartMapper.selectById(408L)).thenReturn(cart);
        when(cartMapper.deleteById(408L)).thenReturn(1);

        Result<Void> result = cartService.deleteCartItem(108L, 408L);

        Assertions.assertEquals(200, result.getCode());
        verify(cartMapper).deleteById(408L);
    }

    @Test
    void clearCartShouldDelegateToMapper() {
        Result<Void> result = cartService.clearCart(109L);

        Assertions.assertEquals(200, result.getCode());
        verify(cartMapper).clearByUserId(109L);
    }

    @Test
    void updateSelectedShouldThrowWhenCartDoesNotBelongToUser() {
        Cart cart = new Cart();
        cart.setId(409L);
        cart.setUserId(999L);
        when(cartMapper.selectById(409L)).thenReturn(cart);

        Assertions.assertThrows(BaseException.class, () -> cartService.updateSelected(110L, 409L, 0));
        verify(cartMapper, never()).updateSelected(409L, 0);
    }

    @Test
    void updateSelectedShouldThrowWhenCartDoesNotExist() {
        when(cartMapper.selectById(4091L)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> cartService.updateSelected(1101L, 4091L, 0));
        verify(cartMapper, never()).updateSelected(4091L, 0);
    }

    @Test
    void updateSelectedShouldUpdateOwnedCart() {
        Cart cart = new Cart();
        cart.setId(410L);
        cart.setUserId(111L);
        when(cartMapper.selectById(410L)).thenReturn(cart);

        Result<Void> result = cartService.updateSelected(111L, 410L, 0);

        Assertions.assertEquals(200, result.getCode());
        verify(cartMapper).updateSelected(410L, 0);
    }

    @Test
    void updateAllSelectedShouldDelegateToMapper() {
        Result<Void> result = cartService.updateAllSelected(112L, 1);

        Assertions.assertEquals(200, result.getCode());
        verify(cartMapper).updateAllSelected(112L, 1);
    }

    @Test
    void getCartCountShouldFallbackToZeroWhenMapperReturnsNull() {
        when(cartMapper.selectTotalQuantityByUserId(106L)).thenReturn(null);

        Result<Integer> result = cartService.getCartCount(106L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(0, result.getData());
    }

    @Test
    void getCartCountShouldReturnMapperValueWhenPresent() {
        when(cartMapper.selectTotalQuantityByUserId(113L)).thenReturn(7);

        Result<Integer> result = cartService.getCartCount(113L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(7, result.getData());
    }

    @Test
    void listSelectedCartShouldReturnMapperResults() {
        CartVO cartVO = new CartVO();
        cartVO.setId(601L);
        List<CartVO> selectedCartList = List.of(cartVO);
        when(cartMapper.selectSelectedCartByUserId(114L)).thenReturn(selectedCartList);

        Result<List<CartVO>> result = cartService.listSelectedCart(114L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertSame(selectedCartList, result.getData());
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
