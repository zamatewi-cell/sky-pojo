package com.sky.service.impl;

import com.sky.constant.OrderConstant;
import com.sky.dto.ReviewDTO;
import com.sky.entity.Orders;
import com.sky.entity.Review;
import com.sky.exception.BaseException;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ReviewMapper;
import com.sky.result.Result;
import com.sky.vo.ReviewVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTest {

    @Mock
    private ReviewMapper reviewMapper;

    @Mock
    private OrderMapper orderMapper;

    private ReviewServiceImpl reviewService;

    @BeforeEach
    void setUp() {
        reviewService = new ReviewServiceImpl();
        ReflectionTestUtils.setField(reviewService, "baseMapper", reviewMapper);
        ReflectionTestUtils.setField(reviewService, "orderMapper", orderMapper);
    }

    @Test
    void submitReviewShouldPersistReviewWhenOrderIsCompleted() {
        Long userId = 101L;
        ReviewDTO reviewDTO = buildReviewDTO(501L, 601L, 701L);
        Orders order = buildOrder(501L, userId, OrderConstant.ORDER_STATUS_COMPLETED);

        when(orderMapper.selectById(501L)).thenReturn(order);
        when(reviewMapper.selectByOrderId(501L)).thenReturn(null);
        when(reviewMapper.insert(any(Review.class))).thenReturn(1);

        Result<Void> result = reviewService.submitReview(userId, reviewDTO);

        Assertions.assertEquals(200, result.getCode());

        ArgumentCaptor<Review> captor = ArgumentCaptor.forClass(Review.class);
        verify(reviewMapper).insert(captor.capture());
        Review savedReview = captor.getValue();
        Assertions.assertEquals(501L, savedReview.getOrderId());
        Assertions.assertEquals(userId, savedReview.getUserId());
        Assertions.assertEquals(601L, savedReview.getMerchantId());
        Assertions.assertEquals(701L, savedReview.getProductId());
        Assertions.assertEquals(5, savedReview.getRating());
        Assertions.assertEquals("Very good", savedReview.getContent());
        Assertions.assertEquals("a.png,b.png", savedReview.getImages());
        Assertions.assertNotNull(savedReview.getCreateTime());
    }

    @Test
    void submitReviewShouldThrowWhenOrderIsNotCompleted() {
        Long userId = 102L;
        ReviewDTO reviewDTO = buildReviewDTO(502L, 602L, 702L);
        Orders order = buildOrder(502L, userId, OrderConstant.ORDER_STATUS_DELIVERING);

        when(orderMapper.selectById(502L)).thenReturn(order);

        Assertions.assertThrows(BaseException.class, () -> reviewService.submitReview(userId, reviewDTO));
        verify(reviewMapper, never()).selectByOrderId(502L);
        verify(reviewMapper, never()).insert(any(Review.class));
    }

    @Test
    void submitReviewShouldThrowWhenReviewAlreadyExists() {
        Long userId = 103L;
        ReviewDTO reviewDTO = buildReviewDTO(503L, 603L, 703L);
        Orders order = buildOrder(503L, userId, OrderConstant.ORDER_STATUS_COMPLETED);
        ReviewVO existingReview = new ReviewVO();
        existingReview.setOrderId(503L);

        when(orderMapper.selectById(503L)).thenReturn(order);
        when(reviewMapper.selectByOrderId(503L)).thenReturn(existingReview);

        Assertions.assertThrows(BaseException.class, () -> reviewService.submitReview(userId, reviewDTO));
        verify(reviewMapper, never()).insert(any(Review.class));
    }

    @Test
    void getReviewByOrderIdShouldSplitImageList() {
        ReviewVO reviewVO = new ReviewVO();
        reviewVO.setOrderId(601L);
        reviewVO.setImages("a.png,b.png,c.png");

        when(reviewMapper.selectByOrderId(601L)).thenReturn(reviewVO);

        Result<ReviewVO> result = reviewService.getReviewByOrderId(601L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals(List.of("a.png", "b.png", "c.png"), result.getData().getImageList());
    }

    @Test
    void listByProductIdShouldSplitImagesForEachReview() {
        ReviewVO first = new ReviewVO();
        first.setProductId(701L);
        first.setImages("1.png,2.png");
        ReviewVO second = new ReviewVO();
        second.setProductId(701L);
        second.setImages(null);

        when(reviewMapper.selectByProductId(701L)).thenReturn(List.of(first, second));

        Result<List<ReviewVO>> result = reviewService.listByProductId(701L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals(List.of("1.png", "2.png"), result.getData().get(0).getImageList());
        Assertions.assertNull(result.getData().get(1).getImageList());
    }

    @Test
    void listUserReviewsShouldSplitImagesForEachReview() {
        ReviewVO first = new ReviewVO();
        first.setUserId(801L);
        first.setImages("x.jpg,y.jpg");

        when(reviewMapper.selectByUserId(801L)).thenReturn(List.of(first));

        Result<List<ReviewVO>> result = reviewService.listUserReviews(801L);

        Assertions.assertEquals(200, result.getCode());
        Assertions.assertNotNull(result.getData());
        Assertions.assertEquals(List.of("x.jpg", "y.jpg"), result.getData().get(0).getImageList());
    }

    private ReviewDTO buildReviewDTO(Long orderId, Long merchantId, Long productId) {
        ReviewDTO reviewDTO = new ReviewDTO();
        reviewDTO.setOrderId(orderId);
        reviewDTO.setMerchantId(merchantId);
        reviewDTO.setProductId(productId);
        reviewDTO.setRating(5);
        reviewDTO.setContent("Very good");
        reviewDTO.setImages("a.png,b.png");
        return reviewDTO;
    }

    private Orders buildOrder(Long orderId, Long userId, Integer status) {
        Orders order = new Orders();
        order.setId(orderId);
        order.setUserId(userId);
        order.setStatus(status);
        return order;
    }
}
