package com.ecommerce.store.service;

import com.ecommerce.store.exceptions.APIException;
import com.ecommerce.store.exceptions.ResourceNotFoundException;
import com.ecommerce.store.model.Category;
import com.ecommerce.store.payload.CategoryDTO;
import com.ecommerce.store.payload.CategoryResponse;
import com.ecommerce.store.repositories.CategoryRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public CategoryResponse getAllCategories(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        System.out.println(pageNumber);
        System.out.println(pageSize);
        Pageable pageDetails = PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Page<Category> categoryPage = categoryRepository.findAll(pageDetails);

        List<Category> listOfCategories = categoryPage.getContent();

        if (listOfCategories.isEmpty()) {
            throw new ResourceNotFoundException("categories", "in" ,"db" );
        }

        List<CategoryDTO> categoryDTOS = listOfCategories.stream().map(category -> modelMapper.map(category, CategoryDTO.class)).toList();

        CategoryResponse categoryResponse = new CategoryResponse();
        categoryResponse.setContent(categoryDTOS);
        categoryResponse.setPageNumber(categoryPage.getNumber());
        categoryResponse.setPageSize(categoryPage.getSize());
        categoryResponse.setTotalPages(categoryPage.getTotalPages());
        categoryResponse.setTotalElements(categoryPage.getTotalElements());
        categoryResponse.setLastPage(categoryPage.isLast());

        return categoryResponse;
    }

    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {

        Category category = modelMapper.map(categoryDTO, Category.class);

        Category savedCategory = categoryRepository.findByCategoryName(category.getCategoryName());
        if (savedCategory != null) {
            throw new APIException("Category with the name" + category.getCategoryName() + " already exists!");
        }
//        category.setCategoryId(nextId++);
//        categories.add(category);
        Category newCategory = categoryRepository.save(category);

        return modelMapper.map(newCategory, CategoryDTO.class);
    }

    @Override
    public CategoryDTO deleteCategory(Long categoryId) {

        Category category = categoryRepository.findById(categoryId).orElseThrow(
                () -> new ResourceNotFoundException("Category", "cetegoryId", categoryId)
        );

        categoryRepository.delete(category);

//        List<Category> categories = categoryRepository.findAll();
//
//        Category category = categories.stream().filter(category1 -> category1
//                .getCategoryId().equals(categoryId)).findFirst().orElseThrow(() -> new ResponseStatusException(
//                HttpStatus.NOT_FOUND, "Resource not found"
//        ));
//
////        categories.remove(category);
//
//        categoryRepository.delete(category);

        return modelMapper.map(category,CategoryDTO.class);
    }

    @Override
    public CategoryDTO updateCategory(CategoryDTO categoryDTO, Long categoryId) {
        Category category = modelMapper.map(categoryDTO, Category.class);
        Optional<Category> savedCategoryOptional = categoryRepository.findById(categoryId);

        Category saveCategory = savedCategoryOptional.orElseThrow(
                () -> new ResourceNotFoundException("Category", "cetegoryId", categoryId)
        );

        category.setCategoryId(categoryId);
        saveCategory = categoryRepository.save(category);
        return modelMapper.map(saveCategory, CategoryDTO.class);

//    Optional<Category> optionalCategory= categories.stream().filter(category1 -> category1.getCategoryId().equals(categoryId)).findFirst();
//    if(optionalCategory.isPresent()){
//        Category existingCategory = optionalCategory.get();
//        existingCategory.setCategoryName(category.getCategoryName());
//        Category savedCategory = categoryRepository.save(existingCategory);
//        return  existingCategory;
//    }else{
//        throw  new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource not found");
//        }
    }
}
