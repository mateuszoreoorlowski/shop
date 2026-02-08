package pl.edu.shop.coupon.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import pl.edu.shop.coupon.domain.CouponType;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class CreateCouponRequest {
    @NotBlank
    private String code;

    @NotNull
    private CouponType type;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal value;

    private Instant validFrom;
    private Instant validTo;
    private BigDecimal minTotal;
    private Integer maxUses;
    private Boolean active;
}
