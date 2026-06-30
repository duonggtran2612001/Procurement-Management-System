package org.mycompany.something_service.service.Impl;

import lombok.RequiredArgsConstructor;
import org.mycompany.something_service.config.MicrosoftGraphProperties;
import org.mycompany.something_service.enums.ErrorCode;
import org.mycompany.something_service.exception.AppException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MicrosoftTokenService {

    private final RestClient restClient;
    private final MicrosoftGraphProperties graphProperties;

    private volatile String cachedToken;
    private volatile Instant expiresAt;

    public synchronized String getAccessToken(String senderKey) {
        if (cachedToken != null && expiresAt != null && Instant.now().isBefore(expiresAt)) {
            return cachedToken;
        }
        return fetchNewAccessToken(senderKey);
    }

    private String fetchNewAccessToken(String senderKey) {
        MicrosoftGraphProperties.ServiceConfig config = graphProperties.getService().get(senderKey);
        if (config == null) {
            throw new AppException(ErrorCode.NOT_FOUND,"Mail sender");
        }
        String url = "https://login.microsoftonline.com/" + config.getTenantId() + "/oauth2/v2.0/token";

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", config.getClientId());
        form.add("client_secret", config.getClientSecret());
        form.add("scope", "https://graph.microsoft.com/.default");
        form.add("grant_type", "client_credentials");

        Map<String, Object> response = restClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(Map.class);

        this.cachedToken = (String) response.get("access_token");
        Integer expiresIn = (Integer) response.get("expires_in");
        this.expiresAt = Instant.now().plusSeconds(expiresIn - 300); // buffer 5 phút

        return cachedToken;
    }
}
