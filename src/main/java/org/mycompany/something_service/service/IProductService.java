package org.mycompany.something_service.service;

import org.mycompany.something_service.dto.request.ProductReq;
import org.mycompany.something_service.dto.response.ProductRes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface IProductService {
    Page<ProductRes> getProducts(String name, BigDecimal price, Long category, Pageable pageable);
    void createProduct(ProductReq productReq);
    void updateProduct(Long id,ProductReq productReq);
}
