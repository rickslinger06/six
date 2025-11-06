package com.six_service_files.controller;

import com.six_service_files.client.IdentityClient;
import com.six_service_files.service.FileService;
import lombok.AllArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@RestController
public class FileController {
    private final FileService fileService;
    private final IdentityClient IdentityClient;

    public FileController(FileService fileService, IdentityClient identityClient) {
        this.fileService = fileService;
        IdentityClient = identityClient;
    }



    @PostMapping("/api/files/storeFile")
    public ResponseEntity<String> storeFile(@RequestParam("file") MultipartFile file,
                                            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized: Missing or invalid Authorization header");
            }
            String token = authHeader.substring(7);
            Long userId = IdentityClient.getUserByUsername(token).block();
            String storedFileName = fileService.storeFile(file,userId);
            return ResponseEntity.ok("File stored successfully: " + storedFileName);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Failed to store file: " + e.getMessage());
        }
    }

    @GetMapping("/api/files/download/{fileName}")
    public ResponseEntity<InputStreamResource> downloadFile(@PathVariable String fileName,
                                                            @RequestHeader(value = "Authorization", required = false) String authHeader) throws IOException {
        try{
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).build();
            }
            String token = authHeader.substring(7);
            IdentityClient.getUserByUsername(token).block();
            Path filePath = fileService.getFilePath(fileName);
            InputStreamResource resource = new InputStreamResource(Files.newInputStream(filePath));
            System.out.println("Downloading file from path: " + filePath);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + fileName)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(Files.size(filePath))
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.status(401).build();
        }}}
