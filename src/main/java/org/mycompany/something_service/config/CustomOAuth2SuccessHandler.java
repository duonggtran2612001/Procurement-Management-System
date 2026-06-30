package org.mycompany.something_service.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomOAuth2SuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        String context = (String) request.getSession().getAttribute("oauth2_context");
        request.getSession().removeAttribute("oauth2_context"); // cleanup

        if ("register".equals(context)) {
            response.sendRedirect("/api/v1/auth/OAuth2-Register");
        } else {
            response.sendRedirect("/api/v1/auth/OAuth2-Login");
        }
    }
}