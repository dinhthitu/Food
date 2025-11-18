package com.food.config;

import com.food.entity.Category;
import com.food.enums.Type;
import com.food.repository.CategoryRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class CategoryInit implements CommandLineRunner {
    CategoryRepository categoryRepository;

    @Override
    public void run(String... args) throws InterruptedException {

        if(categoryRepository.count() == 0){
            List<Category> defaults = List.of(
                    Category.builder()
                            .type(Type.VEG)
                            .displayName("Vegetable")
                            .build(),
                    Category.builder()
                            .type(Type.NON_VEG)
                            .displayName("Non Vegetable")
                            .build(),
                    Category.builder()
                            .type(Type.DRINK)
                            .displayName("Drink")
                            .build(),
                    Category.builder()
                            .type(Type.CAKE)
                            .displayName("Cake")
                            .build()
            );
            categoryRepository.saveAll(defaults);

        }
    }
}
