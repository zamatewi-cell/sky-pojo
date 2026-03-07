package com.sky.controller.admin;

import com.sky.dto.UserLoginDTO;
import com.sky.result.Result;
import com.sky.service.BackofficeAuthService;
import com.sky.vo.UserLoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 管理端鉴权
 */
@RestController
@RequestMapping("/admin")
@Tag(name = "管理端鉴权接口")
public class AdminAuthController {

    @Autowired
    private BackofficeAuthService backofficeAuthService;

    @PostMapping("/login")
    @Operation(summary = "管理端登录")
    public Result<UserLoginVO> login(@RequestBody @Validated UserLoginDTO userLoginDTO) {
        return Result.success(backofficeAuthService.adminLogin(userLoginDTO));
    }

    @GetMapping("/info")
    @Operation(summary = "获取管理端当前用户信息")
    public Result<Map<String, Object>> getAdminInfo() {
        return Result.success(backofficeAuthService.getAdminInfo());
    }
}
