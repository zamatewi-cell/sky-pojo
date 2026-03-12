package com.sky.controller.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sky.context.BaseContext;
import com.sky.entity.UserAddress;
import com.sky.exception.BaseException;
import com.sky.handler.GlobalExceptionHandler;
import com.sky.result.Result;
import com.sky.service.UserAddressService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AddressControllerTest {

    private final UserAddressService userAddressService = Mockito.mock(UserAddressService.class);

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        AddressController controller = new AddressController();
        ReflectionTestUtils.setField(controller, "userAddressService", userAddressService);

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @AfterEach
    void tearDown() {
        BaseContext.removeCurrentId();
    }

    @Test
    void addShouldDelegateWithCurrentUserId() throws Exception {
        BaseContext.setCurrentId(201L);
        when(userAddressService.addAddress(eq(201L), any(UserAddress.class))).thenReturn(Result.success());

        mockMvc.perform(post("/user/address")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(address(1L, "Home"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(userAddressService).addAddress(eq(201L), any(UserAddress.class));
    }

    @Test
    void updateShouldDelegateWithCurrentUserId() throws Exception {
        BaseContext.setCurrentId(202L);
        when(userAddressService.updateAddress(eq(202L), any(UserAddress.class))).thenReturn(Result.success());

        mockMvc.perform(put("/user/address")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(address(2L, "Office"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(userAddressService).updateAddress(eq(202L), any(UserAddress.class));
    }

    @Test
    void deleteShouldDelegateWithCurrentUserId() throws Exception {
        BaseContext.setCurrentId(203L);
        when(userAddressService.deleteAddress(203L, 3003L)).thenReturn(Result.success());

        mockMvc.perform(delete("/user/address/3003"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(userAddressService).deleteAddress(203L, 3003L);
    }

    @Test
    void listShouldReturnAddressCollection() throws Exception {
        BaseContext.setCurrentId(204L);
        when(userAddressService.listUserAddresses(204L)).thenReturn(Result.success(List.of(address(4L, "Home"), address(5L, "Office"))));

        mockMvc.perform(get("/user/address/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(4))
                .andExpect(jsonPath("$.data[1].label").value("Office"));

        verify(userAddressService).listUserAddresses(204L);
    }

    @Test
    void getDefaultShouldReturnDefaultAddress() throws Exception {
        BaseContext.setCurrentId(205L);
        when(userAddressService.getDefaultAddress(205L)).thenReturn(Result.success(address(6L, "Default")));

        mockMvc.perform(get("/user/address/default"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(6))
                .andExpect(jsonPath("$.data.label").value("Default"));
    }

    @Test
    void setDefaultShouldDelegateWithCurrentUserId() throws Exception {
        BaseContext.setCurrentId(206L);
        when(userAddressService.setDefaultAddress(206L, 3006L)).thenReturn(Result.success());

        mockMvc.perform(put("/user/address/default/3006"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(userAddressService).setDefaultAddress(206L, 3006L);
    }

    @Test
    void getByIdShouldReturnAddressDetail() throws Exception {
        BaseContext.setCurrentId(207L);
        when(userAddressService.getAddressDetail(207L, 3007L)).thenReturn(Result.success(address(7L, "Detail")));

        mockMvc.perform(get("/user/address/3007"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(7))
                .andExpect(jsonPath("$.data.label").value("Detail"));

        verify(userAddressService).getAddressDetail(207L, 3007L);
    }

    @Test
    void getByIdShouldMapBusinessExceptionThroughAdvice() throws Exception {
        BaseContext.setCurrentId(208L);
        when(userAddressService.getAddressDetail(208L, 3008L)).thenThrow(new BaseException("address missing"));

        mockMvc.perform(get("/user/address/3008"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("address missing"))
                .andExpect(jsonPath("$.msg").value("address missing"));

        verify(userAddressService).getAddressDetail(208L, 3008L);
    }

    @Test
    void getByIdShouldReturnBadRequestForInvalidAddressId() throws Exception {
        BaseContext.setCurrentId(208L);

        mockMvc.perform(get("/user/address/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("addressId格式不正确"));
    }

    private UserAddress address(Long id, String label) {
        UserAddress address = new UserAddress();
        address.setId(id);
        address.setContactName("Address Tester");
        address.setContactPhone("13800000004");
        address.setProvince("Shanghai");
        address.setCity("Shanghai");
        address.setDistrict("Pudong");
        address.setDetailAddress("Road 5");
        address.setLongitude(new BigDecimal("121.50"));
        address.setLatitude(new BigDecimal("31.23"));
        address.setLabel(label);
        address.setIsDefault(1);
        return address;
    }
}
