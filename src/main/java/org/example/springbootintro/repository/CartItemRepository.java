package org.example.springbootintro.repository;

import java.util.Optional;
import org.example.springbootintro.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByIdAndShoppingCartUserId(Long id, Long userId);
}
