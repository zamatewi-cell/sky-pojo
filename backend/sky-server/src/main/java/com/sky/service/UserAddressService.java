package com.sky.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.entity.UserAddress;
import com.sky.result.Result;

import java.util.List;

/**
 * 用户地址Service
 */
public interface UserAddressService extends IService<UserAddress> {

    /**
     * 添加地址
     */
    Result<Void> addAddress(Long userId, UserAddress address);

    /**
     * 更新地址
     */
    Result<Void> updateAddress(Long userId, UserAddress address);

    /**
     * 删除地址
     */
    Result<Void> deleteAddress(Long userId, Long addressId);

    /**
     * 查询用户地址列表
     */
    Result<List<UserAddress>> listUserAddresses(Long userId);

    /**
     * 查询默认地址
     */
    Result<UserAddress> getDefaultAddress(Long userId);

    /**
     * 设置默认地址
     */
    Result<Void> setDefaultAddress(Long userId, Long addressId);

    /**
     * 查询地址详情
     */
    Result<UserAddress> getAddressDetail(Long userId, Long addressId);
}
