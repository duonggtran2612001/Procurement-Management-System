package org.mycompany.something_service.dto.response;

import org.mycompany.something_service.enums.Role;

import java.util.Set;

public record UserRes(
         String userId,
         String fullName,
         String phone,
         String username,
         //String password,
         String email,
         Set<String> role,
         Boolean verified
         ) {
}
