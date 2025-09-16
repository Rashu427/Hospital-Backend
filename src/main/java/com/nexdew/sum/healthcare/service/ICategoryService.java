package com.nexdew.sum.healthcare.service;

import com.nexdew.sum.healthcare.entity.Category;
import com.nexdew.sum.healthcare.model.request.CreateCategoryRequest;
import java.util.List;

public interface ICategoryService {

    String createCategory(CreateCategoryRequest createCategoryRequest);

    String updateCategory(CreateCategoryRequest createCategoryRequest);

    List<Category> getListOfCategory() ;

    Category getCategoryById(String categoryId) ;

    String deleteCategoryById(String categoryId);
}
