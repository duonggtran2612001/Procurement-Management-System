package org.mycompany.something_service.service;

import org.mycompany.something_service.dto.request.RegisterReq;
import org.mycompany.something_service.dto.request.UserLogIn;
import org.mycompany.something_service.dto.response.LoginRes;
import org.springframework.security.oauth2.core.user.OAuth2User;


public interface IAuthenService {
    void register(RegisterReq req);
    LoginRes handleOAuth2LoginSuccess(String provider,OAuth2User oAuth2User);
    void handleOAuth2RegisterSuccess(String provider,OAuth2User oAuth2User);
    LoginRes login(UserLogIn userLogIn);
    void logout();
    void changePassword(String oldPassword, String newPassword);
    void forgotPassword(String email);

    void testListener();

    LoginRes refreshAccessToken();
}
