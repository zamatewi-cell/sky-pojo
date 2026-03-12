package com.sky.controller;

import com.sky.constant.MessageConstant;
import com.sky.dto.UserLoginDTO;
import com.sky.dto.UserRegisterDTO;
import com.sky.exception.BaseException;
import com.sky.exception.RateLimitException;
import com.sky.result.Result;
import com.sky.service.UserService;
import com.sky.vo.UserLoginVO;
import com.sky.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/user")
@Tag(name = "用户接口")
@Slf4j
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Result<UserLoginVO> register(@RequestBody UserRegisterDTO userRegisterDTO) {
        log.info("用户注册, username={}", userRegisterDTO == null ? null : userRegisterDTO.getUsername());
        try {
            UserLoginVO userLoginVO = userService.register(userRegisterDTO);
            return Result.success(userLoginVO);
        } catch (RateLimitException ex) {
            throw ex;
        } catch (DataIntegrityViolationException | BaseException ex) {
            return Result.error(MessageConstant.REGISTER_FAILED);
        }
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<UserLoginVO> login(@RequestBody UserLoginDTO userLoginDTO) {
        log.info("用户登录, username={}", userLoginDTO == null ? null : userLoginDTO.getUsername());
        try {
            UserLoginVO userLoginVO = userService.login(userLoginDTO);
            return Result.success(userLoginVO);
        } catch (RateLimitException ex) {
            throw ex;
        } catch (BaseException ex) {
            return Result.error(MessageConstant.LOGIN_FAILED);
        }
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/info")
    @Operation(summary = "获取用户信息")
    public Result<UserVO> getUserInfo() {
        log.info("获取用户信息");
        UserVO userVO = userService.getUserInfo();
        return Result.success(userVO);
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/update")
    @Operation(summary = "更新用户信息")
    public Result<String> updateUserInfo(@RequestBody UserVO userVO) {
        log.info("更新用户信息：{}", userVO);
        userService.updateUserInfo(userVO);
        return Result.success();
    }
}
