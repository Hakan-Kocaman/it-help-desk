package com.hakan.webproject.application.category;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService _categoryService;

    @GetMapping
    public void GetCategories(){

    }
    @PostMapping
    public void AddCategory(){

    }
    @PutMapping("/{categoryId}")
    public void EditCategory(@PathVariable UUID categoryId){

    }
    @DeleteMapping("/{categoryId}")
    public void DeleteCategory(@PathVariable UUID categoryId){

    }
}
