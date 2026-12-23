package org.example.springbootintro.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.example.springbootintro.dto.order.CreateOrderRequestDto;
import org.example.springbootintro.dto.order.OrderItemResponseDto;
import org.example.springbootintro.dto.order.OrderResponseDto;
import org.example.springbootintro.exception.EntityNotFoundException;
import org.example.springbootintro.exception.OrderProcessingException;
import org.example.springbootintro.mapper.OrderItemMapper;
import org.example.springbootintro.mapper.OrderMapper;
import org.example.springbootintro.model.CartItem;
import org.example.springbootintro.model.Order;
import org.example.springbootintro.model.OrderItem;
import org.example.springbootintro.model.ShoppingCart;
import org.example.springbootintro.model.User;
import org.example.springbootintro.repository.CartItemRepository;
import org.example.springbootintro.repository.OrderItemRepository;
import org.example.springbootintro.repository.OrderRepository;
import org.example.springbootintro.repository.ShoppingCartRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Transactional
@Service
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ShoppingCartRepository shoppingCartRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;

    @Override
    public OrderResponseDto save(CreateOrderRequestDto createOrderRequestDto) {
        Long userId = getCurrentUserId();

        ShoppingCart shoppingCart = shoppingCartRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Can't find shopping cart for user with id: " + userId));

        if (shoppingCart.getCartItems().isEmpty()) {
            throw new OrderProcessingException("Shopping cart: " + shoppingCart + " is empty");
        }

        Order order = orderMapper.toModel(createOrderRequestDto);

        order.setOrderDate(LocalDateTime.now());
        order.setStatus(Order.Status.PROCESSING);
        order.setUser(shoppingCart.getUser());
        order.setTotal(BigDecimal.ZERO);

        Order savedOrder = orderRepository.save(order);

        Set<CartItem> cartItems = shoppingCart.getCartItems();

        BigDecimal totalSum = BigDecimal.ZERO;
        Set<OrderItem> orderItems = new HashSet<>();

        for (CartItem item : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setBook(item.getBook());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPrice(item.getBook().getPrice());
            orderItem.setOrder(savedOrder);

            orderItems.add(orderItem);

            totalSum = totalSum.add(item.getBook().getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        orderItemRepository.saveAll(orderItems);

        savedOrder.setTotal(totalSum);
        savedOrder.setOrderItems(orderItems);

        cartItemRepository.deleteAll(shoppingCart.getCartItems());
        return orderMapper.toDto(savedOrder);
    }

    @Override
    public Page<OrderResponseDto> findAll(Pageable pageable) {
        Long userId = getCurrentUserId();
        return orderRepository.findAllByUserId(userId, pageable)
                .map(e -> orderMapper.toDto(e));
    }

    @Override
    public Page<OrderItemResponseDto> getOrderItems(Pageable pageable, Long orderId) {
        Long userId = getCurrentUserId();
        return orderItemRepository.findAllByOrderIdAndUserId(orderId, userId, pageable)
                .map(item -> orderItemMapper.toDto(item));
    }

    @Override
    public OrderItemResponseDto getItemDetails(Long id, Long orderId) {
        Long userId = getCurrentUserId();
        OrderItem orderItem = orderItemRepository.findByIdAndOrderUserId(id, orderId, userId)
                .orElseThrow(() -> new EntityNotFoundException("can't find item by id: "
                        + id + " and orderId: " + orderId));
        return orderItemMapper.toDto(orderItem);
    }

    private Long getCurrentUserId() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = user.getId();
        return userId;
    }
}
