package org.mycompany.something_service.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/test/test-oauth")
public class OauthController extends BaseController{
    @GetMapping
    public Object testOauth(@AuthenticationPrincipal OAuth2User principal) {
        return principal.getAttributes();
    }
}
