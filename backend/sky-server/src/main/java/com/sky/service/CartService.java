package com.sky.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.dto.CartDTO;
import com.sky.entity.Cart;
import com.sky.result.Result;
import com.sky.vo.CartVO;

import java.util.List;

/**
 * 购物车Service
 */
public interface CartService extends IService<Cart> {

    /**
     * 添加商品到购物车
     */
    Result<Void> addToCart(Long userId, CartDTO cartDTO);

    /**
     * 查询用户购物车列表
     */
    Result<List<CartVO>> listCart(Long userId);

    /**
     * 更新购物车商品数量
     */
    Result<Void> updateQuantity(Long userId, Long cartId, Integer quantity);

    /**
     * 删除购物车商品
     */
    Result<Void> deleteCartItem(Long userId, Long cartId);

    /**
     * 清空购物车
     */
    Result<Void> clearCart(Long userId);

    /**
     * 更新选中状态
     */
    Result<Void> updateSelected(Long userId, Long cartId, Integer selected);

    /**
     * 全选/取消全选
     */
    Result<Void> updateAllSelected(Long userId, Integer selected);

    /**
     * 查询购物车商品总数
     */
    Result<Integer> getCartCount(Long userId);

    /**
     * 查询选中的购物车商品（用于结算）
     */
    Result<List<CartVO>> listSelectedCart(Long userId);
}
