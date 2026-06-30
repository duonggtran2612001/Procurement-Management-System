package org.mycompany.something_service.repository.specifications;

import jakarta.persistence.criteria.Predicate;
import org.mycompany.something_service.entity.Product;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


public class ProductSpecification {
    public static Specification<Product> filterProduct(String name, BigDecimal price, Long category) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if(StringUtils.hasText(name)){
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), "%"+name.toLowerCase()+"%"));
            }
            if(price != null){
            predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("price"), price));}

            if(category != null ){
                predicates.add(criteriaBuilder.equal(root.get("category").get("id"), +category));
            }
            // cast thằng predicate đầu tiên thành array rồi bỏ vảo
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        }
    }