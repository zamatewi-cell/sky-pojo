package com.sky.controller.user;

import com.sky.dto.ReviewDTO;
import com.sky.result.Result;
import com.sky.service.ReviewService;
import com.sky.vo.ReviewVO;
import com.sky.context.BaseContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user/review")
@Tag(name = "评价接口")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @PostMapping
    @Operation(summary = "提交评价")
    public Result<Void> submitReview(@RequestBody @Validated ReviewDTO reviewDTO) {
        Long userId = BaseContext.getCurrentId();
        return reviewService.submitReview(userId, reviewDTO);
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "查询订单评价")
    public Result<ReviewVO> getReviewByOrder(@PathVariable Long orderId) {
        return reviewService.getReviewByOrderId(orderId);
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "查询商品评价列表")
    public Result<List<ReviewVO>> listByProduct(@PathVariable Long productId) {
        return reviewService.listByProductId(productId);
    }

    @GetMapping("/my")
    @Operation(summary = "查询我的评价")
    public Result<List<ReviewVO>> listMyReviews() {
        Long userId = BaseContext.getCurrentId();
        return reviewService.listUserReviews(userId);
    }
}
