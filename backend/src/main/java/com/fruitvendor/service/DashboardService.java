package com.fruitvendor.service;

import com.fruitvendor.dto.DashboardResponse;
import com.fruitvendor.entity.Fruit;
import com.fruitvendor.entity.Order;
import com.fruitvendor.entity.OrderStatus;
import com.fruitvendor.repository.FruitRepository;
import com.fruitvendor.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DashboardService {

    private final FruitRepository fruitRepository;
    private final OrderRepository orderRepository;
    private final FruitService fruitService;

    public DashboardService(FruitRepository fruitRepository, OrderRepository orderRepository, FruitService fruitService) {
        this.fruitRepository = fruitRepository;
        this.orderRepository = orderRepository;
        this.fruitService = fruitService;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard() {
        List<Fruit> fruits = fruitRepository.findAll();

        // Total stock of all fruits (kg)
        BigDecimal totalStock = BigDecimal.ZERO;
        for (Fruit f : fruits) {
            totalStock = totalStock.add(f.getQuantityKg());
        }

        // Sales total = only CONFIRMED orders
        BigDecimal sales = BigDecimal.ZERO;
        for (Order o : orderRepository.findAll()) {
            if (o.getStatus() == OrderStatus.CONFIRMED) {
                sales = sales.add(o.getTotalAmount());
            }
        }

        return new DashboardResponse(fruits.size(), totalStock, orderRepository.count(),
                sales, fruitService.getLowStockFruits());
    }
}
