package com.nexdew.sum.healthcare.controller;


import com.nexdew.sum.healthcare.entity.Category;
import com.nexdew.sum.healthcare.model.request.CreateCategoryRequest;
import com.nexdew.sum.healthcare.service.ICategoryService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.security.NoSuchAlgorithmException;
import java.util.List;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping(value = "/category")
public class CategoryController {

    private final ICategoryService categoryService;

    @PostMapping(value = "/create")
    public ResponseEntity<ApiResponse> createCategory(@RequestBody @Valid CreateCategoryRequest createCategoryRequest) throws NoSuchAlgorithmException {
        log.info("create a new category");
        String categoryId = categoryService.createCategory(createCategoryRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Category saved successfully", categoryId),
                HttpStatus.CREATED);
    }

    @GetMapping(value = "/get")
    public ResponseEntity<ApiResponse> getAllCategory() throws Exception {
        log.info("get list of category");
        List<Category> listOfCategory = categoryService.getListOfCategory();
        if (listOfCategory.isEmpty()) {
            return new ResponseEntity<>(new ApiResponse(HttpStatus.NO_CONTENT, "No category found", null),
                    HttpStatus.OK);
        }
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "List of categories", listOfCategory),
                HttpStatus.OK);
    }

    @GetMapping(value = "/{categoryId}")
    public ResponseEntity<ApiResponse> getCategory(@PathVariable String categoryId) throws Exception {
        log.info("get category by id");
        Category category = categoryService.getCategoryById(categoryId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "category", category),
                HttpStatus.OK);
    }

    @PutMapping(value = "/update/{id}")
    public ResponseEntity<ApiResponse> updateCategory(@RequestBody CreateCategoryRequest category, @PathVariable String id) throws Exception {
        log.info("update a category");
        category.setCatId(id);
        String categoryId = categoryService.updateCategory(category);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Category Updated", categoryId),
                HttpStatus.OK);
    }

    @DeleteMapping(value = "/{categoryId}")
    public ResponseEntity<ApiResponse> deleteCategory(@PathVariable String categoryId) throws Exception {
        log.info("delete category by id");
        String message = categoryService.deleteCategoryById(categoryId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Category deleted", message),
                HttpStatus.OK);
    }


}
