package org.example.springbootintro.service;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.springbootintro.dto.shoppingcart.AddCartItemRequestDto;
import org.example.springbootintro.dto.shoppingcart.ShoppingCartResponseDto;
import org.example.springbootintro.dto.shoppingcart.UpdateCartItemRequestDto;
import org.example.springbootintro.exception.EntityNotFoundException;
import org.example.springbootintro.mapper.CartItemMapper;
import org.example.springbootintro.mapper.ShoppingCartMapper;
import org.example.springbootintro.model.Book;
import org.example.springbootintro.model.CartItem;
import org.example.springbootintro.model.ShoppingCart;
import org.example.springbootintro.model.User;
import org.example.springbootintro.repository.BookRepository;
import org.example.springbootintro.repository.CartItemRepository;
import org.example.springbootintro.repository.ShoppingCartRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@Service
@RequiredArgsConstructor
public class ShoppingCartServiceImpl implements ShoppingCartService {
    private final ShoppingCartRepository shoppingCartRepository;
    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;
    private final ShoppingCartMapper shoppingCartMapper;
    private final CartItemMapper cartItemMapper;

    @Transactional(readOnly = true)
    @Override
    public ShoppingCartResponseDto getCart() {
        Long userId = getCurrentUserId();
        ShoppingCart shoppingCart = shoppingCartRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Can't find shopping cart for user with id: " + userId));

        ShoppingCartResponseDto responseDto = shoppingCartMapper.toDto(shoppingCart);
        return responseDto;
    }

    @Override
    public ShoppingCartResponseDto addBook(AddCartItemRequestDto requestDto) {
        Long userId = getCurrentUserId();
        ShoppingCart shoppingCart = shoppingCartRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Can't find shopping cart for user with id: " + userId));

        Long bookId = requestDto.getBookId();
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Can't find book by id: " + bookId));

        Optional<CartItem> existingItem = shoppingCart.getCartItems().stream()
                .filter(item -> item.getBook().getId().equals(bookId))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem cartItem = existingItem.get();
            int newQuantity = cartItem.getQuantity() + requestDto.getQuantity();
            cartItem.setQuantity(newQuantity);
        } else {
            CartItem cartItem = cartItemMapper.toModel(requestDto);
            cartItem.setBook(book);
            cartItem.setShoppingCart(shoppingCart);
            CartItem savedItem = cartItemRepository.save(cartItem);
            shoppingCart.getCartItems().add(savedItem);
        }

        ShoppingCartResponseDto responseDto = shoppingCartMapper.toDto(shoppingCart);
        return responseDto;
    }

    @Override
    public ShoppingCartResponseDto updateQuantity(
            Long cartItemId,
            UpdateCartItemRequestDto requestDto
    ) {
        Long userId = getCurrentUserId();
        CartItem cartItem = cartItemRepository.findByIdAndShoppingCartUserId(cartItemId, userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Can't find cart item by id: " + cartItemId));

        Integer newQuantity = requestDto.getQuantity();
        cartItem.setQuantity(newQuantity);
        cartItemRepository.save(cartItem);

        ShoppingCartResponseDto responseDto = getCart();
        return responseDto;
    }

    @Override
    public void deleteItem(Long cartItemId) {
        Long userId = getCurrentUserId();
        CartItem cartItem = cartItemRepository.findByIdAndShoppingCartUserId(cartItemId, userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Can't find cart item by id: " + cartItemId));

        cartItemRepository.delete(cartItem);
    }

    @Override
    public void addUserToCart(User savedUser) {
        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setUser(savedUser);
        shoppingCartRepository.save(shoppingCart);
    }

    private Long getCurrentUserId() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = user.getId();
        return userId;
    }
}
