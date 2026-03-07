package com.sky.controller.user;

import com.sky.dto.PasswordChangeDTO;
import com.sky.dto.UserUpdateDTO;
import com.sky.result.Result;
import com.sky.service.UserService;
import com.sky.vo.UserVO;
import com.sky.context.BaseContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user/center")
@Tag(name = "用户中心接口")
public class UserCenterController {

    @Autowired
    private UserService userService;

    @GetMapping("/info")
    @Operation(summary = "获取当前登录用户信息")
    public Result<UserVO> getCurrentUser() {
        Long userId = BaseContext.getCurrentId();
        return userService.getUserInfo(userId);
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户信息")
    public Result<Void> updateUserInfo(@RequestBody @Validated UserUpdateDTO userUpdateDTO) {
        Long userId = BaseContext.getCurrentId();
        return userService.updateUserInfo(userId, userUpdateDTO);
    }

    @PutMapping("/password")
    @Operation(summary = "修改密码")
    public Result<Void> changePassword(@RequestBody @Validated PasswordChangeDTO passwordChangeDTO) {
        Long userId = BaseContext.getCurrentId();
        return userService.changePassword(userId, passwordChangeDTO);
    }

    @PostMapping("/avatar")
    @Operation(summary = "上传头像")
    public Result<String> uploadAvatar(@RequestParam("file") String base64Image) {
        Long userId = BaseContext.getCurrentId();
        return userService.updateAvatar(userId, base64Image);
    }
}
