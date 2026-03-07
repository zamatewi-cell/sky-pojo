package com.sky.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sky.entity.UserAddress;
import com.sky.exception.BaseException;
import com.sky.mapper.UserAddressMapper;
import com.sky.result.Result;
import com.sky.service.UserAddressService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户地址Service实现
 */
@Service
public class UserAddressServiceImpl extends ServiceImpl<UserAddressMapper, UserAddress> implements UserAddressService {

    private static final int DEFAULT_ADDRESS = 1;

    @Override
    @Transactional
    public Result<Void> addAddress(Long userId, UserAddress address) {
        address.setUserId(userId);
        address.setCreateTime(LocalDateTime.now());
        address.setUpdateTime(LocalDateTime.now());
        address.setIsDeleted(0);

        // 用户的首个地址，自动设为默认地址
        if (address.getIsDefault() == null) {
            address.setIsDefault(0);
        }
        boolean shouldSetDefault = address.getIsDefault() == DEFAULT_ADDRESS
                || baseMapper.selectDefaultByUserId(userId) == null;
        if (shouldSetDefault) {
            baseMapper.clearDefaultByUserId(userId);
            address.setIsDefault(DEFAULT_ADDRESS);
        }

        save(address);
        return Result.success();
    }

    @Override
    public Result<Void> updateAddress(Long userId, UserAddress address) {
        if (address.getId() == null) {
            throw new BaseException("地址ID不能为空");
        }

        // 验证地址是否属于当前用户
        UserAddress existing = baseMapper.selectByIdAndUserId(address.getId(), userId);
        if (existing == null) {
            throw new BaseException("地址不存在");
        }

        address.setUserId(userId);
        address.setUpdateTime(LocalDateTime.now());

        // 如果设置为默认地址，先取消其他默认地址
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            baseMapper.clearDefaultByUserId(userId);
        }

        updateById(address);

        ensureDefaultAddressExists(userId);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> deleteAddress(Long userId, Long addressId) {
        // 验证地址是否属于当前用户
        UserAddress existing = baseMapper.selectByIdAndUserId(addressId, userId);
        if (existing == null) {
            throw new BaseException("地址不存在");
        }

        // 逻辑删除
        UserAddress address = new UserAddress();
        address.setId(addressId);
        address.setIsDeleted(1);
        address.setUpdateTime(LocalDateTime.now());
        updateById(address);

        // 删除默认地址后自动设置下一条地址为默认
        if (existing.getIsDefault() != null && existing.getIsDefault() == DEFAULT_ADDRESS) {
            baseMapper.clearDefaultByUserId(userId);
            UserAddress nextAddress = baseMapper.selectFirstByUserId(userId);
            if (nextAddress != null) {
                UserAddress nextDefaultAddress = new UserAddress();
                nextDefaultAddress.setId(nextAddress.getId());
                nextDefaultAddress.setIsDefault(DEFAULT_ADDRESS);
                nextDefaultAddress.setUpdateTime(LocalDateTime.now());
                updateById(nextDefaultAddress);
            }
        }

        return Result.success();
    }

    @Override
    public Result<List<UserAddress>> listUserAddresses(Long userId) {
        List<UserAddress> list = baseMapper.selectByUserId(userId);
        return Result.success(list);
    }

    @Override
    public Result<UserAddress> getDefaultAddress(Long userId) {
        UserAddress address = baseMapper.selectDefaultByUserId(userId);
        return Result.success(address);
    }

    @Override
    @Transactional
    public Result<Void> setDefaultAddress(Long userId, Long addressId) {
        // 验证地址是否属于当前用户
        UserAddress existing = baseMapper.selectByIdAndUserId(addressId, userId);
        if (existing == null) {
            throw new BaseException("地址不存在");
        }

        // 取消其他默认地址
        baseMapper.clearDefaultByUserId(userId);

        // 设置当前地址为默认
        UserAddress address = new UserAddress();
        address.setId(addressId);
        address.setIsDefault(1);
        address.setUpdateTime(LocalDateTime.now());
        updateById(address);

        return Result.success();
    }

    @Override
    public Result<UserAddress> getAddressDetail(Long userId, Long addressId) {
        UserAddress address = baseMapper.selectByIdAndUserId(addressId, userId);
        if (address == null) {
            throw new BaseException("地址不存在");
        }
        return Result.success(address);
    }

    private void ensureDefaultAddressExists(Long userId) {
        UserAddress defaultAddress = baseMapper.selectDefaultByUserId(userId);
        if (defaultAddress != null) {
            return;
        }

        UserAddress fallbackAddress = baseMapper.selectFirstByUserId(userId);
        if (fallbackAddress == null) {
            return;
        }

        UserAddress newDefaultAddress = new UserAddress();
        newDefaultAddress.setId(fallbackAddress.getId());
        newDefaultAddress.setIsDefault(DEFAULT_ADDRESS);
        newDefaultAddress.setUpdateTime(LocalDateTime.now());
        updateById(newDefaultAddress);
    }
}
