package com.aliakseis.taskmanagement.config;

import com.dropbox.core.DbxRequestConfig;
import com.dropbox.core.oauth.DbxCredential;
import com.dropbox.core.v2.DbxClientV2;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@EnableConfigurationProperties(DropboxProperties.class)
public class DropboxConfig {
    private static final String CLIENT_ID = "task-management-app";

    @Bean
    public DbxClientV2 dropboxClient(DropboxProperties properties) {
        DbxRequestConfig requestConfig = DbxRequestConfig.newBuilder(CLIENT_ID).build();
        if (properties.hasRefreshToken()) {
            DbxCredential credential = new DbxCredential(
                    "", 0L,
                    properties.refreshToken(),
                    properties.appKey(),
                    properties.appSecret());
            return new DbxClientV2(requestConfig, credential);
        }
        if (!properties.isConfigured()) {
            log.warn("Dropbox is not configured: attachments will be unavailable");
        }
        return new DbxClientV2(requestConfig,
                Objects.requireNonNullElse(properties.accessToken(), ""));
    }
}
