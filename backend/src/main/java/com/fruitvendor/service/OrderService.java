package com.fruitvendor.service;

import com.fruitvendor.dto.OrderItemRequest;
import com.fruitvendor.dto.OrderRequest;
import com.fruitvendor.dto.OrderResponse;
import com.fruitvendor.entity.Fruit;
import com.fruitvendor.entity.Order;
import com.fruitvendor.entity.OrderItem;
import com.fruitvendor.entity.OrderStatus;
import com.fruitvendor.exception.InsufficientStockException;
import com.fruitvendor.exception.InvalidOperationException;
import com.fruitvendor.exception.ResourceNotFoundException;
import com.fruitvendor.repository.FruitRepository;
import com.fruitvendor.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

// Order rules:
//  - New order = PENDING (stock does not change)
//  - Update is allowed only while PENDING
//  - Confirm = checks stock, then reduces stock
//  - Cancel  = if the order was CONFIRMED, stock is given back
// @Transactional means: if anything fails, ALL database changes of that method are undone.
@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final FruitRepository fruitRepository;

    public OrderService(OrderRepository orderRepository, FruitRepository fruitRepository) {
        this.orderRepository = orderRepository;
        this.fruitRepository = fruitRepository;
    }

    public OrderResponse createOrder(OrderRequest request) {
        Order order = new Order();
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);
        fillOrder(order, request);
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrders(OrderStatus status) {
        return orderRepository.findAllByOrderByOrderDateDescIdDesc().stream()
                .filter(o -> status == null || o.getStatus() == status)
                .map(OrderResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id) {
        return OrderResponse.from(findOrder(id));
    }

    public OrderResponse updateOrder(Long id, OrderRequest request) {
        Order order = findOrder(id);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new InvalidOperationException("Only PENDING orders can be edited");
        }
        fillOrder(order, request);
        return OrderResponse.from(orderRepository.save(order));
    }

    public OrderResponse confirmOrder(Long id) {
        Order order = findOrder(id);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new InvalidOperationException("Only PENDING orders can be confirmed");
        }
        // Check the stock and reduce it, fruit by fruit.
        // If one fruit has too little stock we throw an error and the transaction undoes everything.
        for (OrderItem item : order.getItems()) {
            Fruit fruit = item.getFruit();
            if (fruit.getQuantityKg().compareTo(item.getQuantityKg()) < 0) {
                throw new InsufficientStockException("Not enough stock for " + fruit.getName()
                        + ". Available: " + fruit.getQuantityKg() + " kg, needed: " + item.getQuantityKg() + " kg");
            }
            fruit.setQuantityKg(fruit.getQuantityKg().subtract(item.getQuantityKg()));
            fruitRepository.save(fruit);
        }
        order.setStatus(OrderStatus.CONFIRMED);
        return OrderResponse.from(orderRepository.save(order));
    }

    public OrderResponse cancelOrder(Long id) {
        Order order = findOrder(id);
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOperationException("Order is already cancelled");
        }
        // A confirmed order already reduced the stock, so give it back
        if (order.getStatus() == OrderStatus.CONFIRMED) {
            for (OrderItem item : order.getItems()) {
                Fruit fruit = item.getFruit();
                fruit.setQuantityKg(fruit.getQuantityKg().add(item.getQuantityKg()));
                fruitRepository.save(fruit);
            }
        }
        order.setStatus(OrderStatus.CANCELLED);
        return OrderResponse.from(orderRepository.save(order));
    }

    private Order findOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
    }

    // Used by create AND update: sets customer details, rebuilds the items and calculates the total
    private void fillOrder(Order order, OrderRequest request) {
        order.setCustomerName(request.customerName().trim());
        order.setCustomerPhone(request.customerPhone());

        order.getItems().clear();   // remove old items (orphanRemoval deletes them from the database)
        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.items()) {
            Fruit fruit = fruitRepository.findById(itemRequest.fruitId())
                    .orElseThrow(() -> new ResourceNotFoundException("Fruit not found (id " + itemRequest.fruitId() + ")"));

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setFruit(fruit);
            item.setQuantityKg(itemRequest.quantityKg());
            item.setPricePerKg(fruit.getPricePerKg());   // copy the price at this moment
            BigDecimal subtotal = fruit.getPricePerKg().multiply(itemRequest.quantityKg())
                    .setScale(2, RoundingMode.HALF_UP);
            item.setSubtotal(subtotal);

            order.getItems().add(item);
            total = total.add(subtotal);
        }
        order.setTotalAmount(total);
    }
}
