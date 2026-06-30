package org.mycompany.something_service.repository;

import org.mycompany.something_service.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ICategoryRepo extends JpaRepository<Category,Long> {
    boolean existsByName(String name);
}
