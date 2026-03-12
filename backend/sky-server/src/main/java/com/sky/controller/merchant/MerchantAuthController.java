package com.sky.controller.merchant;

import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.MerchantUpdateDTO;
import com.sky.dto.UserLoginDTO;
import com.sky.exception.BaseException;
import com.sky.exception.RateLimitException;
import com.sky.result.Result;
import com.sky.service.BackofficeAuthService;
import com.sky.vo.UserLoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 商家端鉴权接口
 */
@RestController
@RequestMapping("/merchant")
@Tag(name = "商家端鉴权接口")
public class MerchantAuthController {

    @Autowired
    private BackofficeAuthService backofficeAuthService;

    @PostMapping("/login")
    @Operation(summary = "商家端登录")
    public Result<UserLoginVO> login(@RequestBody @Validated UserLoginDTO userLoginDTO) {
        try {
            return Result.success(backofficeAuthService.merchantLogin(userLoginDTO));
        } catch (RateLimitException ex) {
            throw ex;
        } catch (BaseException ex) {
            return Result.error(MessageConstant.LOGIN_FAILED);
        }
    }

    @GetMapping("/info")
    @Operation(summary = "获取商家端当前用户信息")
    public Result<Map<String, Object>> getMerchantInfo() {
        Long merchantId = BaseContext.getCurrentId();
        return Result.success(backofficeAuthService.getMerchantInfo(merchantId));
    }

    @PutMapping("/info")
    @Operation(summary = "更新商家端当前用户信息")
    public Result<Void> updateMerchantInfo(@RequestBody MerchantUpdateDTO merchantUpdateDTO) {
        Long merchantId = BaseContext.getCurrentId();
        backofficeAuthService.updateMerchantInfo(merchantId, merchantUpdateDTO);
        return Result.success();
    }
}
