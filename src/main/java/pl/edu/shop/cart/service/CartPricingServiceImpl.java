package pl.edu.shop.cart.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.shop.cart.dto.PriceCartRequest;
import pl.edu.shop.cart.dto.PriceCartResponse;
import pl.edu.shop.catalog.product.domain.Product;
import pl.edu.shop.catalog.product.repository.ProductRepository;
import pl.edu.shop.config.AppProperties;
import pl.edu.shop.coupon.service.CouponService;
import pl.edu.shop.exception.NotFoundException;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CartPricingServiceImpl implements CartPricingService{

    private final ProductRepository productRepository;
    private final CouponService couponService;
    private final AppProperties props;

    public PriceCartResponse price(PriceCartRequest request) {
        List<Long> ids = request.getItems().stream().map(PriceCartRequest.Item::getProductId).toList();
        Map<Long, Integer> qty = new HashMap<>();
        for (var it : request.getItems()) qty.put(it.getProductId(), it.getQuantity());

        List<Product> products = productRepository.findAllById(ids);
        if (products.size() != ids.size()) throw new NotFoundException("Some products not found");

        BigDecimal total = BigDecimal.ZERO;
        for (Product product : products) {
            int q = qty.get(product.getId());
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(q)));
        }

        BigDecimal discount = BigDecimal.ZERO;
        String applied = null;
        if (request.getCouponCode() != null && !request.getCouponCode().isBlank()) {
            discount = couponService.calculateDiscount(request.getCouponCode(), total);
            applied = request.getCouponCode().trim().toUpperCase();
        }

        BigDecimal finalTotal = total.subtract(discount);
        if (finalTotal.signum() < 0) finalTotal = BigDecimal.ZERO;

        return new PriceCartResponse(total, discount, finalTotal, props.getShop().getCurrency(), applied);
    }
}
