package com.sky.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sky.constant.OrderConstant;
import com.sky.entity.Merchant;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.exception.BaseException;
import com.sky.mapper.MerchantMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.vo.BackofficeOrderDetailVO;
import com.sky.vo.BackofficeOrderListVO;
import com.sky.vo.PageResultVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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
        Orders order = buildOrder(101L, 1L, OrderConstant.ORDER_STATUS_PAID, "NO101");
        order.setPayAmount(new BigDecimal("38.80"));

        when(orderMapper.selectPage(org.mockito.ArgumentMatchers.<Page<Orders>>any(), any())).thenAnswer(invocation -> {
            Page<Orders> pageArg = invocation.getArgument(0);
            pageArg.setRecords(List.of(order));
            pageArg.setTotal(1);
            return pageArg;
        });

        Merchant merchant = new Merchant();
        merchant.setId(1L);
        merchant.setName("merchant-1");
        when(merchantMapper.selectById(1L)).thenReturn(merchant);

        OrderDetail detail = buildDetail(10001L, 501L, "item-1");
        detail.setPrice(new BigDecimal("19.40"));
        detail.setQuantity(2);
        detail.setAmount(new BigDecimal("38.80"));
        when(orderDetailMapper.selectByOrderId(101L)).thenReturn(List.of(detail));

        PageResultVO<BackofficeOrderListVO> result = backofficeOrderService.listAdminOrders(null, null, 1L, 10L);

        Assertions.assertEquals(1L, result.getTotal());
        Assertions.assertEquals(1L, result.getPage());
        Assertions.assertEquals(10L, result.getPageSize());
        Assertions.assertEquals(1, result.getList().size());
        Assertions.assertEquals("merchant-1", result.getList().get(0).getMerchantName());
        Assertions.assertEquals(1, result.getList().get(0).getItems().size());
        Assertions.assertEquals(new BigDecimal("19.40"), result.getList().get(0).getItems().get(0).getProductPrice());
    }

    @Test
    void listAdminOrdersShouldDefaultPaginationWhenValuesAreMissing() {
        when(orderMapper.selectPage(org.mockito.ArgumentMatchers.<Page<Orders>>any(), any())).thenAnswer(invocation -> {
            Page<Orders> pageArg = invocation.getArgument(0);
            Assertions.assertEquals(1L, pageArg.getCurrent());
            Assertions.assertEquals(10L, pageArg.getSize());
            pageArg.setRecords(new ArrayList<>());
            pageArg.setTotal(0);
            return pageArg;
        });

        PageResultVO<BackofficeOrderListVO> result = backofficeOrderService.listAdminOrders(null, null, null, null);

        Assertions.assertEquals(0L, result.getTotal());
        Assertions.assertTrue(result.getList().isEmpty());
    }

    @Test
    void listAdminOrdersShouldAllowBlankKeywordWithoutFilteringBranch() {
        when(orderMapper.selectPage(org.mockito.ArgumentMatchers.<Page<Orders>>any(), any())).thenAnswer(invocation -> {
            Page<Orders> pageArg = invocation.getArgument(0);
            Assertions.assertEquals(2L, pageArg.getCurrent());
            Assertions.assertEquals(20L, pageArg.getSize());
            pageArg.setRecords(new ArrayList<>());
            pageArg.setTotal(0);
            return pageArg;
        });

        PageResultVO<BackofficeOrderListVO> result = backofficeOrderService.listAdminOrders(
                OrderConstant.ORDER_STATUS_PAID,
                "   ",
                2L,
                20L
        );

        Assertions.assertEquals(0L, result.getTotal());
        Assertions.assertEquals(2L, result.getPage());
        Assertions.assertEquals(20L, result.getPageSize());
        Assertions.assertTrue(result.getList().isEmpty());
    }

    @Test
    void listMerchantOrdersShouldClampPaginationLimitItemsAndReuseMerchantLookup() {
        Orders first = buildOrder(301L, 11L, OrderConstant.ORDER_STATUS_PAID, "NO301");
        Orders second = buildOrder(302L, 11L, OrderConstant.ORDER_STATUS_DELIVERING, "NO302");

        when(orderMapper.selectPage(org.mockito.ArgumentMatchers.<Page<Orders>>any(), any())).thenAnswer(invocation -> {
            Page<Orders> pageArg = invocation.getArgument(0);
            Assertions.assertEquals(1L, pageArg.getCurrent());
            Assertions.assertEquals(100L, pageArg.getSize());
            pageArg.setRecords(List.of(first, second));
            pageArg.setTotal(2);
            return pageArg;
        });

        Merchant merchant = new Merchant();
        merchant.setId(11L);
        merchant.setName("shared-merchant");
        when(merchantMapper.selectById(11L)).thenReturn(merchant);

        when(orderDetailMapper.selectByOrderId(301L)).thenReturn(List.of(
                buildDetail(1L, 501L, "Item-1"),
                buildDetail(2L, 502L, "Item-2"),
                buildDetail(3L, 503L, "Item-3")
        ));
        when(orderDetailMapper.selectByOrderId(302L)).thenReturn(new ArrayList<>());

        PageResultVO<BackofficeOrderListVO> result = backofficeOrderService.listMerchantOrders(
                11L,
                OrderConstant.ORDER_STATUS_PAID,
                "NO",
                0L,
                999L
        );

        Assertions.assertEquals(2L, result.getTotal());
        Assertions.assertEquals(1L, result.getPage());
        Assertions.assertEquals(100L, result.getPageSize());
        Assertions.assertEquals(2, result.getList().size());
        Assertions.assertEquals(2, result.getList().get(0).getItems().size());
        Assertions.assertTrue(result.getList().get(1).getItems().isEmpty());
        verify(merchantMapper, times(1)).selectById(11L);
    }

    @Test
    void listMerchantOrdersShouldDefaultPageSizeWhenNonPositive() {
        when(orderMapper.selectPage(org.mockito.ArgumentMatchers.<Page<Orders>>any(), any())).thenAnswer(invocation -> {
            Page<Orders> pageArg = invocation.getArgument(0);
            Assertions.assertEquals(3L, pageArg.getCurrent());
            Assertions.assertEquals(10L, pageArg.getSize());
            pageArg.setRecords(new ArrayList<>());
            pageArg.setTotal(0);
            return pageArg;
        });

        PageResultVO<BackofficeOrderListVO> result = backofficeOrderService.listMerchantOrders(
                77L,
                null,
                null,
                3L,
                0L
        );

        Assertions.assertEquals(0L, result.getTotal());
        Assertions.assertEquals(3L, result.getPage());
        Assertions.assertEquals(10L, result.getPageSize());
        Assertions.assertTrue(result.getList().isEmpty());
    }

    @Test
    void getAdminOrderDetailShouldThrowWhenOrderMissing() {
        when(orderMapper.selectById(401L)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> backofficeOrderService.getAdminOrderDetail(401L));
        verifyNoInteractions(orderDetailMapper, merchantMapper);
    }

    @Test
    void getAdminOrderDetailShouldMapFieldsAndFallbackMerchantNameWhenMissing() {
        Orders order = buildOrder(402L, 41L, OrderConstant.ORDER_STATUS_DELIVERING, "NO402");
        order.setContactName("Alice");
        order.setContactPhone("13800000000");
        when(orderMapper.selectById(402L)).thenReturn(order);
        when(merchantMapper.selectById(41L)).thenReturn(null);
        when(orderDetailMapper.selectByOrderId(402L)).thenReturn(new ArrayList<>());

        BackofficeOrderDetailVO detail = backofficeOrderService.getAdminOrderDetail(402L);

        Assertions.assertEquals(402L, detail.getId());
        Assertions.assertEquals("NO402", detail.getOrderNo());
        Assertions.assertEquals("", detail.getMerchantName());
        Assertions.assertEquals("Alice", detail.getContactName());
        Assertions.assertNotEquals(BackofficeOrderServiceImpl.getStatusText(null), detail.getStatusText());
        Assertions.assertTrue(detail.getItems().isEmpty());
    }

    @Test
    void getAdminOrderDetailShouldHandleNullOrderDetailsAsEmptyList() {
        Orders order = buildOrder(4021L, 41L, OrderConstant.ORDER_STATUS_DELIVERING, "NO4021");
        when(orderMapper.selectById(4021L)).thenReturn(order);
        when(merchantMapper.selectById(41L)).thenReturn(null);
        when(orderDetailMapper.selectByOrderId(4021L)).thenReturn(null);

        BackofficeOrderDetailVO detail = backofficeOrderService.getAdminOrderDetail(4021L);

        Assertions.assertNotNull(detail);
        Assertions.assertNotNull(detail.getItems());
        Assertions.assertTrue(detail.getItems().isEmpty());
    }

    @Test
    void getMerchantOrderDetailShouldThrowWhenOrderIsMissing() {
        when(orderMapper.selectById(403L)).thenReturn(null);

        Assertions.assertThrows(BaseException.class, () -> backofficeOrderService.getMerchantOrderDetail(42L, 403L));
    }

    @Test
    void getMerchantOrderDetailShouldThrowWhenOrderHasNoMerchant() {
        Orders order = buildOrder(404L, null, OrderConstant.ORDER_STATUS_PAID, "NO404");
        when(orderMapper.selectById(404L)).thenReturn(order);

        Assertions.assertThrows(BaseException.class, () -> backofficeOrderService.getMerchantOrderDetail(42L, 404L));
    }

    @Test
    void getMerchantOrderDetailShouldThrowWhenOrderDoesNotBelongToMerchant() {
        Orders order = buildOrder(405L, 42L, OrderConstant.ORDER_STATUS_PAID, "NO405");
        when(orderMapper.selectById(405L)).thenReturn(order);

        Assertions.assertThrows(BaseException.class, () -> backofficeOrderService.getMerchantOrderDetail(99L, 405L));
    }

    @Test
    void getMerchantOrderDetailShouldThrowWhenMerchantIdIsNull() {
        Orders order = buildOrder(406L, 43L, OrderConstant.ORDER_STATUS_PAID, "NO406");
        when(orderMapper.selectById(406L)).thenReturn(order);

        Assertions.assertThrows(BaseException.class, () -> backofficeOrderService.getMerchantOrderDetail(null, 406L));
    }

    @Test
    void getMerchantOrderDetailShouldReturnMappedItemsForOwnedOrder() {
        Orders order = buildOrder(407L, 44L, OrderConstant.ORDER_STATUS_PAID, "NO407");
        when(orderMapper.selectById(407L)).thenReturn(order);
        Merchant merchant = new Merchant();
        merchant.setId(44L);
        merchant.setName("owned-merchant");
        when(merchantMapper.selectById(44L)).thenReturn(merchant);

        OrderDetail detail = buildDetail(10L, 701L, "Detail-1");
        detail.setProductImage("image.png");
        when(orderDetailMapper.selectByOrderId(407L)).thenReturn(List.of(detail));

        BackofficeOrderDetailVO result = backofficeOrderService.getMerchantOrderDetail(44L, 407L);

        Assertions.assertEquals("owned-merchant", result.getMerchantName());
        Assertions.assertEquals(1, result.getItems().size());
        Assertions.assertEquals("image.png", result.getItems().get(0).getProductImage());
    }

    @Test
    void startDeliveryShouldThrowWhenStatusInvalid() {
        Orders order = buildOrder(201L, 9L, OrderConstant.ORDER_STATUS_PENDING_PAYMENT, "NO201");
        when(orderMapper.selectById(201L)).thenReturn(order);

        Assertions.assertThrows(BaseException.class, () -> backofficeOrderService.startDelivery(9L, 201L));
    }

    @Test
    void startDeliveryShouldCallMapperWhenStatusValid() {
        Orders order = buildOrder(202L, 9L, OrderConstant.ORDER_STATUS_PAID, "NO202");
        when(orderMapper.selectById(202L)).thenReturn(order);

        backofficeOrderService.startDelivery(9L, 202L);

        verify(orderMapper).startDelivery(202L);
    }

    @Test
    void completeOrderShouldThrowWhenStatusInvalid() {
        Orders order = buildOrder(203L, 9L, OrderConstant.ORDER_STATUS_PAID, "NO203");
        when(orderMapper.selectById(203L)).thenReturn(order);

        Assertions.assertThrows(BaseException.class, () -> backofficeOrderService.completeOrder(9L, 203L));
        verify(orderMapper, never()).completeOrder(203L);
    }

    @Test
    void completeOrderShouldCallMapperWhenStatusValid() {
        Orders order = buildOrder(204L, 9L, OrderConstant.ORDER_STATUS_DELIVERING, "NO204");
        when(orderMapper.selectById(204L)).thenReturn(order);

        backofficeOrderService.completeOrder(9L, 204L);

        verify(orderMapper).completeOrder(204L);
    }

    @Test
    void rejectOrderShouldThrowWhenStatusInvalid() {
        Orders order = buildOrder(205L, 9L, OrderConstant.ORDER_STATUS_PENDING_PAYMENT, "NO205");
        when(orderMapper.selectById(205L)).thenReturn(order);

        Assertions.assertThrows(BaseException.class, () -> backofficeOrderService.rejectOrder(9L, 205L, "bad state"));
        verify(orderMapper, never()).cancelOrder(anyLong(), anyString());
    }

    @Test
    void rejectOrderShouldUseDefaultReasonWhenBlank() {
        Orders order = buildOrder(206L, 9L, OrderConstant.ORDER_STATUS_PAID, "NO206");
        when(orderMapper.selectById(206L)).thenReturn(order);

        backofficeOrderService.rejectOrder(9L, 206L, " ");

        ArgumentCaptor<String> reasonCaptor = ArgumentCaptor.forClass(String.class);
        verify(orderMapper).cancelOrder(eq(206L), reasonCaptor.capture());
        Assertions.assertEquals("\u5546\u5bb6\u62d2\u5355", reasonCaptor.getValue());
    }

    @Test
    void rejectOrderShouldUseProvidedReasonWhenPresent() {
        Orders order = buildOrder(207L, 9L, OrderConstant.ORDER_STATUS_PAID, "NO207");
        when(orderMapper.selectById(207L)).thenReturn(order);

        backofficeOrderService.rejectOrder(9L, 207L, "inventory mismatch");

        verify(orderMapper).cancelOrder(207L, "inventory mismatch");
    }

    @SuppressWarnings("unchecked")
    @Test
    void convertToListVOShouldReturnEmptyForEmptyRecords() {
        List<BackofficeOrderListVO> result = (List<BackofficeOrderListVO>) ReflectionTestUtils.invokeMethod(
                backofficeOrderService,
                "convertToListVO",
                new ArrayList<>(),
                true
        );

        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty());
        verifyNoInteractions(orderDetailMapper, merchantMapper);
    }

    @SuppressWarnings("unchecked")
    @Test
    void convertToListVOShouldReturnEmptyForNullRecords() {
        List<BackofficeOrderListVO> result = (List<BackofficeOrderListVO>) ReflectionTestUtils.invokeMethod(
                backofficeOrderService,
                "convertToListVO",
                null,
                true
        );

        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty());
        verifyNoInteractions(orderDetailMapper, merchantMapper);
    }

    @SuppressWarnings("unchecked")
    @Test
    void convertToListVOShouldSkipItemLoadingWhenIncludeItemsIsFalse() {
        Orders order = buildOrder(208L, null, OrderConstant.ORDER_STATUS_CANCELLED, "NO208");

        List<BackofficeOrderListVO> result = (List<BackofficeOrderListVO>) ReflectionTestUtils.invokeMethod(
                backofficeOrderService,
                "convertToListVO",
                List.of(order),
                false
        );

        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals("", result.get(0).getMerchantName());
        Assertions.assertTrue(result.get(0).getItems().isEmpty());
        verifyNoInteractions(orderDetailMapper, merchantMapper);
    }

    @Test
    void statusTextShouldMapKnownValues() {
        Assertions.assertEquals("\u5f85\u4ed8\u6b3e", BackofficeOrderServiceImpl.getStatusText(0));
        Assertions.assertEquals("\u5f85\u5904\u7406", BackofficeOrderServiceImpl.getStatusText(1));
        Assertions.assertEquals("\u914d\u9001\u4e2d", BackofficeOrderServiceImpl.getStatusText(2));
        Assertions.assertEquals("\u5df2\u5b8c\u6210", BackofficeOrderServiceImpl.getStatusText(3));
        Assertions.assertEquals("\u5df2\u53d6\u6d88", BackofficeOrderServiceImpl.getStatusText(4));
        Assertions.assertEquals("\u9000\u6b3e\u4e2d", BackofficeOrderServiceImpl.getStatusText(5));
        Assertions.assertEquals("\u5df2\u9000\u6b3e", BackofficeOrderServiceImpl.getStatusText(6));
        Assertions.assertEquals("\u672a\u77e5", BackofficeOrderServiceImpl.getStatusText(99));
        Assertions.assertEquals("\u672a\u77e5", BackofficeOrderServiceImpl.getStatusText(null));
    }

    private Orders buildOrder(Long id, Long merchantId, Integer status, String orderNo) {
        Orders order = new Orders();
        order.setId(id);
        order.setOrderNo(orderNo);
        order.setMerchantId(merchantId);
        order.setStatus(status);
        order.setCreateTime(LocalDateTime.now());
        order.setPayAmount(new BigDecimal("38.80"));
        return order;
    }

    private OrderDetail buildDetail(Long id, Long productId, String productName) {
        OrderDetail detail = new OrderDetail();
        detail.setId(id);
        detail.setProductId(productId);
        detail.setProductName(productName);
        detail.setPrice(new BigDecimal("12.34"));
        detail.setQuantity(1);
        detail.setAmount(new BigDecimal("12.34"));
        return detail;
    }
}
