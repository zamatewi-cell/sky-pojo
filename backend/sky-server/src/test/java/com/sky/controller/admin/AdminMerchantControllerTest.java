package com.sky.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sky.constant.MessageConstant;
import com.sky.dto.AdminMerchantDTO;
import com.sky.entity.Merchant;
import com.sky.handler.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminMerchantControllerTest {

    private final com.sky.mapper.MerchantMapper merchantMapper = Mockito.mock(com.sky.mapper.MerchantMapper.class);

    private AdminMerchantController controller;
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        controller = new AdminMerchantController();
        ReflectionTestUtils.setField(controller, "merchantMapper", merchantMapper);

        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        objectMapper = new ObjectMapper();

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void listShouldReturnPagedMerchants() throws Exception {
        Page<Merchant> pageData = new Page<>(2, 1);
        pageData.setRecords(List.of(merchant(4101L, "Sky Demo Kitchen", 1, 0)));
        pageData.setTotal(3L);
        when(merchantMapper.selectPage(any(Page.class), any())).thenReturn(pageData);

        mockMvc.perform(get("/admin/merchant/list")
                        .param("keyword", "Sky")
                        .param("page", "2")
                        .param("pageSize", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(3))
                .andExpect(jsonPath("$.data.page").value(2))
                .andExpect(jsonPath("$.data.pageSize").value(1))
                .andExpect(jsonPath("$.data.list[0].id").value(4101))
                .andExpect(jsonPath("$.data.list[0].name").value("Sky Demo Kitchen"));

        ArgumentCaptor<Page<Merchant>> pageCaptor = ArgumentCaptor.forClass(Page.class);
        verify(merchantMapper).selectPage(pageCaptor.capture(), any());
        assertThat(pageCaptor.getValue().getCurrent()).isEqualTo(2L);
        assertThat(pageCaptor.getValue().getSize()).isEqualTo(1L);
    }

    @Test
    void listShouldClampPagingAndIgnoreBlankKeyword() {
        Page<Merchant> pageData = new Page<>(1, 100);
        pageData.setRecords(List.of(merchant(4199L, "Clamp Merchant", 1, 0)));
        pageData.setTotal(1L);
        when(merchantMapper.selectPage(any(Page.class), any())).thenReturn(pageData);

        var result = controller.list("   ", 0L, 500L);

        assertThat(result.getData().getPage()).isEqualTo(1L);
        assertThat(result.getData().getPageSize()).isEqualTo(100L);

        ArgumentCaptor<Page<Merchant>> pageCaptor = ArgumentCaptor.forClass(Page.class);
        verify(merchantMapper).selectPage(pageCaptor.capture(), any());
        assertThat(pageCaptor.getValue().getCurrent()).isEqualTo(1L);
        assertThat(pageCaptor.getValue().getSize()).isEqualTo(100L);
    }

    @Test
    void listShouldUseFallbackPagingWhenInputsAreNull() {
        Page<Merchant> pageData = new Page<>(1, 10);
        pageData.setRecords(List.of(merchant(4200L, "Null Paging Merchant", 1, 0)));
        pageData.setTotal(1L);
        when(merchantMapper.selectPage(any(Page.class), any())).thenReturn(pageData);

        var result = controller.list("Sky", null, null);

        assertThat(result.getData().getPage()).isEqualTo(1L);
        assertThat(result.getData().getPageSize()).isEqualTo(10L);

        ArgumentCaptor<Page<Merchant>> pageCaptor = ArgumentCaptor.forClass(Page.class);
        verify(merchantMapper).selectPage(pageCaptor.capture(), any());
        assertThat(pageCaptor.getValue().getCurrent()).isEqualTo(1L);
        assertThat(pageCaptor.getValue().getSize()).isEqualTo(10L);
    }

    @Test
    void listShouldUseMinimumPageSizeWhenValueIsBelowOne() {
        Page<Merchant> pageData = new Page<>(3, 10);
        pageData.setRecords(List.of(merchant(4202L, "Small PageSize Merchant", 1, 0)));
        pageData.setTotal(1L);
        when(merchantMapper.selectPage(any(Page.class), any())).thenReturn(pageData);

        var result = controller.list("Sky", 3L, 0L);

        assertThat(result.getData().getPage()).isEqualTo(3L);
        assertThat(result.getData().getPageSize()).isEqualTo(10L);

        ArgumentCaptor<Page<Merchant>> pageCaptor = ArgumentCaptor.forClass(Page.class);
        verify(merchantMapper).selectPage(pageCaptor.capture(), any());
        assertThat(pageCaptor.getValue().getCurrent()).isEqualTo(3L);
        assertThat(pageCaptor.getValue().getSize()).isEqualTo(10L);
    }

    @Test
    void listShouldUseDefaultPagingValues() throws Exception {
        Page<Merchant> pageData = new Page<>(1, 10);
        pageData.setRecords(List.of(merchant(4201L, "Demo Merchant", 1, 0)));
        pageData.setTotal(1L);
        when(merchantMapper.selectPage(any(Page.class), any())).thenReturn(pageData);

        mockMvc.perform(get("/admin/merchant/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.pageSize").value(10));
    }

    @Test
    void getByIdShouldReturnMerchant() throws Exception {
        when(merchantMapper.selectById(4301L)).thenReturn(merchant(4301L, "Demo Merchant", 1, 0));

        mockMvc.perform(get("/admin/merchant/4301"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(4301))
                .andExpect(jsonPath("$.data.name").value("Demo Merchant"));
    }

    @Test
    void getByIdShouldReturnBusinessErrorWhenDeleted() throws Exception {
        when(merchantMapper.selectById(4303L)).thenReturn(merchant(4303L, "Deleted Merchant", 1, 1));

        mockMvc.perform(get("/admin/merchant/4303"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value(MessageConstant.MERCHANT_NOT_FOUND));
    }

    @Test
    void getByIdShouldReturnBusinessErrorWhenMissing() throws Exception {
        when(merchantMapper.selectById(4302L)).thenReturn(null);

        mockMvc.perform(get("/admin/merchant/4302"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value(MessageConstant.MERCHANT_NOT_FOUND));
    }

    @Test
    void addShouldPopulateDefaults() throws Exception {
        AdminMerchantDTO dto = merchantDto(null, "  New Merchant  ", "13800000001", "  Demo Road  ", null, "  Fresh  ");

        mockMvc.perform(post("/admin/merchant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        ArgumentCaptor<Merchant> merchantCaptor = ArgumentCaptor.forClass(Merchant.class);
        verify(merchantMapper).insert(merchantCaptor.capture());
        Merchant inserted = merchantCaptor.getValue();
        assertThat(inserted.getName()).isEqualTo("New Merchant");
        assertThat(inserted.getPhone()).isEqualTo("13800000001");
        assertThat(inserted.getAddress()).isEqualTo("Demo Road");
        assertThat(inserted.getDescription()).isEqualTo("Fresh");
        assertThat(inserted.getProvince()).isEmpty();
        assertThat(inserted.getCity()).isEmpty();
        assertThat(inserted.getDistrict()).isEmpty();
        assertThat(inserted.getStatus()).isEqualTo(1);
        assertThat(inserted.getIsDeleted()).isEqualTo(0);
    }

    @Test
    void updateShouldReplaceLogoWhenProvided() throws Exception {
        Merchant existing = merchant(4402L, "Demo Merchant", 1, 0);
        existing.setLogo("https://example.test/old-logo.png");
        when(merchantMapper.selectById(4402L)).thenReturn(existing);

        AdminMerchantDTO dto = merchantDto(4402L, "Updated Merchant", "13900000002", "New Road 2", " https://example.test/new-logo.png ", "  Next  ");

        mockMvc.perform(put("/admin/merchant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        ArgumentCaptor<Merchant> merchantCaptor = ArgumentCaptor.forClass(Merchant.class);
        verify(merchantMapper).updateById(merchantCaptor.capture());
        Merchant updated = merchantCaptor.getValue();
        assertThat(updated.getLogo()).isEqualTo("https://example.test/new-logo.png");
        assertThat(updated.getDescription()).isEqualTo("Next");
    }

    @Test
    void updateShouldPreserveExistingLogoWhenNotProvided() throws Exception {
        Merchant existing = merchant(4401L, "Demo Merchant", 1, 0);
        existing.setLogo("https://example.test/logo.png");
        existing.setDescription("before");
        when(merchantMapper.selectById(4401L)).thenReturn(existing);

        AdminMerchantDTO dto = merchantDto(4401L, "Updated Merchant", "13900000001", "New Road", null, "");

        mockMvc.perform(put("/admin/merchant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        ArgumentCaptor<Merchant> merchantCaptor = ArgumentCaptor.forClass(Merchant.class);
        verify(merchantMapper).updateById(merchantCaptor.capture());
        Merchant updated = merchantCaptor.getValue();
        assertThat(updated.getId()).isEqualTo(4401L);
        assertThat(updated.getName()).isEqualTo("Updated Merchant");
        assertThat(updated.getPhone()).isEqualTo("13900000001");
        assertThat(updated.getAddress()).isEqualTo("New Road");
        assertThat(updated.getLogo()).isEqualTo("https://example.test/logo.png");
        assertThat(updated.getDescription()).isNull();
    }

    @Test
    void deleteShouldSoftDeleteMerchant() throws Exception {
        when(merchantMapper.selectById(4501L)).thenReturn(merchant(4501L, "Demo Merchant", 1, 0));

        mockMvc.perform(delete("/admin/merchant/4501"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        ArgumentCaptor<Merchant> merchantCaptor = ArgumentCaptor.forClass(Merchant.class);
        verify(merchantMapper).updateById(merchantCaptor.capture());
        assertThat(merchantCaptor.getValue().getIsDeleted()).isEqualTo(1);
    }

    @Test
    void updateStatusShouldChangeMerchantStatus() throws Exception {
        when(merchantMapper.selectById(4601L)).thenReturn(merchant(4601L, "Demo Merchant", 1, 0));

        mockMvc.perform(put("/admin/merchant/status/4601").param("status", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        ArgumentCaptor<Merchant> merchantCaptor = ArgumentCaptor.forClass(Merchant.class);
        verify(merchantMapper).updateById(merchantCaptor.capture());
        assertThat(merchantCaptor.getValue().getStatus()).isEqualTo(0);
    }

    @Test
    void normalizeRequiredShouldReturnNullForNullInput() {
        assertThat((String) ReflectionTestUtils.invokeMethod(controller, "normalizeRequired", new Object[]{null})).isNull();
    }

    private AdminMerchantDTO merchantDto(Long id, String name, String phone, String address, String logo, String description) {
        AdminMerchantDTO dto = new AdminMerchantDTO();
        dto.setId(id);
        dto.setName(name);
        dto.setPhone(phone);
        dto.setAddress(address);
        dto.setLogo(logo);
        dto.setDescription(description);
        return dto;
    }

    private Merchant merchant(Long id, String name, Integer status, Integer isDeleted) {
        Merchant merchant = new Merchant();
        merchant.setId(id);
        merchant.setName(name);
        merchant.setPhone("13800000000");
        merchant.setAddress("Demo Address");
        merchant.setStatus(status);
        merchant.setIsDeleted(isDeleted);
        return merchant;
    }
}
