package com.fruitvendor.repository;

import com.fruitvendor.entity.Fruit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FruitRepository extends JpaRepository<Fruit, Long> {
    // Used to stop two fruits with the same name
    boolean existsByNameIgnoreCase(String name);
}
