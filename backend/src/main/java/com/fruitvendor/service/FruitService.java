package com.fruitvendor.service;

import com.fruitvendor.dto.FruitRequest;
import com.fruitvendor.dto.FruitResponse;
import com.fruitvendor.entity.Category;
import com.fruitvendor.entity.Fruit;
import com.fruitvendor.exception.DuplicateResourceException;
import com.fruitvendor.exception.InvalidOperationException;
import com.fruitvendor.exception.ResourceNotFoundException;
import com.fruitvendor.repository.FruitRepository;
import com.fruitvendor.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

// Business logic for fruits AND inventory (stock) management
@Service
public class FruitService {

    private final FruitRepository fruitRepository;
    private final OrderRepository orderRepository;
    private final BigDecimal lowStockThreshold;

    public FruitService(FruitRepository fruitRepository, OrderRepository orderRepository,
                        @Value("${inventory.low-stock-threshold}") BigDecimal lowStockThreshold) {
        this.fruitRepository = fruitRepository;
        this.orderRepository = orderRepository;
        this.lowStockThreshold = lowStockThreshold;
    }

    public FruitResponse addFruit(FruitRequest request) {
        if (fruitRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new DuplicateResourceException("A fruit named '" + request.name().trim() + "' already exists");
        }
        Fruit fruit = new Fruit();
        copyFields(fruit, request);
        return toResponse(fruitRepository.save(fruit));
    }

    // search and category are optional filters
    public List<FruitResponse> getFruits(String search, Category category) {
        return fruitRepository.findAll(Sort.by("name")).stream()
                .filter(f -> search == null || search.isBlank()
                        || f.getName().toLowerCase().contains(search.trim().toLowerCase()))
                .filter(f -> category == null || f.getCategory() == category)
                .map(this::toResponse)
                .toList();
    }

    public FruitResponse getFruit(Long id) {
        return toResponse(findFruit(id));
    }

    public FruitResponse updateFruit(Long id, FruitRequest request) {
        Fruit fruit = findFruit(id);
        // Block renaming to a name that another fruit already uses
        boolean nameChanged = !fruit.getName().equalsIgnoreCase(request.name().trim());
        if (nameChanged && fruitRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new DuplicateResourceException("A fruit named '" + request.name().trim() + "' already exists");
        }
        copyFields(fruit, request);
        return toResponse(fruitRepository.save(fruit));
    }

    public void deleteFruit(Long id) {
        Fruit fruit = findFruit(id);
        if (orderRepository.existsByItemsFruitId(id)) {
            throw new InvalidOperationException("This fruit is used in existing orders and cannot be deleted");
        }
        fruitRepository.delete(fruit);
    }

    // Inventory: set the stock to a new quantity
    public FruitResponse updateStock(Long id, BigDecimal newQuantity) {
        Fruit fruit = findFruit(id);
        fruit.setQuantityKg(newQuantity);
        return toResponse(fruitRepository.save(fruit));
    }

    // Inventory: fruits at or below the low-stock limit
    public List<FruitResponse> getLowStockFruits() {
        return fruitRepository.findAll(Sort.by("quantityKg")).stream()
                .map(this::toResponse)
                .filter(FruitResponse::lowStock)
                .toList();
    }

    private Fruit findFruit(Long id) {
        return fruitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fruit not found"));
    }

    private FruitResponse toResponse(Fruit fruit) {
        return FruitResponse.from(fruit, lowStockThreshold);
    }

    private void copyFields(Fruit fruit, FruitRequest r) {
        fruit.setName(r.name().trim());
        fruit.setCategory(r.category());
        fruit.setPricePerKg(r.pricePerKg());
        fruit.setQuantityKg(r.quantityKg());
        fruit.setDescription(r.description());
        // An empty image URL is saved as null
        fruit.setImageUrl(r.imageUrl() == null || r.imageUrl().isBlank() ? null : r.imageUrl().trim());
    }
}
