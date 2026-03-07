package com.sky.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商家信息更新请求
 */
@Data
public class MerchantUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;

    private String logo;

    private String phone;

    private String address;

    private String description;

    private String openTime;

    private String closeTime;

    private BigDecimal deliveryFee;

    private BigDecimal minDeliveryAmount;
}
