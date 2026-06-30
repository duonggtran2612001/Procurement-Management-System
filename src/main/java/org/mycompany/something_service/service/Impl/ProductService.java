package org.mycompany.something_service.service.Impl;

import lombok.RequiredArgsConstructor;
import org.mycompany.something_service.dto.request.ProductReq;
import org.mycompany.something_service.dto.response.ProductRes;
import org.mycompany.something_service.entity.Category;
import org.mycompany.something_service.entity.Product;
import org.mycompany.something_service.exception.AppException;
import org.mycompany.something_service.exception.DuplicatedException;
import org.mycompany.something_service.enums.ErrorCode;
import org.mycompany.something_service.mapper.IProductMapper;
import org.mycompany.something_service.repository.ICategoryRepo;
import org.mycompany.something_service.repository.IProductRepo;
import org.mycompany.something_service.repository.specifications.ProductSpecification;
import org.mycompany.something_service.service.IProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService implements IProductService {
    private final IProductRepo productRepo;
    private final ICategoryRepo categoryRepo;
    private final IProductMapper productMapper;
    @Override
    public Page<ProductRes> getProducts(String name, BigDecimal price, Long category, Pageable pageable) {
        //Page<Product> products = productRepo.findAll(pageable);
        Page<Product> products = productRepo.findAll(ProductSpecification.filterProduct(name, price, category), pageable);
        return products.map(product ->  productMapper.toProductRes(product));
    }



    public void createProduct(ProductReq productReq) {
        if (productRepo.existsByName(productReq.name())){
            throw new DuplicatedException(ErrorCode.DATA_DUPLICATED, List.of(productReq.name())); //productReq.name()
        }
        Category category = categoryRepo.findById(productReq.category_id())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        Product product = productMapper.toEntity(productReq);

        product.setCategory(category);
        productRepo.save(product);
    }

    @Override
    public void updateProduct(Long id, ProductReq productReq) {
        if (!productRepo.existsById(id)){
            throw new AppException(ErrorCode.NOT_FOUND,"Product");
        }
        Category category = categoryRepo.findById(productReq.category_id())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        Product product = productMapper.toEntity(productReq);
        product.setCategory(category);
        productRepo.save(product);

    }
}
