package com.sky.service;

import com.sky.dto.PasswordChangeDTO;
import com.sky.dto.UserLoginDTO;
import com.sky.dto.UserRegisterDTO;
import com.sky.dto.UserUpdateDTO;
import com.sky.result.Result;
import com.sky.vo.UserLoginVO;
import com.sky.vo.UserVO;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户注册
     */
    UserLoginVO register(UserRegisterDTO userRegisterDTO);

    /**
     * 用户登录
     */
    UserLoginVO login(UserLoginDTO userLoginDTO);

    /**
     * 获取用户信息
     */
    UserVO getUserInfo();

    /**
     * 更新用户信息
     */
    void updateUserInfo(UserVO userVO);

    /**
     * 根据ID获取用户信息
     */
    Result<UserVO> getUserInfo(Long userId);

    /**
     * 更新用户信息
     */
    Result<Void> updateUserInfo(Long userId, UserUpdateDTO userUpdateDTO);

    /**
     * 修改密码
     */
    Result<Void> changePassword(Long userId, PasswordChangeDTO passwordChangeDTO);

    /**
     * 更新头像
     */
    Result<String> updateAvatar(Long userId, String base64Image);
}
