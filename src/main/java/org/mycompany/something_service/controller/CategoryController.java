package org.mycompany.something_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.mycompany.something_service.dto.request.CategoryReq;
import org.mycompany.something_service.dto.response.CategoryRes;
import org.mycompany.something_service.dto.response.ApiResponse;
import org.mycompany.something_service.service.ICategotyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/category")
@RequiredArgsConstructor
public class CategoryController extends BaseController{
    private final ICategotyService categoryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryRes>>> index(){
        return success(categoryService.index());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<String>> addCategory(@RequestBody @Valid CategoryReq categoryReq) {
        categoryService.create(categoryReq);
        return success(null);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryRes>> updateCategory(@PathVariable("id") Long id,@RequestBody @Valid CategoryReq categoryReq) {
        categoryService.update(id,categoryReq);
        return success(null);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryRes>> deleteCategory(@PathVariable("id") Long id){
        categoryService.delete(id);
        return success(null);
    }
}
