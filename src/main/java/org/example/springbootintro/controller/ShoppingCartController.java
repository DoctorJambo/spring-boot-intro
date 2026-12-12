package org.example.springbootintro.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.springbootintro.dto.shoppingcart.AddCartItemRequestDto;
import org.example.springbootintro.dto.shoppingcart.ShoppingCartResponseDto;
import org.example.springbootintro.dto.shoppingcart.UpdateCartItemRequestDto;
import org.example.springbootintro.service.ShoppingCartService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Shopping cart management", description = "Endpoints for managing user's cart")
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
@RestController
@RequestMapping("/cart")
public class ShoppingCartController {
    private final ShoppingCartService shoppingCartService;

    @Operation(summary = "get cart", description = "retrieve current user's shopping cart")
    @ApiResponse(responseCode = "200", description = "Shopping cart found")
    @GetMapping
    public ShoppingCartResponseDto getCart() {
        return shoppingCartService.getCart();
    }

    @Operation(summary = "add book", description = "add a book to the shopping cart")
    @ApiResponse(responseCode = "201", description = "Book added to the cart")
    @ApiResponse(responseCode = "400", description = "wrong request params")
    @ApiResponse(responseCode = "404", description = "Book not found")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public ShoppingCartResponseDto addBook(@RequestBody @Valid AddCartItemRequestDto requestDto) {
        return shoppingCartService.addBook(requestDto);
    }

    @Operation(summary = "update quantity", description = "update books quantity in the cart")
    @ApiResponse(responseCode = "200", description = "Quantity updated")
    @ApiResponse(responseCode = "400", description = "wrong request params")
    @ApiResponse(responseCode = "404", description = "Cart item not found")
    @PutMapping("/items/{cartItemId}")
    public ShoppingCartResponseDto updateQuantity(
            @PathVariable Long cartItemId,
            @RequestBody @Valid UpdateCartItemRequestDto requestDto
    ) {
        return shoppingCartService.updateQuantity(cartItemId, requestDto);
    }

    @Operation(summary = "remove book", description = "remove a book from the shopping cart")
    @ApiResponse(responseCode = "204", description = "Cart item removed")
    @ApiResponse(responseCode = "404", description = "Cart item not found")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/items/{cartItemId}")
    public void deleteItem(@PathVariable Long cartItemId) {
        shoppingCartService.deleteItem(cartItemId);
    }
}
