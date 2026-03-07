package com.sky.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sky.constant.MessageConstant;
import com.sky.dto.AdminMerchantDTO;
import com.sky.entity.Merchant;
import com.sky.exception.BaseException;
import com.sky.mapper.MerchantMapper;
import com.sky.result.Result;
import com.sky.vo.PageResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/merchant")
@Tag(name = "Admin Merchant API")
public class AdminMerchantController {

    @Autowired
    private MerchantMapper merchantMapper;

    @GetMapping("/list")
    @Operation(summary = "List merchants")
    public Result<PageResultVO<Merchant>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long pageSize
    ) {
        long safePage = page == null || page < 1 ? 1 : page;
        long safePageSize = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);

        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<Merchant>()
                .and(query -> query.isNull(Merchant::getIsDeleted).or().eq(Merchant::getIsDeleted, 0))
                .orderByDesc(Merchant::getId);

        if (StringUtils.hasText(keyword)) {
            String normalizedKeyword = keyword.trim();
            wrapper.and(query -> query.like(Merchant::getName, normalizedKeyword)
                    .or()
                    .like(Merchant::getPhone, normalizedKeyword)
                    .or()
                    .like(Merchant::getAddress, normalizedKeyword));
        }

        Page<Merchant> merchantPage = merchantMapper.selectPage(new Page<>(safePage, safePageSize), wrapper);
        return Result.success(new PageResultVO<>(
                merchantPage.getRecords(),
                merchantPage.getTotal(),
                safePage,
                safePageSize
        ));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get merchant detail")
    public Result<Merchant> getById(@PathVariable Long id) {
        return Result.success(requireMerchant(id));
    }

    @PostMapping
    @Operation(summary = "Create merchant")
    public Result<Void> add(@RequestBody @Validated AdminMerchantDTO merchantDTO) {
        Merchant merchant = new Merchant();
        merchant.setName(normalizeRequired(merchantDTO.getName()));
        merchant.setPhone(normalizeRequired(merchantDTO.getPhone()));
        merchant.setAddress(normalizeRequired(merchantDTO.getAddress()));
        merchant.setLogo(normalizeNullable(merchantDTO.getLogo()));
        merchant.setDescription(normalizeNullable(merchantDTO.getDescription()));
        merchant.setProvince("");
        merchant.setCity("");
        merchant.setDistrict("");
        merchant.setStatus(1);
        merchant.setIsDeleted(0);
        merchantMapper.insert(merchant);
        return Result.success();
    }

    @PutMapping
    @Operation(summary = "Update merchant")
    public Result<Void> update(@RequestBody @Validated AdminMerchantDTO merchantDTO) {
        Merchant merchant = requireMerchant(merchantDTO.getId());
        merchant.setName(normalizeRequired(merchantDTO.getName()));
        merchant.setPhone(normalizeRequired(merchantDTO.getPhone()));
        merchant.setAddress(normalizeRequired(merchantDTO.getAddress()));
        if (merchantDTO.getLogo() != null) {
            merchant.setLogo(normalizeNullable(merchantDTO.getLogo()));
        }
        merchant.setDescription(normalizeNullable(merchantDTO.getDescription()));
        merchantMapper.updateById(merchant);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete merchant")
    public Result<Void> delete(@PathVariable Long id) {
        Merchant merchant = requireMerchant(id);
        merchant.setIsDeleted(1);
        merchantMapper.updateById(merchant);
        return Result.success();
    }

    @PutMapping("/status/{id}")
    @Operation(summary = "Update merchant status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Merchant merchant = requireMerchant(id);
        merchant.setStatus(status);
        merchantMapper.updateById(merchant);
        return Result.success();
    }

    private Merchant requireMerchant(Long id) {
        Merchant merchant = merchantMapper.selectById(id);
        if (merchant == null || Integer.valueOf(1).equals(merchant.getIsDeleted())) {
            throw new BaseException(MessageConstant.MERCHANT_NOT_FOUND);
        }
        return merchant;
    }

    private String normalizeRequired(String value) {
        return value == null ? null : value.trim();
    }

    private String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }
        String normalizedValue = value.trim();
        return normalizedValue.isEmpty() ? null : normalizedValue;
    }
}
