package org.example.springbootintro.service;

import org.example.springbootintro.dto.order.CreateOrderRequestDto;
import org.example.springbootintro.dto.order.OrderItemResponseDto;
import org.example.springbootintro.dto.order.OrderResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {
    OrderResponseDto save(CreateOrderRequestDto createOrderRequestDto);

    Page<OrderResponseDto> findAll(Pageable pageable);

    Page<OrderItemResponseDto> getOrderItems(Pageable pageable, Long orderId);

    OrderItemResponseDto getItemDetails(Long id, Long orderId);
}
