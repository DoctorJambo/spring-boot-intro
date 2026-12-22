package org.example.springbootintro.dto.order;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateOrderItemRequestDto {
    private Long bookId;
    private int quantity;
}
