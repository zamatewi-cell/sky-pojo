package com.sky.service.impl;

import com.sky.entity.UserAddress;
import com.sky.exception.BaseException;
import com.sky.mapper.UserAddressMapper;
import com.sky.result.Result;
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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserAddressServiceImplTest {

    @Mock
    private UserAddressMapper userAddressMapper;

    private UserAddressServiceImpl userAddressService;

    @BeforeEach
    void setUp() {
        userAddressService = new UserAddressServiceImpl();
        ReflectionTestUtils.setField(userAddressService, "baseMapper", userAddressMapper);
    }

    @Test
    void addAddressShouldPromoteFirstAddressToDefault() {
        Long userId = 101L;
        UserAddress address = buildAddress(null, userId, 0);
        address.setIsDefault(null);

        when(userAddressMapper.selectDefaultByUserId(userId)).thenReturn(null);
        when(userAddressMapper.insert(any(UserAddress.class))).thenReturn(1);

        Result<Void> result = userAddressService.addAddress(userId, address);

        Assertions.assertEquals(200, result.getCode());

        ArgumentCaptor<UserAddress> captor = ArgumentCaptor.forClass(UserAddress.class);
        verify(userAddressMapper).insert(captor.capture());
        UserAddress savedAddress = captor.getValue();
        Assertions.assertEquals(userId, savedAddress.getUserId());
        Assertions.assertEquals(1, savedAddress.getIsDefault());
        Assertions.assertEquals(0, savedAddress.getIsDeleted());
        Assertions.assertNotNull(savedAddress.getCreateTime());
        Assertions.assertNotNull(savedAddress.getUpdateTime());
        verify(userAddressMapper).clearDefaultByUserId(userId);
    }

    @Test
    void updateAddressShouldPromoteFallbackWhenNoDefaultRemains() {
        Long userId = 102L;
        UserAddress input = buildAddress(201L, userId, 0);
        UserAddress existing = buildAddress(201L, userId, 0);
        UserAddress fallback = buildAddress(202L, userId, 0);

        when(userAddressMapper.selectByIdAndUserId(201L, userId)).thenReturn(existing);
        when(userAddressMapper.updateById(any(UserAddress.class))).thenReturn(1);
        when(userAddressMapper.selectDefaultByUserId(userId)).thenReturn(null);
        when(userAddressMapper.selectFirstByUserId(userId)).thenReturn(fallback);

        Result<Void> result = userAddressService.updateAddress(userId, input);

        Assertions.assertEquals(200, result.getCode());

        ArgumentCaptor<UserAddress> captor = ArgumentCaptor.forClass(UserAddress.class);
        verify(userAddressMapper, times(2)).updateById(captor.capture());
        List<UserAddress> updates = captor.getAllValues();
        Assertions.assertEquals(201L, updates.get(0).getId());
        Assertions.assertEquals(userId, updates.get(0).getUserId());
        Assertions.assertNotNull(updates.get(0).getUpdateTime());
        Assertions.assertEquals(202L, updates.get(1).getId());
        Assertions.assertEquals(1, updates.get(1).getIsDefault());
        Assertions.assertNotNull(updates.get(1).getUpdateTime());
    }

    @Test
    void deleteAddressShouldPromoteNextAddressWhenDeletingDefault() {
        Long userId = 103L;
        Long addressId = 301L;
        UserAddress existing = buildAddress(addressId, userId, 1);
        UserAddress nextAddress = buildAddress(302L, userId, 0);

        when(userAddressMapper.selectByIdAndUserId(addressId, userId)).thenReturn(existing);
        when(userAddressMapper.updateById(any(UserAddress.class))).thenReturn(1);
        when(userAddressMapper.selectFirstByUserId(userId)).thenReturn(nextAddress);

        Result<Void> result = userAddressService.deleteAddress(userId, addressId);

        Assertions.assertEquals(200, result.getCode());
        verify(userAddressMapper).clearDefaultByUserId(userId);

        ArgumentCaptor<UserAddress> captor = ArgumentCaptor.forClass(UserAddress.class);
        verify(userAddressMapper, times(2)).updateById(captor.capture());
        List<UserAddress> updates = captor.getAllValues();
        Assertions.assertEquals(addressId, updates.get(0).getId());
        Assertions.assertEquals(1, updates.get(0).getIsDeleted());
        Assertions.assertEquals(302L, updates.get(1).getId());
        Assertions.assertEquals(1, updates.get(1).getIsDefault());
    }

    @Test
    void setDefaultAddressShouldClearOthersAndPersistDefaultFlag() {
        Long userId = 104L;
        Long addressId = 401L;
        UserAddress existing = buildAddress(addressId, userId, 0);

        when(userAddressMapper.selectByIdAndUserId(addressId, userId)).thenReturn(existing);
        when(userAddressMapper.updateById(any(UserAddress.class))).thenReturn(1);

        Result<Void> result = userAddressService.setDefaultAddress(userId, addressId);

        Assertions.assertEquals(200, result.getCode());
        verify(userAddressMapper).clearDefaultByUserId(userId);

        ArgumentCaptor<UserAddress> captor = ArgumentCaptor.forClass(UserAddress.class);
        verify(userAddressMapper).updateById(captor.capture());
        UserAddress updatedAddress = captor.getValue();
        Assertions.assertEquals(addressId, updatedAddress.getId());
        Assertions.assertEquals(1, updatedAddress.getIsDefault());
        Assertions.assertNotNull(updatedAddress.getUpdateTime());
    }

    @Test
    void getAddressDetailShouldThrowWhenAddressIsMissing() {
        when(userAddressMapper.selectByIdAndUserId(501L, 105L)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> userAddressService.getAddressDetail(105L, 501L));
    }

    @Test
    void listUserAddressesShouldReturnMapperData() {
        Long userId = 106L;
        UserAddress address = buildAddress(601L, userId, 1);
        when(userAddressMapper.selectByUserId(userId)).thenReturn(List.of(address));

        Result<List<UserAddress>> result = userAddressService.listUserAddresses(userId);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals(1, result.getData().size());
        Assertions.assertEquals(601L, result.getData().get(0).getId());
    }

    private UserAddress buildAddress(Long id, Long userId, Integer isDefault) {
        UserAddress address = new UserAddress();
        address.setId(id);
        address.setUserId(userId);
        address.setIsDefault(isDefault);
        address.setContactName("Tester");
        address.setContactPhone("13800000000");
        address.setProvince("Shanghai");
        address.setCity("Shanghai");
        address.setDistrict("Pudong");
        address.setDetailAddress("Road 1");
        return address;
    }
}
