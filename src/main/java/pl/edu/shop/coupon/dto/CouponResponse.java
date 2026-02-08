package pl.edu.shop.coupon.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import pl.edu.shop.coupon.domain.CouponType;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@AllArgsConstructor
public class CouponResponse {
    private Long id;
    private String code;
    private CouponType type;
    private BigDecimal value;
    private Instant validFrom;
    private Instant validTo;
    private BigDecimal minTotal;
    private Integer maxUses;
    private int usedCount;
    private boolean active;
}
