package com.sky.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sky.dto.CartDTO;
import com.sky.entity.Cart;
import com.sky.entity.Product;
import com.sky.exception.BaseException;
import com.sky.mapper.CartMapper;
import com.sky.mapper.ProductMapper;
import com.sky.result.Result;
import com.sky.service.CartService;
import com.sky.vo.CartVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 购物车Service实现
 */
@Service
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements CartService {

    @Autowired
    private ProductMapper productMapper;

    @Override
    @Transactional
    public Result<Void> addToCart(Long userId, CartDTO cartDTO) {
        // 检查商品是否存在且上架
        Product product = productMapper.selectById(cartDTO.getProductId());
        if (product == null || product.getIsDeleted() == 1) {
            throw new BaseException("商品不存在");
        }
        if (product.getStatus() != 1) {
            throw new BaseException("商品已下架");
        }

        // 检查库存
        if (product.getStock() < cartDTO.getQuantity()) {
            throw new BaseException("商品库存不足");
        }

        // 查询购物车是否已有该商品
        Cart existingCart = baseMapper.selectByUserIdAndProductId(userId, cartDTO.getProductId());

        if (existingCart != null) {
            // 更新数量
            int newQuantity = existingCart.getQuantity() + cartDTO.getQuantity();
            if (newQuantity > product.getStock()) {
                throw new BaseException("商品库存不足");
            }
            baseMapper.addQuantity(existingCart.getId(), cartDTO.getQuantity());
        } else {
            // 新增购物车记录
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setMerchantId(cartDTO.getMerchantId());
            cart.setProductId(cartDTO.getProductId());
            cart.setQuantity(cartDTO.getQuantity());
            cart.setSelected(cartDTO.getSelected() != null ? cartDTO.getSelected() : 1);
            cart.setCreateTime(LocalDateTime.now());
            cart.setUpdateTime(LocalDateTime.now());
            save(cart);
        }

        return Result.success();
    }

    @Override
    public Result<List<CartVO>> listCart(Long userId) {
        List<CartVO> list = baseMapper.selectCartVOListByUserId(userId);
        return Result.success(list);
    }

    @Override
    public Result<Void> updateQuantity(Long userId, Long cartId, Integer quantity) {
        // 验证购物车项是否属于当前用户
        Cart cart = getById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BaseException("购物车项不存在");
        }

        // 检查库存
        Product product = productMapper.selectById(cart.getProductId());
        if (product == null || quantity > product.getStock()) {
            throw new BaseException("商品库存不足");
        }

        if (quantity <= 0) {
            // 数量小于等于0，删除该购物车项
            removeById(cartId);
        } else {
            cart.setQuantity(quantity);
            cart.setUpdateTime(LocalDateTime.now());
            updateById(cart);
        }

        return Result.success();
    }

    @Override
    public Result<Void> deleteCartItem(Long userId, Long cartId) {
        // 验证购物车项是否属于当前用户
        Cart cart = getById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BaseException("购物车项不存在");
        }

        removeById(cartId);
        return Result.success();
    }

    @Override
    public Result<Void> clearCart(Long userId) {
        baseMapper.clearByUserId(userId);
        return Result.success();
    }

    @Override
    public Result<Void> updateSelected(Long userId, Long cartId, Integer selected) {
        // 验证购物车项是否属于当前用户
        Cart cart = getById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BaseException("购物车项不存在");
        }

        baseMapper.updateSelected(cartId, selected);
        return Result.success();
    }

    @Override
    public Result<Void> updateAllSelected(Long userId, Integer selected) {
        baseMapper.updateAllSelected(userId, selected);
        return Result.success();
    }

    @Override
    public Result<Integer> getCartCount(Long userId) {
        Integer count = baseMapper.selectTotalQuantityByUserId(userId);
        return Result.success(count != null ? count : 0);
    }

    @Override
    public Result<List<CartVO>> listSelectedCart(Long userId) {
        List<CartVO> list = baseMapper.selectSelectedCartByUserId(userId);
        return Result.success(list);
    }
}
