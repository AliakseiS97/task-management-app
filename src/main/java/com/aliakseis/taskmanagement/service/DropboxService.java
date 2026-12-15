package com.aliakseis.taskmanagement.service;

import java.io.InputStream;

public interface DropboxService {
    String upload(String path, InputStream content);

    byte[] download(String fileId);

    void delete(String fileId);
}
