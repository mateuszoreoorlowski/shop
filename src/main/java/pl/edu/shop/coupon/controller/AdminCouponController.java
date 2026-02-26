package pl.edu.shop.coupon.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.edu.shop.coupon.dto.CouponResponse;
import pl.edu.shop.coupon.dto.CreateCouponRequest;
import pl.edu.shop.coupon.service.CouponService;

import java.util.List;

@RestController
@RequestMapping("/admin/coupons")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminCouponController {

    private final CouponService couponService;

    @GetMapping
    public List<CouponResponse> list() {
        return couponService.list();
    }

    @PostMapping
    public CouponResponse createCoupon(@Valid @RequestBody CreateCouponRequest request) {
        return couponService.createCoupon(request);
    }
}
