package pl.edu.shop.coupon.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.shop.coupon.domain.Coupon;
import pl.edu.shop.coupon.domain.CouponRedemption;
import pl.edu.shop.coupon.domain.CouponType;
import pl.edu.shop.coupon.dto.CouponResponse;
import pl.edu.shop.coupon.dto.CreateCouponRequest;
import pl.edu.shop.coupon.repository.CouponRedemptionRepository;
import pl.edu.shop.coupon.repository.CouponRepository;
import pl.edu.shop.exception.BadRequestException;
import pl.edu.shop.exception.ConflictException;
import pl.edu.shop.exception.NotFoundException;
import pl.edu.shop.user.domain.User;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;
    private final CouponRedemptionRepository couponRedemptionRepository;
    private final Clock clock;

    public BigDecimal calculateDiscount(String codeRaw, BigDecimal cartTotal) {
        Coupon coupon = getActive(codeRaw);

        validateBusiness(coupon, cartTotal);

        if (coupon.getType() == CouponType.FIXED) {
            return coupon.getValue().min(cartTotal);
        }
        // percent
        BigDecimal percent = coupon.getValue();
        BigDecimal disc = cartTotal.multiply(percent).divide(BigDecimal.valueOf(100));
        return disc.min(cartTotal);
    }

    public Coupon getActive(String codeRaw) {
        String code = codeRaw.trim().toUpperCase();
        Coupon coupon = couponRepository.findByCode(code).orElseThrow(() -> new NotFoundException("Coupon not found"));
        if (!coupon.isActive()) throw new BadRequestException("Coupon is not active");
        return coupon;
    }

    public void validateBusiness(Coupon coupon, BigDecimal cartTotal) {
        Instant now = Instant.now(clock);
        if (coupon.getValidFrom() != null && now.isBefore(coupon.getValidFrom())) throw new BadRequestException("Coupon not yet valid");
        if (coupon.getValidTo() != null && now.isAfter(coupon.getValidTo())) throw new BadRequestException("Coupon expired");
        if (coupon.getMinTotal() != null && cartTotal.compareTo(coupon.getMinTotal()) < 0) throw new BadRequestException("Cart total too low");
        if (coupon.getMaxUses() != null && coupon.getUsedCount() >= coupon.getMaxUses()) throw new BadRequestException("Coupon usage limit reached");
    }

    /** Wywołuj w transakcji tworzenia zamówienia */
    public BigDecimal applyAndRedeem(String codeRaw, BigDecimal cartTotal, User user) {
        if (codeRaw == null || codeRaw.isBlank()) return BigDecimal.ZERO;

        Coupon coupon = getActive(codeRaw);
        validateBusiness(coupon, cartTotal);

        if (couponRedemptionRepository.existsByCouponIdAndUserId(coupon.getId(), user.getId())) {
            throw new BadRequestException("Coupon already used by this user");
        }

        BigDecimal discount = calculateDiscount(coupon.getCode(), cartTotal);

        coupon.setUsedCount(coupon.getUsedCount() + 1);
        couponRepository.save(coupon);

        CouponRedemption couponRedemption = new CouponRedemption();
        couponRedemption.setCoupon(coupon);
        couponRedemption.setUser(user);
        couponRedemption.setRedeemedAt(Instant.now(clock));
        couponRedemptionRepository.save(couponRedemption);

        return discount;
    }

    public List<CouponResponse> list() {
        return couponRepository.findAll().stream().map(this::toDto).toList();
    }

    public CouponResponse createCoupon(CreateCouponRequest request) {
        String code = request.getCode().trim().toUpperCase();
        if (couponRepository.existsByCode(code)) throw new ConflictException("Coupon code already exists");

        Coupon coupon = new Coupon();
        coupon.setCode(code);
        coupon.setType(request.getType());
        coupon.setValue(request.getValue());
        coupon.setValidFrom(request.getValidFrom());
        coupon.setValidTo(request.getValidTo());
        coupon.setMinTotal(request.getMinTotal());
        coupon.setMaxUses(request.getMaxUses());
        coupon.setActive(request.getActive() == null || request.getActive());
        coupon.setUsedCount(0);
        couponRepository.save(coupon);

        return toDto(coupon);
    }

    private CouponResponse toDto(Coupon coupon) {
        return new CouponResponse(
                coupon.getId(), coupon.getCode(), coupon.getType(), coupon.getValue(),
                coupon.getValidFrom(), coupon.getValidTo(), coupon.getMinTotal(),
                coupon.getMaxUses(), coupon.getUsedCount(), coupon.isActive()
        );
    }

}
