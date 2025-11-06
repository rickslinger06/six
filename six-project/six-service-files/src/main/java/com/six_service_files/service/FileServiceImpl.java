package com.six_service_files.service;


import com.six_service_files.config.FilesConfig;
import com.six_service_files.dto.FileData;
import com.six_service_files.dto.Volume;
import com.six_service_files.repository.FileDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService{
    private final String FILE_DIRECTORY_SEPARATOR = "/";
    @Autowired
    private FilesConfig filesConfig;

    private final FileDataRepository fileDataRepository;

    public FileServiceImpl(FilesConfig filesConfig, FileDataRepository fileDataRepository) {
        this.filesConfig = filesConfig;
        this.fileDataRepository = fileDataRepository;
    }

    @Override
    public String storeFile(MultipartFile multipartFile, long userId) throws IOException {

        List<Volume> volumes = filesConfig.getVolumes();

      String directoryPath = volumes.stream()
                .filter(volume -> volume.getName().equals(filesConfig.getCurrentVolume()))
                .findFirst()
                .map(volume -> volume.getMnt() + FILE_DIRECTORY_SEPARATOR + filesConfig.getCurrentVolume())
                .orElseThrow(() -> new IOException("Current volume not found in configuration."));

        //String directoryPath = filesConfig.getMnt() + FILE_DIRECTORY_SEPARATOR + filesConfig.getCurrentVolume();

        System.out.println("Target directory path: " + directoryPath);
        File directory = new File(directoryPath);
        if (!directory.exists()) {
            if (directory.mkdirs()) {
                System.out.println("Directory created at: " + directoryPath);
            } else {
                throw new IOException("Failed to create directory: " + directoryPath);
            }
        }

        // Generate unique filename
        String fileName = UUID.randomUUID().toString();

        // Target path: /mnt/data/currentVolume/<filename>
        Path targetLocation = Paths.get(directoryPath, fileName);

        // Stream the file to disk
        Files.copy(multipartFile.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        // Save file metadata to database
        FileData fileData = new FileData();
        fileData.setFileName(multipartFile.getOriginalFilename());
        fileData.setFilePath(targetLocation.toString());
        fileData.setInserted_by(userId);
        fileData.setInserted_at(LocalDateTime.now());
        fileDataRepository.save(fileData);

        System.out.println("File stored at: " + targetLocation);

        return fileName;
    }

    @Override
    public Path getFilePath(String fileName) throws IOException {
        // Find the current volume directory
        String directoryPath = filesConfig.getVolumes().stream()
                .filter(volume -> volume.getName().equals(filesConfig.getCurrentVolume()))
                .findFirst()
                .map(volume -> volume.getMnt() + FILE_DIRECTORY_SEPARATOR + filesConfig.getCurrentVolume())
                .orElseThrow(() -> new IOException("Current volume not found in configuration."));

        System.out.println("Looking for file in directory: " + directoryPath);
        Path targetLocation = Paths.get(directoryPath, fileName);
        if (!Files.exists(targetLocation)) {
            throw new IOException("File not found: " + fileName);
        }

        return targetLocation;
    }


}
