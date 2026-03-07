package com.sky.controller.user;

import com.sky.dto.CartDTO;
import com.sky.result.Result;
import com.sky.service.CartService;
import com.sky.vo.CartVO;
import com.sky.context.BaseContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user/cart")
@Tag(name = "购物车接口")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping("/add")
    @Operation(summary = "添加商品到购物车")
    public Result<Void> add(@RequestBody @Validated CartDTO cartDTO) {
        Long userId = BaseContext.getCurrentId();
        return cartService.addToCart(userId, cartDTO);
    }

    @GetMapping("/list")
    @Operation(summary = "查询购物车列表")
    public Result<List<CartVO>> list() {
        Long userId = BaseContext.getCurrentId();
        return cartService.listCart(userId);
    }

    @PutMapping("/quantity/{cartId}")
    @Operation(summary = "更新购物车商品数量")
    public Result<Void> updateQuantity(@PathVariable Long cartId, @RequestParam Integer quantity) {
        Long userId = BaseContext.getCurrentId();
        return cartService.updateQuantity(userId, cartId, quantity);
    }

    @DeleteMapping("/{cartId}")
    @Operation(summary = "删除购物车商品")
    public Result<Void> delete(@PathVariable Long cartId) {
        Long userId = BaseContext.getCurrentId();
        return cartService.deleteCartItem(userId, cartId);
    }

    @DeleteMapping("/clear")
    @Operation(summary = "清空购物车")
    public Result<Void> clear() {
        Long userId = BaseContext.getCurrentId();
        return cartService.clearCart(userId);
    }

    @PutMapping("/selected/{cartId}")
    @Operation(summary = "更新选中状态")
    public Result<Void> updateSelected(@PathVariable Long cartId, @RequestParam Integer selected) {
        Long userId = BaseContext.getCurrentId();
        return cartService.updateSelected(userId, cartId, selected);
    }

    @PutMapping("/selected/all")
    @Operation(summary = "全选/取消全选")
    public Result<Void> updateAllSelected(@RequestParam Integer selected) {
        Long userId = BaseContext.getCurrentId();
        return cartService.updateAllSelected(userId, selected);
    }

    @GetMapping("/count")
    @Operation(summary = "查询购物车商品总数")
    public Result<Integer> getCount() {
        Long userId = BaseContext.getCurrentId();
        return cartService.getCartCount(userId);
    }

    @GetMapping("/selected")
    @Operation(summary = "查询选中的购物车商品")
    public Result<List<CartVO>> listSelected() {
        Long userId = BaseContext.getCurrentId();
        return cartService.listSelectedCart(userId);
    }
}
