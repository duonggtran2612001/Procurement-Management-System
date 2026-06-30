package org.mycompany.something_service.dto.response;

public record CategoryRes(
        Long id,
        String name,
        String description,
        Boolean is_active,
        String slug,
        String image_url
//        ,
//        Category parent

) {
}
