package org.mycompany.something_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.mycompany.something_service.dto.request.ProductReq;
import org.mycompany.something_service.dto.response.ApiResponse;
import org.mycompany.something_service.dto.response.ProductRes;
import org.mycompany.something_service.service.IProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/product")
@RequiredArgsConstructor
public class ProductController extends BaseController{
    private final IProductService  productService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProductRes>>> getListProduct(
        @PageableDefault(page = 0,size=10,sort = "name") Pageable pageable,
        @RequestParam(value = "name",required = false) String name,
        @RequestParam(value = "price",required = false) BigDecimal price,
        @RequestParam(value = "category",required = false) Long category
        ){
        //Sort sort= sortDir.equalsIgnoreCase("acs") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
//        code tường minh
//        Sort sort;
//        if(sortDir.equalsIgnoreCase("acs")){
//            sort = Sort.by(sortBy).ascending();
//        } else {
//            sort = Sort.by(sortBy).descending();
//        }
        //Pageable pageable= PageRequest.of(page,size,sort);
        return success(productService.getProducts(name,price,category,pageable));
    }

    //@PreAuthorize()
    @PostMapping
    public ResponseEntity<ApiResponse<ProductRes>> createProduct(@Valid @RequestBody ProductReq  productReq){
        productService.createProduct(productReq);
        return success(null);
    }
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductRes>> updateProduct(@PathVariable("id") Long id,@Valid @RequestBody ProductReq  productReq){
        productService.updateProduct(id,productReq);
        return success(null);
    }
    @DeleteMapping
    public ResponseEntity<ApiResponse<ProductRes>> deleteProduct(){
        return null;
    }
}
