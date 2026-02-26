package pl.edu.shop.order.service;

import pl.edu.shop.order.domain.OrderStatus;
import pl.edu.shop.order.dto.CreateOrderRequest;
import pl.edu.shop.order.dto.OrderListItemResponse;
import pl.edu.shop.order.dto.OrderResponse;
import pl.edu.shop.user.domain.User;

import java.util.List;

public interface OrderService {

    OrderResponse createOrder(User user, CreateOrderRequest request);

    List<OrderListItemResponse> listForUser(Long userId);

    OrderResponse getForUser(Long userId, Long orderId);

    List<OrderListItemResponse> adminList();

    OrderResponse adminUpdateStatus(Long orderId, OrderStatus status);

    boolean userPurchasedProduct(Long userId, Long productId);
}
