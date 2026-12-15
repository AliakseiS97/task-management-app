package com.aliakseis.taskmanagement.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

@ConfigurationProperties(prefix = "dropbox")
public record DropboxProperties(
        String appKey,
        String appSecret,
        String refreshToken,
        String accessToken
) {
    public boolean hasRefreshToken() {
        return StringUtils.hasText(appKey)
                && StringUtils.hasText(appSecret)
                && StringUtils.hasText(refreshToken);
    }

    public boolean isConfigured() {
        return hasRefreshToken() || StringUtils.hasText(accessToken);
    }
}
