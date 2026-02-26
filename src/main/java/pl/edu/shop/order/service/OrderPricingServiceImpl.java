package pl.edu.shop.order.service;

import org.springframework.stereotype.Service;
import pl.edu.shop.catalog.product.domain.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class OrderPricingServiceImpl implements OrderPricingService {

    public BigDecimal total(List<Product> products, Map<Long, Integer> qty) {
        BigDecimal total = BigDecimal.ZERO;
        for (Product product : products) {
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(qty.get(product.getId()))));
        }
        return total;
    }
}
