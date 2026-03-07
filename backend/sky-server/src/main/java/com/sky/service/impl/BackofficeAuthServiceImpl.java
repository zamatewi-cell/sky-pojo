package com.sky.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sky.constant.MessageConstant;
import com.sky.dto.MerchantUpdateDTO;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.Merchant;
import com.sky.exception.BaseException;
import com.sky.mapper.MerchantMapper;
import com.sky.service.BackofficeAuthService;
import com.sky.utils.JwtUtil;
import com.sky.vo.UserLoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 商家端/管理端鉴权实现
 */
@Service
public class BackofficeAuthServiceImpl implements BackofficeAuthService {

    @Autowired
    private MerchantMapper merchantMapper;

    @Value("${sky.auth.admin-username:admin}")
    private String adminUsername;

    @Value("${sky.auth.admin-password:admin123456}")
    private String adminPassword;

    @Value("${sky.auth.merchant-password:merchant123456}")
    private String merchantPassword;

    @Override
    public UserLoginVO adminLogin(UserLoginDTO userLoginDTO) {
        boolean usernameMatched = adminUsername.equals(userLoginDTO.getUsername());
        boolean passwordMatched = adminPassword.equals(userLoginDTO.getPassword());

        if (!usernameMatched || !passwordMatched) {
            throw new BaseException(MessageConstant.LOGIN_FAILED);
        }

        String token = JwtUtil.createToken(0L, adminUsername);
        return UserLoginVO.builder()
                .id(0L)
                .username(adminUsername)
                .nickname("系统管理员")
                .token(token)
                .level(0)
                .build();
    }

    @Override
    public Map<String, Object> getAdminInfo() {
        Map<String, Object> data = new HashMap<>();
        data.put("id", 0L);
        data.put("username", adminUsername);
        data.put("nickname", "系统管理员");
        data.put("role", "admin");
        return data;
    }

    @Override
    public UserLoginVO merchantLogin(UserLoginDTO userLoginDTO) {
        Merchant merchant = findMerchantByAccount(userLoginDTO.getUsername());
        if (merchant == null) {
            throw new BaseException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        if (merchant.getStatus() != null && merchant.getStatus() != 1) {
            throw new BaseException(MessageConstant.ACCOUNT_LOCKED);
        }

        if (!merchantPassword.equals(userLoginDTO.getPassword())) {
            throw new BaseException(MessageConstant.PASSWORD_ERROR);
        }

        String token = JwtUtil.createToken(merchant.getId(), "merchant:" + merchant.getId());
        return UserLoginVO.builder()
                .id(merchant.getId())
                .username(merchant.getName())
                .nickname(merchant.getName())
                .avatar(merchant.getLogo())
                .token(token)
                .level(0)
                .build();
    }

    @Override
    public Map<String, Object> getMerchantInfo(Long merchantId) {
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null || (merchant.getIsDeleted() != null && merchant.getIsDeleted() == 1)) {
            throw new BaseException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("id", merchant.getId());
        data.put("name", merchant.getName());
        data.put("phone", merchant.getPhone());
        data.put("address", merchant.getAddress());
        data.put("logo", merchant.getLogo());
        data.put("description", merchant.getDescription());
        data.put("businessHours", merchant.getBusinessHours());
        data.put("deliveryFee", merchant.getDeliveryFee());
        data.put("minDeliveryAmount", merchant.getMinDeliveryPrice());
        data.put("status", merchant.getStatus());
        data.put("role", "merchant");
        return data;
    }

    @Override
    public void updateMerchantInfo(Long merchantId, MerchantUpdateDTO merchantUpdateDTO) {
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null || (merchant.getIsDeleted() != null && merchant.getIsDeleted() == 1)) {
            throw new BaseException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        if (StringUtils.hasText(merchantUpdateDTO.getName())) {
            merchant.setName(merchantUpdateDTO.getName().trim());
        }
        if (StringUtils.hasText(merchantUpdateDTO.getPhone())) {
            merchant.setPhone(merchantUpdateDTO.getPhone().trim());
        }
        if (StringUtils.hasText(merchantUpdateDTO.getAddress())) {
            merchant.setAddress(merchantUpdateDTO.getAddress().trim());
        }
        if (StringUtils.hasText(merchantUpdateDTO.getDescription())) {
            merchant.setDescription(merchantUpdateDTO.getDescription().trim());
        }
        if (StringUtils.hasText(merchantUpdateDTO.getLogo())) {
            merchant.setLogo(merchantUpdateDTO.getLogo().trim());
        }

        if (merchantUpdateDTO.getDeliveryFee() != null) {
            merchant.setDeliveryFee(merchantUpdateDTO.getDeliveryFee());
        }
        if (merchantUpdateDTO.getMinDeliveryAmount() != null) {
            merchant.setMinDeliveryPrice(merchantUpdateDTO.getMinDeliveryAmount());
        }

        if (StringUtils.hasText(merchantUpdateDTO.getOpenTime()) || StringUtils.hasText(merchantUpdateDTO.getCloseTime())) {
            String openTime = merchantUpdateDTO.getOpenTime() == null ? "" : merchantUpdateDTO.getOpenTime().trim();
            String closeTime = merchantUpdateDTO.getCloseTime() == null ? "" : merchantUpdateDTO.getCloseTime().trim();
            merchant.setBusinessHours(openTime + "-" + closeTime);
        }

        merchantMapper.updateById(merchant);
    }

    private Merchant findMerchantByAccount(String account) {
        if (!StringUtils.hasText(account)) {
            return null;
        }

        Long numericMerchantId = parseLong(account);

        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getIsDeleted, 0)
                .and(query -> {
                    query.eq(Merchant::getName, account)
                            .or()
                            .eq(Merchant::getPhone, account);
                    if (numericMerchantId != null) {
                        query.or().eq(Merchant::getId, numericMerchantId);
                    }
                })
                .last("LIMIT 1");
        return merchantMapper.selectOne(wrapper);
    }

    private Long parseLong(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
