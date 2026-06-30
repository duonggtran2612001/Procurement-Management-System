package org.mycompany.something_service.repository.specifications;

import jakarta.persistence.criteria.Predicate;
import org.mycompany.something_service.entity.User;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class UserSpecification {
    public static Specification<User> filterUser(String search,Boolean verified) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.equal(root.get("verified"), verified));

            if (search != null && !search.isBlank()) {
                List<Predicate> searchPredicates = new ArrayList<>();
                if (search.matches("\\d+")) {
                    searchPredicates.add(cb.equal(root.get("phone"), search));
                } else
                if (search.contains(" ")) {
                    //for(String k: search.split(" ")){
                    searchPredicates.add(cb.like(cb.lower(root.get("fullName")), "%"+search.toLowerCase()+"%"));
                    //}
                } else
                if (search.contains("@")) {
                    searchPredicates.add(cb.equal(cb.lower(root.get("email")), search.toLowerCase()));

                } else {
                    searchPredicates.add(
                            cb.like(
                                    cb.lower(root.get("fullName")),
                                    "%"+search.toLowerCase()+"%"
                            )
                    );

                    searchPredicates.add(
                            cb.like(
                                    cb.lower(root.get("email")),
                                    "%"+search.toLowerCase()+"%"
                            )
                    );
//                predicates.add(cb.or(
//                cb.like(cb.lower(root.get("fullName")), k),
//                cb.like(cb.lower(root.get("email")), k)));

                }

                predicates.add(cb.or(searchPredicates.toArray(new Predicate[0])));
        }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }}
