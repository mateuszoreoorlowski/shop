package pl.edu.shop.coupon.domain;

import jakarta.persistence.*;
import lombok.Data;
import pl.edu.shop.user.domain.User;

import java.time.Instant;

@Entity
@Table(name = "coupon_redemptions",
        uniqueConstraints = @UniqueConstraint(name = "uq_coupon_user",
                columnNames = {"coupon_id", "user_id"})
)
@Data
public class CouponRedemption {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "coupon_id")
    private Coupon coupon;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "redeemed_at", nullable = false)
    private Instant redeemedAt;
}
