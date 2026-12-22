package org.example.springbootintro.mapper;

import org.example.springbootintro.config.MapperConfig;
import org.example.springbootintro.dto.order.OrderItemResponseDto;
import org.example.springbootintro.model.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapperConfig.class)
public interface OrderItemMapper {

    @Mapping(source = "book.id", target = "bookId")
    OrderItemResponseDto toDto(OrderItem order);
}
