package org.example.springbootintro.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.springbootintro.dto.order.CreateOrderRequestDto;
import org.example.springbootintro.dto.order.OrderItemResponseDto;
import org.example.springbootintro.dto.order.OrderResponseDto;
import org.example.springbootintro.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Order management", description = "Endpoints for managing user's orders")
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "create order",
            description = "create a new order from the user's shopping cart")
    @ApiResponse(responseCode = "201", description = "Order successfully created")
    @ApiResponse(responseCode = "400", description = "Invalid request or empty shopping cart")
    @ApiResponse(responseCode = "404", description = "Shopping cart not found")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public OrderResponseDto createOrder(
            @RequestBody @Valid CreateOrderRequestDto createOrderRequestDto) {
        return orderService.save(createOrderRequestDto);
    }

    @Operation(summary = "get all orders", description = "retrieve current user's orders")
    @ApiResponse(responseCode = "200", description = "Orders successfully retrieved")
    @GetMapping
    public Page<OrderResponseDto> getAllOrders(
            @PageableDefault(sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return orderService.findAll(pageable);
    }

    @Operation(summary = "get order items",
            description = "retrieve items belonging to a specific order")
    @ApiResponse(responseCode = "200", description = "Order items successfully retrieved")
    @GetMapping("/{orderId}/items")
    public Page<OrderItemResponseDto> getItems(
            @PageableDefault(sort = "id", direction = Sort.Direction.ASC) Pageable pageable,
            @PathVariable Long orderId) {
        return orderService.getOrderItems(pageable, orderId);
    }

    @Operation(summary = "get order item details",
            description = "retrieve details of a specific item in an order")
    @ApiResponse(responseCode = "200", description = "Order item successfully retrieved")
    @ApiResponse(responseCode = "404", description = "Order item not found")
    @GetMapping("/{orderId}/items/{id}")
    public OrderItemResponseDto getItemDetails(
            @PathVariable Long orderId,
            @PathVariable Long id) {
        return orderService.getItemDetails(id, orderId);
    }
}
