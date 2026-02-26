package pl.edu.shop.coupon.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.edu.shop.config.AppProperties;
import pl.edu.shop.coupon.dto.ValidateCouponRequest;
import pl.edu.shop.coupon.dto.ValidateCouponResponse;
import pl.edu.shop.coupon.service.CouponService;

import java.math.BigDecimal;

@RestController
@RequestMapping("/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;
    private final AppProperties props;

    @PostMapping("/validate")
    public ValidateCouponResponse validate(@Valid @RequestBody ValidateCouponRequest request) {
        try {
            BigDecimal discount = couponService.calculateDiscount(request.getCode(), request.getCartTotal());
            return new ValidateCouponResponse(true, discount, "OK");
        } catch (Exception e) {
            return new ValidateCouponResponse(false, BigDecimal.ZERO, e.getMessage());
        }
    }
}
