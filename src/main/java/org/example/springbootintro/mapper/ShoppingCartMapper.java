package org.example.springbootintro.mapper;

import org.example.springbootintro.config.MapperConfig;
import org.example.springbootintro.dto.shoppingcart.ShoppingCartResponseDto;
import org.example.springbootintro.model.ShoppingCart;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapperConfig.class, uses = CartItemMapper.class)
public interface ShoppingCartMapper {
    @Mapping(source = "user.id", target = "userId")
    ShoppingCartResponseDto toDto(ShoppingCart shoppingCart);
}
