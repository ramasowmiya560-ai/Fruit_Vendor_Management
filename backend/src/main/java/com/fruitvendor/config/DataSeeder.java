package com.fruitvendor.config;

import com.fruitvendor.entity.Category;
import com.fruitvendor.entity.Fruit;
import com.fruitvendor.repository.FruitRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

// Adds a few sample fruits the FIRST time the app starts (only if the fruits table is empty).
// You can delete this file if you do not want sample data.
@Component
public class DataSeeder implements CommandLineRunner {

    private final FruitRepository fruitRepository;

    public DataSeeder(FruitRepository fruitRepository) {
        this.fruitRepository = fruitRepository;
    }

    @Override
    public void run(String... args) {
        if (fruitRepository.count() > 0) return;
        add("Apple", Category.SEASONAL, "180", "50", "Crisp and sweet red apples");
        add("Banana", Category.TROPICAL, "60", "40", "Fresh ripe bananas");
        add("Mango", Category.TROPICAL, "150", "8", "Juicy Alphonso mangoes");
        add("Orange", Category.CITRUS, "90", "30", "Sweet and tangy oranges");
        add("Strawberry", Category.BERRIES, "320", "5", "Fresh strawberries");
        add("Watermelon", Category.MELON, "35", "60", "Cool and refreshing watermelon");
    }

    private void add(String name, Category category, String price, String qty, String description) {
        Fruit f = new Fruit();
        f.setName(name);
        f.setCategory(category);
        f.setPricePerKg(new BigDecimal(price));
        f.setQuantityKg(new BigDecimal(qty));
        f.setDescription(description);
        fruitRepository.save(f);
    }
}
