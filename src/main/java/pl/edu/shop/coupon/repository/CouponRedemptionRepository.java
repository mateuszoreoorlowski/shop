package pl.edu.shop.coupon.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.edu.shop.coupon.domain.CouponRedemption;

@Repository
public interface CouponRedemptionRepository extends JpaRepository<CouponRedemption, Long> {
    boolean existsByCoupon_IdAndUser_Id(Long couponId, Long userId);
}
