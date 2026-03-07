package com.sky.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serializable;

@Data
public class AdminMerchantDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotBlank(message = "\u5546\u5bb6\u540d\u79f0\u4e0d\u80fd\u4e3a\u7a7a")
    private String name;

    @NotBlank(message = "\u624b\u673a\u53f7\u4e0d\u80fd\u4e3a\u7a7a")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "\u624b\u673a\u53f7\u683c\u5f0f\u4e0d\u6b63\u786e")
    private String phone;

    @NotBlank(message = "\u5730\u5740\u4e0d\u80fd\u4e3a\u7a7a")
    private String address;

    private String logo;

    private String description;
}
