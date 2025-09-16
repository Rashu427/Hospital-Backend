package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.entity.Category;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.request.CreateCategoryRequest;
import com.nexdew.sum.healthcare.repository.CategoryRepository;
import com.nexdew.sum.healthcare.service.ICategoryService;
import com.nexdew.sum.healthcare.util.HealthCareUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CategoryService implements ICategoryService {
    private final CategoryRepository categoryRepository;

    @Override
    public String createCategory(CreateCategoryRequest createCategoryRequest) {
        String uniqueId = HealthCareUtils.createUniqueId(createCategoryRequest.getDesc() + new Date() + UUID.randomUUID());
        Category category = Category.builder()
                .id(uniqueId)
                .type(createCategoryRequest.getType())
                .code(createCategoryRequest.getCode())
                .desc(createCategoryRequest.getDesc())
                .createdAt(Calendar.getInstance().getTime())
                .updatedAt(Calendar.getInstance().getTime())
                .status(true)
                .build();
        categoryRepository.save(category);
        return uniqueId;
    }

    @Override
    public String updateCategory(CreateCategoryRequest category){

        Optional<Category> catId = this.categoryRepository.findById(category.getCatId());
        if (catId.isPresent()) {
            Category cat = catId.get();
            cat.setUpdatedAt(Calendar.getInstance().getTime());
            cat.setCode(category.getCode());
            cat.setDesc(category.getDesc());
            cat.setType(category.getType());
            cat.setStatus(true);
            this.categoryRepository.save(cat);
        } else {
            throw new ResourceNotFoundExeception("category id not found");
        }
        return category.getCatId();
    }


    @Override
    public List<Category> getListOfCategory() {
        return  categoryRepository.findAllByStatus(true);
    }

    @Override
    public Category getCategoryById(String categoryId) {
        Optional<Category> cid = categoryRepository.findById(categoryId);
        if (cid.isPresent()) {
            Category category = cid.get();
            if (category.isStatus()) {
                return category;
            } else {
                throw new ResourceNotFoundExeception("category id is not found");
            }
        } else {
            throw new ResourceNotFoundExeception("category id is not found");
        }
    }

    @Override
    @Transactional
    public String deleteCategoryById(String categoryId){
        this.categoryRepository.softDelete(categoryId);
        return categoryId;
    }
}
