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
        UserAddress address = buildAddress(null, userId, null);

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
    void addAddressShouldKeepExplicitNonDefaultWhenDefaultAlreadyExists() {
        Long userId = 102L;
        UserAddress address = buildAddress(null, userId, 0);

        when(userAddressMapper.selectDefaultByUserId(userId)).thenReturn(buildAddress(900L, userId, 1));
        when(userAddressMapper.insert(any(UserAddress.class))).thenReturn(1);

        Result<Void> result = userAddressService.addAddress(userId, address);

        Assertions.assertEquals(200, result.getCode());

        ArgumentCaptor<UserAddress> captor = ArgumentCaptor.forClass(UserAddress.class);
        verify(userAddressMapper).insert(captor.capture());
        Assertions.assertEquals(0, captor.getValue().getIsDefault());
        verify(userAddressMapper, never()).clearDefaultByUserId(userId);
    }

    @Test
    void addAddressShouldClearExistingDefaultWhenExplicitDefaultRequested() {
        Long userId = 103L;
        UserAddress address = buildAddress(null, userId, 1);

        when(userAddressMapper.insert(any(UserAddress.class))).thenReturn(1);

        Result<Void> result = userAddressService.addAddress(userId, address);

        Assertions.assertEquals(200, result.getCode());

        ArgumentCaptor<UserAddress> captor = ArgumentCaptor.forClass(UserAddress.class);
        verify(userAddressMapper).insert(captor.capture());
        Assertions.assertEquals(1, captor.getValue().getIsDefault());
        verify(userAddressMapper).clearDefaultByUserId(userId);
        verify(userAddressMapper, never()).selectDefaultByUserId(userId);
    }

    @Test
    void updateAddressShouldThrowWhenIdMissing() {
        UserAddress address = buildAddress(null, 104L, 0);

        Assertions.assertThrows(BaseException.class, () -> userAddressService.updateAddress(104L, address));
        verify(userAddressMapper, never()).selectByIdAndUserId(any(), any());
    }

    @Test
    void updateAddressShouldThrowWhenAddressMissing() {
        Long userId = 105L;
        UserAddress address = buildAddress(201L, userId, 0);

        when(userAddressMapper.selectByIdAndUserId(201L, userId)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> userAddressService.updateAddress(userId, address));
        verify(userAddressMapper, never()).updateById(any(UserAddress.class));
    }

    @Test
    void updateAddressShouldPromoteCurrentAddressAndReturnWhenDefaultAlreadyExists() {
        Long userId = 106L;
        UserAddress input = buildAddress(202L, userId, 1);
        UserAddress existing = buildAddress(202L, userId, 0);

        when(userAddressMapper.selectByIdAndUserId(202L, userId)).thenReturn(existing);
        when(userAddressMapper.updateById(any(UserAddress.class))).thenReturn(1);
        when(userAddressMapper.selectDefaultByUserId(userId)).thenReturn(buildAddress(202L, userId, 1));

        Result<Void> result = userAddressService.updateAddress(userId, input);

        Assertions.assertEquals(200, result.getCode());
        verify(userAddressMapper).clearDefaultByUserId(userId);
        verify(userAddressMapper).selectDefaultByUserId(userId);
        verify(userAddressMapper, never()).selectFirstByUserId(userId);

        ArgumentCaptor<UserAddress> captor = ArgumentCaptor.forClass(UserAddress.class);
        verify(userAddressMapper).updateById(captor.capture());
        Assertions.assertEquals(202L, captor.getValue().getId());
        Assertions.assertEquals(1, captor.getValue().getIsDefault());
    }

    @Test
    void updateAddressShouldPromoteFallbackWhenNoDefaultRemains() {
        Long userId = 107L;
        UserAddress input = buildAddress(203L, userId, 0);
        UserAddress existing = buildAddress(203L, userId, 0);
        UserAddress fallback = buildAddress(204L, userId, 0);

        when(userAddressMapper.selectByIdAndUserId(203L, userId)).thenReturn(existing);
        when(userAddressMapper.updateById(any(UserAddress.class))).thenReturn(1);
        when(userAddressMapper.selectDefaultByUserId(userId)).thenReturn(null);
        when(userAddressMapper.selectFirstByUserId(userId)).thenReturn(fallback);

        Result<Void> result = userAddressService.updateAddress(userId, input);

        Assertions.assertEquals(200, result.getCode());

        ArgumentCaptor<UserAddress> captor = ArgumentCaptor.forClass(UserAddress.class);
        verify(userAddressMapper, times(2)).updateById(captor.capture());
        List<UserAddress> updates = captor.getAllValues();
        Assertions.assertEquals(203L, updates.get(0).getId());
        Assertions.assertEquals(userId, updates.get(0).getUserId());
        Assertions.assertNotNull(updates.get(0).getUpdateTime());
        Assertions.assertEquals(204L, updates.get(1).getId());
        Assertions.assertEquals(1, updates.get(1).getIsDefault());
    }

    @Test
    void updateAddressShouldReturnWhenNoDefaultAndNoFallbackExist() {
        Long userId = 108L;
        UserAddress input = buildAddress(205L, userId, 0);
        UserAddress existing = buildAddress(205L, userId, 0);

        when(userAddressMapper.selectByIdAndUserId(205L, userId)).thenReturn(existing);
        when(userAddressMapper.updateById(any(UserAddress.class))).thenReturn(1);
        when(userAddressMapper.selectDefaultByUserId(userId)).thenReturn(null);
        when(userAddressMapper.selectFirstByUserId(userId)).thenReturn(null);

        Result<Void> result = userAddressService.updateAddress(userId, input);

        Assertions.assertEquals(200, result.getCode());
        verify(userAddressMapper).updateById(any(UserAddress.class));
        verify(userAddressMapper).selectFirstByUserId(userId);
    }

    @Test
    void updateAddressShouldNotClearDefaultsWhenDefaultFlagIsNull() {
        Long userId = 109L;
        UserAddress input = buildAddress(206L, userId, null);
        UserAddress existing = buildAddress(206L, userId, 0);

        when(userAddressMapper.selectByIdAndUserId(206L, userId)).thenReturn(existing);
        when(userAddressMapper.updateById(any(UserAddress.class))).thenReturn(1);
        when(userAddressMapper.selectDefaultByUserId(userId)).thenReturn(buildAddress(207L, userId, 1));

        Result<Void> result = userAddressService.updateAddress(userId, input);

        Assertions.assertEquals(200, result.getCode());
        verify(userAddressMapper, never()).clearDefaultByUserId(userId);
    }

    @Test
    void deleteAddressShouldThrowWhenAddressMissing() {
        when(userAddressMapper.selectByIdAndUserId(301L, 110L)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> userAddressService.deleteAddress(110L, 301L));
        verify(userAddressMapper, never()).updateById(any(UserAddress.class));
    }

    @Test
    void deleteAddressShouldPromoteNextAddressWhenDeletingDefault() {
        Long userId = 111L;
        Long addressId = 302L;
        UserAddress existing = buildAddress(addressId, userId, 1);
        UserAddress nextAddress = buildAddress(303L, userId, 0);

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
        Assertions.assertEquals(303L, updates.get(1).getId());
        Assertions.assertEquals(1, updates.get(1).getIsDefault());
    }

    @Test
    void deleteAddressShouldClearDefaultWithoutPromotionWhenNoNextAddressExists() {
        Long userId = 112L;
        Long addressId = 304L;
        UserAddress existing = buildAddress(addressId, userId, 1);

        when(userAddressMapper.selectByIdAndUserId(addressId, userId)).thenReturn(existing);
        when(userAddressMapper.updateById(any(UserAddress.class))).thenReturn(1);
        when(userAddressMapper.selectFirstByUserId(userId)).thenReturn(null);

        Result<Void> result = userAddressService.deleteAddress(userId, addressId);

        Assertions.assertEquals(200, result.getCode());
        verify(userAddressMapper).clearDefaultByUserId(userId);
        verify(userAddressMapper).selectFirstByUserId(userId);
        verify(userAddressMapper).updateById(any(UserAddress.class));
    }

    @Test
    void deleteAddressShouldNotPromoteWhenDeletingNonDefaultAddress() {
        Long userId = 113L;
        Long addressId = 305L;
        UserAddress existing = buildAddress(addressId, userId, 0);

        when(userAddressMapper.selectByIdAndUserId(addressId, userId)).thenReturn(existing);
        when(userAddressMapper.updateById(any(UserAddress.class))).thenReturn(1);

        Result<Void> result = userAddressService.deleteAddress(userId, addressId);

        Assertions.assertEquals(200, result.getCode());
        verify(userAddressMapper, never()).clearDefaultByUserId(userId);
        verify(userAddressMapper, never()).selectFirstByUserId(userId);
        verify(userAddressMapper).updateById(any(UserAddress.class));
    }

    @Test
    void deleteAddressShouldTreatNullDefaultFlagAsNonDefault() {
        Long userId = 114L;
        Long addressId = 306L;
        UserAddress existing = buildAddress(addressId, userId, null);

        when(userAddressMapper.selectByIdAndUserId(addressId, userId)).thenReturn(existing);
        when(userAddressMapper.updateById(any(UserAddress.class))).thenReturn(1);

        Result<Void> result = userAddressService.deleteAddress(userId, addressId);

        Assertions.assertEquals(200, result.getCode());
        verify(userAddressMapper, never()).clearDefaultByUserId(userId);
        verify(userAddressMapper, never()).selectFirstByUserId(userId);
    }

    @Test
    void listUserAddressesShouldReturnMapperData() {
        Long userId = 115L;
        UserAddress address = buildAddress(401L, userId, 1);
        when(userAddressMapper.selectByUserId(userId)).thenReturn(List.of(address));

        Result<List<UserAddress>> result = userAddressService.listUserAddresses(userId);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals(1, result.getData().size());
        Assertions.assertEquals(401L, result.getData().get(0).getId());
    }

    @Test
    void getDefaultAddressShouldReturnMapperData() {
        Long userId = 116L;
        UserAddress address = buildAddress(402L, userId, 1);
        when(userAddressMapper.selectDefaultByUserId(userId)).thenReturn(address);

        Result<UserAddress> result = userAddressService.getDefaultAddress(userId);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(402L, result.getData().getId());
    }

    @Test
    void setDefaultAddressShouldThrowWhenAddressMissing() {
        when(userAddressMapper.selectByIdAndUserId(403L, 117L)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> userAddressService.setDefaultAddress(117L, 403L));
        verify(userAddressMapper, never()).clearDefaultByUserId(117L);
    }

    @Test
    void setDefaultAddressShouldClearOthersAndPersistDefaultFlag() {
        Long userId = 118L;
        Long addressId = 404L;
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
        when(userAddressMapper.selectByIdAndUserId(405L, 119L)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> userAddressService.getAddressDetail(119L, 405L));
    }

    @Test
    void getAddressDetailShouldReturnAddressWhenFound() {
        Long userId = 120L;
        UserAddress address = buildAddress(406L, userId, 1);
        when(userAddressMapper.selectByIdAndUserId(406L, userId)).thenReturn(address);

        Result<UserAddress> result = userAddressService.getAddressDetail(userId, 406L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertEquals(406L, result.getData().getId());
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
