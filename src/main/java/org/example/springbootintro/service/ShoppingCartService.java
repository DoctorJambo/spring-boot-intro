package org.example.springbootintro.service;

import org.example.springbootintro.dto.shoppingcart.AddCartItemRequestDto;
import org.example.springbootintro.dto.shoppingcart.ShoppingCartResponseDto;
import org.example.springbootintro.dto.shoppingcart.UpdateCartItemRequestDto;
import org.example.springbootintro.model.User;

public interface ShoppingCartService {
    ShoppingCartResponseDto getCart();

    ShoppingCartResponseDto addBook(AddCartItemRequestDto requestDto);

    ShoppingCartResponseDto updateQuantity(Long cartItemId, UpdateCartItemRequestDto requestDto);

    void deleteItem(Long cartItemId);

    void addUserToCart(User savedUser);
}
