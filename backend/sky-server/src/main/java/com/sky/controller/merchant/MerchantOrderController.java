package com.sky.controller.merchant;

import com.sky.context.BaseContext;
import com.sky.result.Result;
import com.sky.service.BackofficeOrderService;
import com.sky.vo.BackofficeOrderDetailVO;
import com.sky.vo.BackofficeOrderListVO;
import com.sky.vo.PageResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商家端订单接口
 */
@RestController
@RequestMapping("/merchant/order")
@Tag(name = "商家端订单接口")
public class MerchantOrderController {

    @Autowired
    private BackofficeOrderService backofficeOrderService;

    @GetMapping("/list")
    @Operation(summary = "商家端查询订单列表")
    public Result<PageResultVO<BackofficeOrderListVO>> list(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long pageSize
    ) {
        Long merchantId = BaseContext.getCurrentId();
        return Result.success(backofficeOrderService.listMerchantOrders(merchantId, status, keyword, page, pageSize));
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "商家端查询订单详情")
    public Result<BackofficeOrderDetailVO> detail(@PathVariable Long orderId) {
        Long merchantId = BaseContext.getCurrentId();
        return Result.success(backofficeOrderService.getMerchantOrderDetail(merchantId, orderId));
    }

    @PutMapping("/delivery/{orderId}")
    @Operation(summary = "商家接单并开始配送")
    public Result<Void> startDelivery(@PathVariable Long orderId) {
        Long merchantId = BaseContext.getCurrentId();
        backofficeOrderService.startDelivery(merchantId, orderId);
        return Result.success();
    }

    @PutMapping("/complete/{orderId}")
    @Operation(summary = "商家完成配送")
    public Result<Void> complete(@PathVariable Long orderId) {
        Long merchantId = BaseContext.getCurrentId();
        backofficeOrderService.completeOrder(merchantId, orderId);
        return Result.success();
    }

    @PutMapping("/reject/{orderId}")
    @Operation(summary = "商家拒单")
    public Result<Void> reject(@PathVariable Long orderId, @RequestParam(required = false) String reason) {
        Long merchantId = BaseContext.getCurrentId();
        backofficeOrderService.rejectOrder(merchantId, orderId, reason);
        return Result.success();
    }
}
