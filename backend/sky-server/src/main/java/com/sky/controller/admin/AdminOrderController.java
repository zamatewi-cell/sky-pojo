package com.sky.controller.admin;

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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端订单接口
 */
@RestController
@RequestMapping("/admin/order")
@Tag(name = "管理端订单接口")
public class AdminOrderController {

    @Autowired
    private BackofficeOrderService backofficeOrderService;

    @GetMapping("/list")
    @Operation(summary = "管理端查询订单列表")
    public Result<PageResultVO<BackofficeOrderListVO>> list(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long pageSize
    ) {
        return Result.success(backofficeOrderService.listAdminOrders(status, keyword, page, pageSize));
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "管理端查询订单详情")
    public Result<BackofficeOrderDetailVO> detail(@PathVariable Long orderId) {
        return Result.success(backofficeOrderService.getAdminOrderDetail(orderId));
    }
}
