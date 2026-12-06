package org.example.springbootintro.dto.shoppingcart;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddCartItemRequestDto {
    @NotNull
    @Positive
    private Long bookId;

    @NotNull
    @Positive
    private Integer quantity;
}
