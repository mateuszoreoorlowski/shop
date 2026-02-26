package pl.edu.shop.order.service;

import pl.edu.shop.catalog.product.domain.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface OrderPricingService {

    BigDecimal total(List<Product> products, Map<Long, Integer> qty);
}
