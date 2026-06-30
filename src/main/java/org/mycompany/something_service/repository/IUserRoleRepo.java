package org.mycompany.something_service.repository;

import org.mycompany.something_service.entity.Role;
import org.mycompany.something_service.entity.User;
import org.mycompany.something_service.entity.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface IUserRoleRepo extends JpaRepository<UserRole,Long> {

    boolean existsByRoleId(Long id);
    @Query(
            """
                    SELECT CASE WHEN COUNT(ur) > 0 THEN true ELSE false END
                    FROM UserRole ur
                    WHERE ur.user = :user AND ur.role = :role AND ur.revoke = false
                    """
    )
    boolean existsByUserAndRole(@Param("user") User user, @Param("role") Role role);
    Page<User> findByRole(Role role, Pageable pageable);
    @Query(
            """
                    SELECT ur.role
                    FROM UserRole ur
                    WHERE ur.user = :user
                    AND ur.revoke = false
            """
    )
    Set<Role> findRolesByUser(@Param("user") User user);

    @Query(
            """
                     SELECT ur.role.id
                     FROM UserRole ur
                     WHERE ur.user = :user
                     AND ur.revoke = false
             """
    )
    Set<Long>  findRoleIdsByUser(@Param("user") User user);
}
