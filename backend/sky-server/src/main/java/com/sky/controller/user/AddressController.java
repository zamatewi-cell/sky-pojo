package com.sky.controller.user;

import com.sky.entity.UserAddress;
import com.sky.result.Result;
import com.sky.service.UserAddressService;
import com.sky.context.BaseContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户地址（用户端）
 */
@RestController
@RequestMapping("/user/address")
@Tag(name = "用户地址接口")
public class AddressController {

    @Autowired
    private UserAddressService userAddressService;

    @PostMapping
    @Operation(summary = "添加地址")
    public Result<Void> add(@RequestBody @Validated UserAddress address) {
        Long userId = BaseContext.getCurrentId();
        return userAddressService.addAddress(userId, address);
    }

    @PutMapping
    @Operation(summary = "更新地址")
    public Result<Void> update(@RequestBody @Validated UserAddress address) {
        Long userId = BaseContext.getCurrentId();
        return userAddressService.updateAddress(userId, address);
    }

    @DeleteMapping("/{addressId}")
    @Operation(summary = "删除地址")
    public Result<Void> delete(@PathVariable Long addressId) {
        Long userId = BaseContext.getCurrentId();
        return userAddressService.deleteAddress(userId, addressId);
    }

    @GetMapping("/list")
    @Operation(summary = "查询用户地址列表")
    public Result<List<UserAddress>> list() {
        Long userId = BaseContext.getCurrentId();
        return userAddressService.listUserAddresses(userId);
    }

    @GetMapping("/default")
    @Operation(summary = "查询默认地址")
    public Result<UserAddress> getDefault() {
        Long userId = BaseContext.getCurrentId();
        return userAddressService.getDefaultAddress(userId);
    }

    @PutMapping("/default/{addressId}")
    @Operation(summary = "设置默认地址")
    public Result<Void> setDefault(@PathVariable Long addressId) {
        Long userId = BaseContext.getCurrentId();
        return userAddressService.setDefaultAddress(userId, addressId);
    }

    @GetMapping("/{addressId}")
    @Operation(summary = "查询地址详情")
    public Result<UserAddress> getById(@PathVariable Long addressId) {
        Long userId = BaseContext.getCurrentId();
        return userAddressService.getAddressDetail(userId, addressId);
    }
}
