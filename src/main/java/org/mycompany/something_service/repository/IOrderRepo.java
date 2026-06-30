package org.mycompany.something_service.repository;

import org.mycompany.something_service.entity.Order;
import org.mycompany.something_service.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface IOrderRepo extends JpaRepository<Order,Long> {
    @Query("""
            SELECT o from Order o
            JOIN o.status s
            """)
    Page<Order> findAll( Pageable pageable);

}
