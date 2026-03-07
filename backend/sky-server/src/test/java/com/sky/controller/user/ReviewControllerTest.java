package com.sky.controller.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sky.context.BaseContext;
import com.sky.dto.ReviewDTO;
import com.sky.exception.BaseException;
import com.sky.handler.GlobalExceptionHandler;
import com.sky.result.Result;
import com.sky.service.ReviewService;
import com.sky.vo.ReviewVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ReviewControllerTest {

    private final ReviewService reviewService = Mockito.mock(ReviewService.class);

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        ReviewController controller = new ReviewController();
        ReflectionTestUtils.setField(controller, "reviewService", reviewService);

        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @AfterEach
    void tearDown() {
        BaseContext.removeCurrentId();
        validator.close();
    }

    @Test
    void submitReviewShouldDelegateWithCurrentUserId() throws Exception {
        BaseContext.setCurrentId(701L);
        when(reviewService.submitReview(eq(701L), any(ReviewDTO.class))).thenReturn(Result.success());

        mockMvc.perform(post("/user/review")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reviewDto(9001L, 8001L, 7001L, 5, "great"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(reviewService).submitReview(eq(701L), any(ReviewDTO.class));
    }

    @Test
    void submitReviewShouldReturnBadRequestForInvalidPayload() throws Exception {
        BaseContext.setCurrentId(702L);

        mockMvc.perform(post("/user/review")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reviewDto(null, 8002L, null, null, ""))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void getReviewByOrderShouldReturnPayload() throws Exception {
        when(reviewService.getReviewByOrderId(9003L)).thenReturn(Result.success(reviewVo(1L, 9003L, 4, "solid")));

        mockMvc.perform(get("/user/review/order/9003"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.orderId").value(9003))
                .andExpect(jsonPath("$.data.rating").value(4));
    }

    @Test
    void listByProductShouldReturnCollection() throws Exception {
        when(reviewService.listByProductId(7004L)).thenReturn(Result.success(List.of(reviewVo(2L, 9004L, 5, "fresh"))));

        mockMvc.perform(get("/user/review/product/7004"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(2))
                .andExpect(jsonPath("$.data[0].content").value("fresh"));
    }

    @Test
    void listMyReviewsShouldReturnCurrentUserCollection() throws Exception {
        BaseContext.setCurrentId(703L);
        when(reviewService.listUserReviews(703L)).thenReturn(Result.success(List.of(reviewVo(3L, 9005L, 5, "revisit"))));

        mockMvc.perform(get("/user/review/my"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(3))
                .andExpect(jsonPath("$.data[0].content").value("revisit"));

        verify(reviewService).listUserReviews(703L);
    }

    @Test
    void listMyReviewsShouldMapBusinessExceptionThroughAdvice() throws Exception {
        BaseContext.setCurrentId(703L);
        when(reviewService.listUserReviews(703L)).thenThrow(new BaseException("review history unavailable"));

        mockMvc.perform(get("/user/review/my"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("review history unavailable"));
    }

    private ReviewDTO reviewDto(Long orderId, Long merchantId, Long productId, Integer rating, String content) {
        ReviewDTO dto = new ReviewDTO();
        dto.setOrderId(orderId);
        dto.setMerchantId(merchantId);
        dto.setProductId(productId);
        dto.setRating(rating);
        dto.setContent(content);
        dto.setImages("img1.png,img2.png");
        return dto;
    }

    private ReviewVO reviewVo(Long id, Long orderId, Integer rating, String content) {
        ReviewVO vo = new ReviewVO();
        vo.setId(id);
        vo.setOrderId(orderId);
        vo.setUserId(701L);
        vo.setNickname("reviewer");
        vo.setMerchantId(8001L);
        vo.setProductId(7001L);
        vo.setRating(rating);
        vo.setContent(content);
        vo.setCreateTime(LocalDateTime.of(2026, 3, 6, 12, 0));
        return vo;
    }
}
