package pl.edu.shop.cart.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class PriceCartResponse {
    private BigDecimal total;
    private BigDecimal discount;
    private BigDecimal finalTotal;
    private String currency;
    private String appliedCoupon;
}
