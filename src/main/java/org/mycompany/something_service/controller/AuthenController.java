package org.mycompany.something_service.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.mycompany.something_service.dto.request.RegisterReq;
import org.mycompany.something_service.dto.request.UserLogIn;
import org.mycompany.something_service.dto.response.ApiResponse;
import org.mycompany.something_service.dto.response.LoginRes;
import org.mycompany.something_service.service.IAuthenService;
import org.mycompany.something_service.service.IVerificationTokenService;
import org.mycompany.something_service.service.Impl.AuthenService;
import org.mycompany.something_service.service.Impl.MicrosoftMailService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/v1/auth")
@RequiredArgsConstructor
public class AuthenController extends BaseController{
    private final IAuthenService authenService;
    private final HttpServletResponse httpServletResponse;

    //test
    private final MicrosoftMailService  microsoftMailService;

    private void setRefreshTokenCookie(String token,int maxAge){
        Cookie cookie = new Cookie("refreshToken", token);
        cookie.setHttpOnly(true);
        cookie.setSecure(false); // true nếu HTTPS
        cookie.setPath("/");
        cookie.setMaxAge(maxAge);

        httpServletResponse.addCookie(cookie);
    }



    @GetMapping("/test")
    public ResponseEntity<ApiResponse<String>> test(){
        authenService.testListener();
        return success("ok");
    }

    // login with oauth2
    @GetMapping("/{provider}/login")
    public void redirectTo3rdParty(@PathVariable String provider, HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.getSession().setAttribute("oauth2_context", "login");
        response.sendRedirect("/oauth2/authorization/"+provider);
    }

    @GetMapping("/OAuth2-Login")
//    public Object OAuth2Login(@AuthenticationPrincipal OAuth2User oAuth2User){
//        return oAuth2User.getAttributes();
//    }
    public ResponseEntity<ApiResponse<String>> OAuth2Login(@AuthenticationPrincipal OAuth2User oAuth2User,OAuth2AuthenticationToken authentication){

        String provider = authentication.getAuthorizedClientRegistrationId();
        LoginRes loginRes = authenService.handleOAuth2LoginSuccess(provider,oAuth2User);
        setRefreshTokenCookie(loginRes.refreshToken() ,
                (int) Duration.between(
                        LocalDateTime.now(),
                        loginRes.expireTime()
                ).getSeconds());

        return success("Token: "+ loginRes.accessToken());
    }
    @GetMapping("/OAuth2-Register")
    public ResponseEntity<ApiResponse<String>> OAuth2Register(
            @AuthenticationPrincipal OAuth2User oAuth2User,
            OAuth2AuthenticationToken authentication) {

        String provider = authentication.getAuthorizedClientRegistrationId();
        authenService.handleOAuth2RegisterSuccess(provider, oAuth2User);

        return success("Register successfully");
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(){
        authenService.logout();
        setRefreshTokenCookie(null,0);
        return success("Logout successful");
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<String>> login(@Valid @RequestBody UserLogIn userLogIn)
    {
        LoginRes loginRes = authenService.login(userLogIn);
        setRefreshTokenCookie(loginRes.refreshToken() ,
                (int) Duration.between(
                        LocalDateTime.now(),
                        loginRes.expireTime()
                ).getSeconds());

        return success("Token: "+ loginRes.accessToken());
    }

    @GetMapping("/{provider}/register")
    public void redirectToLogin(@PathVariable String provider,
                                HttpServletRequest request,
                                HttpServletResponse response) throws IOException {
        request.getSession().setAttribute("oauth2_context", "register");
        response.sendRedirect("/oauth2/authorization/" + provider);
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> register(@Valid @RequestBody RegisterReq req)
    {
        authenService.register(req);
        return success("Register successfully");
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<String>> refreshToken() {
        LoginRes loginRes = authenService.refreshAccessToken();

        setRefreshTokenCookie(loginRes.refreshToken(),
                (int) Duration.between(
                        LocalDateTime.now(),
                        loginRes.expireTime()
                ).getSeconds());

        return success("Token: "+ loginRes.accessToken());
    }


}
