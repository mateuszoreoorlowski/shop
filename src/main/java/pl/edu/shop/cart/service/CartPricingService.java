package pl.edu.shop.cart.service;

import pl.edu.shop.cart.dto.PriceCartRequest;
import pl.edu.shop.cart.dto.PriceCartResponse;

public interface CartPricingService {
    PriceCartResponse price(PriceCartRequest req);
}
