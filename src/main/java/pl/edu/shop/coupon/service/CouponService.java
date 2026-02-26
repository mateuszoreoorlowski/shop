package pl.edu.shop.coupon.service;

import pl.edu.shop.coupon.domain.Coupon;
import pl.edu.shop.coupon.dto.CouponResponse;
import pl.edu.shop.coupon.dto.CreateCouponRequest;
import pl.edu.shop.user.domain.User;

import java.math.BigDecimal;
import java.util.List;

public interface CouponService {

    BigDecimal calculateDiscount(String codeRaw, BigDecimal cartTotal);

    Coupon getActive(String codeRaw);

    void validateBusiness(Coupon c, BigDecimal cartTotal);

    BigDecimal applyAndRedeem(String codeRaw, BigDecimal cartTotal, User user);

    List<CouponResponse> list();

    CouponResponse createCoupon(CreateCouponRequest request);
}
