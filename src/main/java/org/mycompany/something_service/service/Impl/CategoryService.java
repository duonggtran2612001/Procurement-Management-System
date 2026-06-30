package org.mycompany.something_service.service.Impl;

import lombok.RequiredArgsConstructor;
import org.mycompany.something_service.dto.request.CategoryReq;
import org.mycompany.something_service.dto.response.CategoryRes;
import org.mycompany.something_service.entity.Category;
import org.mycompany.something_service.exception.DuplicatedException;
import org.mycompany.something_service.enums.ErrorCode;
import org.mycompany.something_service.mapper.ICategoryMapper;
import org.mycompany.something_service.repository.ICategoryRepo;
import org.mycompany.something_service.service.ICategotyService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService implements ICategotyService {
    private final ICategoryRepo categoryRepo;
    private final ICategoryMapper categoryMapper;

    @Override
    public void create(CategoryReq categoryReq) {
    if (categoryRepo.existsByName(categoryReq.name()))  {
        throw new DuplicatedException(ErrorCode.DATA_DUPLICATED,List.of(categoryReq.name())); // Category name
    }
    try {
        categoryRepo.save(categoryMapper.toEntity(categoryReq));
    }catch (DataIntegrityViolationException ex) {
        throw new DataIntegrityViolationException(ex.getMessage());//Category
    }
    }

    @Override
    public void update(Long id, CategoryReq categoryReq) {
        Category category = categoryRepo.findById(id).orElseThrow(()-> new IllegalArgumentException("Category not found"));
        category.setName(categoryReq.name());
        category.setDescription(categoryReq.description());
        category.setIs_active(categoryReq.is_active());
        categoryRepo.save(category);
    }

    @Override
    public void delete(Long id) {
        if (!categoryRepo.existsById(id)){
            throw new IllegalArgumentException("Category not found");
        } else {
            categoryRepo.deleteById(id);
        }
    }

    @Override
    public List<CategoryRes> index() {
        List<Category> categories = categoryRepo.findAll();
        return categories.stream().map(categoryMapper::toResponse).toList();
    }
}
