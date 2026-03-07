package com.sky.service;

import com.sky.dto.MerchantUpdateDTO;
import com.sky.dto.UserLoginDTO;
import com.sky.vo.UserLoginVO;

import java.util.Map;

/**
 * 商家端/管理端鉴权服务
 */
public interface BackofficeAuthService {

    /**
     * 管理端登录
     */
    UserLoginVO adminLogin(UserLoginDTO userLoginDTO);

    /**
     * 管理端用户信息
     */
    Map<String, Object> getAdminInfo();

    /**
     * 商家端登录
     */
    UserLoginVO merchantLogin(UserLoginDTO userLoginDTO);

    /**
     * 商家端用户信息
     */
    Map<String, Object> getMerchantInfo(Long merchantId);

    /**
     * 更新商家信息
     */
    void updateMerchantInfo(Long merchantId, MerchantUpdateDTO merchantUpdateDTO);
}
