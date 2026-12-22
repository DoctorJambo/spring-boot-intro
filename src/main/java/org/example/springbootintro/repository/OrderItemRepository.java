package org.example.springbootintro.repository;

import org.example.springbootintro.model.OrderItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("""
            SELECT oi
            FROM OrderItem oi
            JOIN oi.order o
            JOIN o.user u
            WHERE o.id = :orderId
            AND u.id = :userId
            """)
    Page<OrderItem> findAllByOrderIdAndUserId(
            @Param("orderId") Long orderId,
            @Param("userId") Long userId,
            Pageable pageable
    );

    @Query("""
            SELECT oi
            FROM OrderItem oi
            JOIN oi.order o
            JOIN o.user u
            WHERE oi.id = :id
            AND o.id = :orderId
            AND u.id = :userId
            """)
    Optional<OrderItem> findByIdAndOrderUserId(
            @Param("id") Long id,
            @Param("orderId") Long orderId,
            @Param("userId") Long userId
    );
}
