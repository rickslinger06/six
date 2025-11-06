package com.six_service_files.service;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;

@Component
public interface FileService {

    public String storeFile(MultipartFile multipartFile, long userId) throws IOException;

    Path getFilePath(String fileName) throws IOException;
}
