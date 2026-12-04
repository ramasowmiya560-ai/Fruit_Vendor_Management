package com.fruitvendor.controller;

import com.fruitvendor.dto.FruitRequest;
import com.fruitvendor.dto.FruitResponse;
import com.fruitvendor.dto.StockUpdateRequest;
import com.fruitvendor.entity.Category;
import com.fruitvendor.service.FruitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fruits")
public class FruitController {

    private final FruitService fruitService;

    public FruitController(FruitService fruitService) {
        this.fruitService = fruitService;
    }

    // POST /api/fruits
    @PostMapping
    public ResponseEntity<FruitResponse> add(@Valid @RequestBody FruitRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fruitService.addFruit(request));
    }

    // GET /api/fruits                          -> all fruits
    // GET /api/fruits?search=app&category=TROPICAL  -> search by name and/or filter by category
    @GetMapping
    public List<FruitResponse> getAll(@RequestParam(required = false) String search,
                                      @RequestParam(required = false) Category category) {
        return fruitService.getFruits(search, category);
    }

    // GET /api/fruits/low-stock
    @GetMapping("/low-stock")
    public List<FruitResponse> getLowStock() {
        return fruitService.getLowStockFruits();
    }

    // GET /api/fruits/3
    @GetMapping("/{id}")
    public FruitResponse getOne(@PathVariable Long id) {
        return fruitService.getFruit(id);
    }

    // PUT /api/fruits/3
    @PutMapping("/{id}")
    public FruitResponse update(@PathVariable Long id, @Valid @RequestBody FruitRequest request) {
        return fruitService.updateFruit(id, request);
    }

    // PATCH /api/fruits/3/stock   body: {"quantityKg": 25}
    @PatchMapping("/{id}/stock")
    public FruitResponse updateStock(@PathVariable Long id, @Valid @RequestBody StockUpdateRequest request) {
        return fruitService.updateStock(id, request.quantityKg());
    }

    // DELETE /api/fruits/3
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        fruitService.deleteFruit(id);
        return ResponseEntity.noContent().build();
    }
}
