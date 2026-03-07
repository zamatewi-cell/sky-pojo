package com.sky.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sky.entity.Merchant;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.exception.BaseException;
import com.sky.mapper.MerchantMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.vo.BackofficeOrderListVO;
import com.sky.vo.PageResultVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BackofficeOrderServiceImplTest {

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private OrderDetailMapper orderDetailMapper;

    @Mock
    private MerchantMapper merchantMapper;

    private BackofficeOrderServiceImpl backofficeOrderService;

    @BeforeEach
    void setUp() {
        backofficeOrderService = new BackofficeOrderServiceImpl();
        ReflectionTestUtils.setField(backofficeOrderService, "orderMapper", orderMapper);
        ReflectionTestUtils.setField(backofficeOrderService, "orderDetailMapper", orderDetailMapper);
        ReflectionTestUtils.setField(backofficeOrderService, "merchantMapper", merchantMapper);
    }

    @Test
    void listAdminOrdersShouldReturnPagedOrders() {
        Orders order = new Orders();
        order.setId(101L);
        order.setOrderNo("NO101");
        order.setMerchantId(1L);
        order.setStatus(1);
        order.setPayAmount(new BigDecimal("38.80"));
        order.setCreateTime(LocalDateTime.now());

        when(orderMapper.selectPage(org.mockito.ArgumentMatchers.<Page<Orders>>any(), any())).thenAnswer(invocation -> {
            Page<Orders> pageArg = invocation.getArgument(0);
            pageArg.setRecords(List.of(order));
            pageArg.setTotal(1);
            return pageArg;
        });

        Merchant merchant = new Merchant();
        merchant.setId(1L);
        merchant.setName("示例商家");
        when(merchantMapper.selectById(1L)).thenReturn(merchant);

        OrderDetail detail = new OrderDetail();
        detail.setId(10001L);
        detail.setProductId(501L);
        detail.setProductName("红烧牛肉饭");
        detail.setPrice(new BigDecimal("19.40"));
        detail.setQuantity(2);
        detail.setAmount(new BigDecimal("38.80"));
        when(orderDetailMapper.selectByOrderId(101L)).thenReturn(List.of(detail));

        PageResultVO<BackofficeOrderListVO> result = backofficeOrderService.listAdminOrders(null, null, 1L, 10L);

        Assertions.assertEquals(1L, result.getTotal());
        Assertions.assertEquals(1, result.getList().size());
        Assertions.assertEquals("示例商家", result.getList().get(0).getMerchantName());
        Assertions.assertEquals(1, result.getList().get(0).getItems().size());
        Assertions.assertEquals(new BigDecimal("19.40"), result.getList().get(0).getItems().get(0).getProductPrice());
    }

    @Test
    void startDeliveryShouldThrowWhenStatusInvalid() {
        Orders order = new Orders();
        order.setId(201L);
        order.setMerchantId(9L);
        order.setStatus(0);
        when(orderMapper.selectById(201L)).thenReturn(order);

        Assertions.assertThrows(BaseException.class, () -> backofficeOrderService.startDelivery(9L, 201L));
    }

    @Test
    void startDeliveryShouldCallMapperWhenStatusValid() {
        Orders order = new Orders();
        order.setId(202L);
        order.setMerchantId(9L);
        order.setStatus(1);
        when(orderMapper.selectById(202L)).thenReturn(order);
        doNothing().when(orderMapper).startDelivery(202L);

        backofficeOrderService.startDelivery(9L, 202L);

        verify(orderMapper).startDelivery(202L);
    }

    @Test
    void statusTextShouldMapKnownValues() {
        Assertions.assertEquals("待付款", BackofficeOrderServiceImpl.getStatusText(0));
        Assertions.assertEquals("待处理", BackofficeOrderServiceImpl.getStatusText(1));
        Assertions.assertEquals("已退款", BackofficeOrderServiceImpl.getStatusText(6));
        Assertions.assertEquals("未知", BackofficeOrderServiceImpl.getStatusText(99));
        Assertions.assertEquals("未知", BackofficeOrderServiceImpl.getStatusText(null));
    }
}
