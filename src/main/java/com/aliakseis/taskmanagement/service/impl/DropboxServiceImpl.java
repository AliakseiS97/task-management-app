package com.aliakseis.taskmanagement.service.impl;

import com.aliakseis.taskmanagement.config.DropboxProperties;
import com.aliakseis.taskmanagement.exception.FileStorageException;
import com.aliakseis.taskmanagement.service.DropboxService;
import com.dropbox.core.DbxException;
import com.dropbox.core.v2.DbxClientV2;
import com.dropbox.core.v2.files.DeleteErrorException;
import com.dropbox.core.v2.files.FileMetadata;
import com.dropbox.core.v2.files.WriteMode;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class DropboxServiceImpl implements DropboxService {
    private final DbxClientV2 client;
    private final DropboxProperties properties;

    @Override
    public String upload(String path, InputStream content) {
        checkConfigured();
        try {
            FileMetadata metadata = client.files().uploadBuilder(path)
                    .withMode(WriteMode.ADD)
                    .withAutorename(true)
                    .uploadAndFinish(content);
            return metadata.getId();
        } catch (DbxException | IOException e) {
            throw storageError("upload", e);
        }
    }

    @Override
    public byte[] download(String fileId) {
        checkConfigured();
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            client.files().downloadBuilder(fileId).download(out);
            return out.toByteArray();
        } catch (DbxException | IOException e) {
            throw storageError("download", e);
        }
    }

    @Override
    public void delete(String fileId) {
        checkConfigured();
        try {
            client.files().deleteV2(fileId);
        } catch (DeleteErrorException e) {
            if (e.errorValue.isPathLookup() && e.errorValue.getPathLookupValue().isNotFound()) {
                log.warn("Dropbox file {} was already deleted", fileId);
                return;
            }
            throw storageError("delete", e);
        } catch (DbxException e) {
            throw storageError("delete", e);
        }
    }

    private void checkConfigured() {
        if (!properties.isConfigured()) {
            throw new FileStorageException(HttpStatus.SERVICE_UNAVAILABLE,
                    "File storage is not configured");
        }
    }

    private FileStorageException storageError(String operation, Exception e) {
        log.error("Dropbox {} failed", operation, e);
        return new FileStorageException(HttpStatus.BAD_GATEWAY,
                "File storage error: could not " + operation + " file", e);
    }
}
