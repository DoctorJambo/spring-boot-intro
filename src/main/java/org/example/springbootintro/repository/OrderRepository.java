package org.example.springbootintro.repository;

import org.example.springbootintro.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT o FROM Order o JOIN o.user u WHERE u.id = :currentUserId")
    Page<Order> findAllByUserId(@Param("currentUserId") Long currentUserId, Pageable pageable);
}
