package pl.edu.shop.order.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.shop.catalog.product.domain.Product;
import pl.edu.shop.catalog.product.repository.ProductRepository;
import pl.edu.shop.coupon.service.CouponService;
import pl.edu.shop.exception.BadRequestException;
import pl.edu.shop.exception.NotFoundException;
import pl.edu.shop.mail.MailService;
import pl.edu.shop.mail.MailTemplates;
import pl.edu.shop.order.domain.Order;
import pl.edu.shop.order.domain.OrderItem;
import pl.edu.shop.order.domain.OrderStatus;
import pl.edu.shop.order.dto.CreateOrderRequest;
import pl.edu.shop.order.dto.OrderListItemResponse;
import pl.edu.shop.order.dto.OrderResponse;
import pl.edu.shop.order.repository.OrderItemRepository;
import pl.edu.shop.order.repository.OrderRepository;
import pl.edu.shop.user.domain.User;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CouponService couponService;
    private final OrderPricingService orderPricingService;
    private final Clock clock;
    private final MailService mailService;

    @Transactional
    public OrderResponse createOrder(User user, CreateOrderRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) throw new BadRequestException("Empty order");

        Map<Long, Integer> qty = new HashMap<>();
        for (var it : request.getItems()) qty.put(it.getProductId(), it.getQuantity());

        List<Long> ids = request.getItems().stream().map(CreateOrderRequest.Item::getProductId).distinct().toList();

        // BLOKADA na stock
        List<Product> products = productRepository.findAllByIdForUpdate(ids);
        if (products.size() != ids.size()) throw new NotFoundException("Some products not found");

        // walidacja stock
        for (Product product : products) {
            int need = qty.get(product.getId());
            if (product.getStock() < need) {
                throw new BadRequestException("Not enough stock for productId=" + product.getId());
            }
        }

        BigDecimal total = orderPricingService.total(products, qty);

        BigDecimal discount = couponService.applyAndRedeem(request.getCouponCode(), total, user);
        BigDecimal finalTotal = total.subtract(discount);
        if (finalTotal.signum() < 0) finalTotal = BigDecimal.ZERO;

        // zapis order + snapshot items
        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.NEW);
        order.setTotal(total);
        order.setDiscount(discount);
        order.setFinalTotal(finalTotal);
        order.setCreatedAt(Instant.now(clock));

        order.setFullName(request.getFullName());
        order.setAddressLine1(request.getAddressLine1());
        order.setAddressLine2(request.getAddressLine2());
        order.setCity(request.getCity());
        order.setPostalCode(request.getPostalCode());
        order.setCountry(request.getCountry());

        orderRepository.save(order);

        for (Product product : products) {
            int q = qty.get(product.getId());

            // zmniejsz stock
            product.setStock(product.getStock() - q);

            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(product);
            oi.setNameSnapshot(product.getName());
            oi.setPriceSnapshot(product.getPrice());
            oi.setQuantity(q);
            order.getItems().add(oi);
        }

        // flush zapisów
        orderRepository.save(order);

        // mail (best-effort)
        mailService.sendHtml(user.getEmail(), "Order confirmation #" + order.getId(), MailTemplates.orderConfirmationHtml(order));

        return toResponse(order);
    }

    public List<OrderListItemResponse> listForUser(Long userId) {
        return orderRepository.findAllForUser(userId).stream()
                .map(o -> new OrderListItemResponse(o.getId(), o.getStatus(), o.getFinalTotal(), o.getCreatedAt()))
                .toList();
    }

    public OrderResponse getForUser(Long userId, Long orderId) {
        Order o = orderRepository.findByIdForUserWithItems(orderId, userId).orElseThrow(() -> new NotFoundException("Order not found"));
        return toResponse(o);
    }

    public List<OrderListItemResponse> adminList() {
        return orderRepository.findAll().stream()
                .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
                .map(o -> new OrderListItemResponse(o.getId(), o.getStatus(), o.getFinalTotal(), o.getCreatedAt()))
                .toList();
    }

    @Transactional
    public OrderResponse adminUpdateStatus(Long orderId, OrderStatus status) {
        Order o = orderRepository.findByIdWithItems(orderId).orElseThrow(() -> new NotFoundException("Order not found"));
        o.setStatus(status);
        orderRepository.save(o);
        return toResponse(o);
    }

    public boolean userPurchasedProduct(Long userId, Long productId) {
        return orderItemRepository.userPurchasedProduct(userId, productId);
    }

    private OrderResponse toResponse(Order order) {
        List<OrderResponse.Item> items = order.getItems().stream()
                .map(i -> new OrderResponse.Item(i.getProduct().getId(), i.getNameSnapshot(), i.getPriceSnapshot(), i.getQuantity()))
                .toList();

        return new OrderResponse(
                order.getId(), order.getStatus(), order.getTotal(), order.getDiscount(), order.getFinalTotal(), order.getCreatedAt(),
                order.getFullName(), order.getAddressLine1(), order.getAddressLine2(), order.getCity(), order.getPostalCode(), order.getCountry(),
                items
        );
    }

}
