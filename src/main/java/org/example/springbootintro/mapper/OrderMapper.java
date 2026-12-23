package org.example.springbootintro.mapper;

import org.example.springbootintro.config.MapperConfig;
import org.example.springbootintro.dto.order.CreateOrderRequestDto;
import org.example.springbootintro.dto.order.OrderResponseDto;
import org.example.springbootintro.model.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapperConfig.class, uses = OrderItemMapper.class)
public interface OrderMapper {

    Order toModel(CreateOrderRequestDto createOrderRequestDto);

    @Mapping(source = "user.id", target = "userId")
    OrderResponseDto toDto(Order order);
}
