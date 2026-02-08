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

    private final CouponRepository couponRepo;
    private final CouponRedemptionRepository redemptionRepo;
    private final Clock clock;

    public BigDecimal calculateDiscount(String codeRaw, BigDecimal cartTotal) {
        Coupon c = getActive(codeRaw);

        validateBusiness(c, cartTotal);

        if (c.getType() == CouponType.FIXED) {
            return c.getValue().min(cartTotal);
        }
        // percent
        BigDecimal percent = c.getValue();
        BigDecimal disc = cartTotal.multiply(percent).divide(BigDecimal.valueOf(100));
        return disc.min(cartTotal);
    }

    public Coupon getActive(String codeRaw) {
        String code = codeRaw.trim().toUpperCase();
        Coupon c = couponRepo.findByCode(code).orElseThrow(() -> new NotFoundException("Coupon not found"));
        if (!c.isActive()) throw new BadRequestException("Coupon is not active");
        return c;
    }

    public void validateBusiness(Coupon c, BigDecimal cartTotal) {
        Instant now = Instant.now(clock);
        if (c.getValidFrom() != null && now.isBefore(c.getValidFrom())) throw new BadRequestException("Coupon not yet valid");
        if (c.getValidTo() != null && now.isAfter(c.getValidTo())) throw new BadRequestException("Coupon expired");
        if (c.getMinTotal() != null && cartTotal.compareTo(c.getMinTotal()) < 0) throw new BadRequestException("Cart total too low");
        if (c.getMaxUses() != null && c.getUsedCount() >= c.getMaxUses()) throw new BadRequestException("Coupon usage limit reached");
    }

    /** Wywołuj w transakcji tworzenia zamówienia */
    public BigDecimal applyAndRedeem(String codeRaw, BigDecimal cartTotal, User user) {
        if (codeRaw == null || codeRaw.isBlank()) return BigDecimal.ZERO;

        Coupon c = getActive(codeRaw);
        validateBusiness(c, cartTotal);

        if (redemptionRepo.existsByCoupon_IdAndUser_Id(c.getId(), user.getId())) {
            throw new BadRequestException("Coupon already used by this user");
        }

        BigDecimal discount = calculateDiscount(c.getCode(), cartTotal);

        c.setUsedCount(c.getUsedCount() + 1);
        couponRepo.save(c);

        CouponRedemption r = new CouponRedemption();
        r.setCoupon(c);
        r.setUser(user);
        r.setRedeemedAt(Instant.now(clock));
        redemptionRepo.save(r);

        return discount;
    }

    public List<CouponResponse> list() {
        return couponRepo.findAll().stream().map(this::toDto).toList();
    }

    public CouponResponse create(CreateCouponRequest req) {
        String code = req.getCode().trim().toUpperCase();
        if (couponRepo.existsByCode(code)) throw new ConflictException("Coupon code already exists");

        Coupon c = new Coupon();
        c.setCode(code);
        c.setType(req.getType());
        c.setValue(req.getValue());
        c.setValidFrom(req.getValidFrom());
        c.setValidTo(req.getValidTo());
        c.setMinTotal(req.getMinTotal());
        c.setMaxUses(req.getMaxUses());
        c.setActive(req.getActive() == null || req.getActive());
        c.setUsedCount(0);
        couponRepo.save(c);

        return toDto(c);
    }

    private CouponResponse toDto(Coupon c) {
        return new CouponResponse(
                c.getId(), c.getCode(), c.getType(), c.getValue(),
                c.getValidFrom(), c.getValidTo(), c.getMinTotal(),
                c.getMaxUses(), c.getUsedCount(), c.isActive()
        );
    }

}
