package com.sky.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sky.entity.Payment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 支付Mapper
 */
@Mapper
public interface PaymentMapper extends BaseMapper<Payment> {

    /**
     * 根据订单ID查询支付记录
     */
    @Select("SELECT * FROM payment WHERE order_no = #{orderNo} LIMIT 1")
    Payment selectByOrderNo(String orderNo);

    /**
     * 根据支付流水号查询支付记录
     */
    @Select("SELECT * FROM payment WHERE transaction_id = #{transactionId} LIMIT 1")
    Payment selectByTransactionId(String transactionId);
}
