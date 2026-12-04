package com.fruitvendor.repository;

import com.fruitvendor.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    // Newest orders first
    List<Order> findAllByOrderByOrderDateDescIdDesc();

    // True if any order contains this fruit (a fruit used in orders cannot be deleted)
    boolean existsByItemsFruitId(Long fruitId);
}
