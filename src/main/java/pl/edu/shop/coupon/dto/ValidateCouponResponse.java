package pl.edu.shop.coupon.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class ValidateCouponResponse {
    private boolean valid;
    private BigDecimal discount;
    private String message;
}
