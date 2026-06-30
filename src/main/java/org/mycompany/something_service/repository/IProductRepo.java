package org.mycompany.something_service.repository;

import org.mycompany.something_service.dto.response.ProductRes;
import org.mycompany.something_service.entity.Product;
import org.mycompany.something_service.repository.specifications.ProductSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface IProductRepo extends JpaRepository<Product,Long> , JpaSpecificationExecutor<Product> {
    boolean existsByName(String name);

    @EntityGraph(attributePaths = {"category"})
    Page<Product> findAll(Specification<Product> productSpecification, Pageable pageable);

}
