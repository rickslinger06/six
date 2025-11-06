package com.six_service_files.dto;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Arrays;

@Entity
public class FileData {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;
    private String fileName;
    private String filePath;
    @Lob
    @Column(name = "binary", columnDefinition = "BLOB")
    private byte[] binary;
    private long inserted_by;
    private LocalDateTime inserted_at;

    public FileData(long id, String fileName, String filePath, byte[] binary, long inserted_by, LocalDateTime inserted_at) {
        this.id = id;
        this.fileName = fileName;
        this.filePath = filePath;
        this.binary = binary;
        this.inserted_by = inserted_by;
        this.inserted_at = inserted_at;
    }
    public FileData() {
    }

    public String getFilePath() {
        return filePath;
    }
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
    public void setId(long id) {
        this.id = id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public byte[] getBinary() {
        return binary;
    }

    public void setBinary(byte[] binary) {
        this.binary = binary;
    }

    public long getInserted_by() {
        return inserted_by;
    }

    public void setInserted_by(long inserted_by) {
        this.inserted_by = inserted_by;
    }

    public LocalDateTime getInserted_at() {
        return inserted_at;
    }

    public void setInserted_at(LocalDateTime inserted_at) {
        this.inserted_at = inserted_at;
    }

    @Override
    public String toString() {
        return "file{" +
                "id=" + id +
                ", fileName='" + fileName + '\'' +
                ", binary=" + Arrays.toString(binary) +
                ", inserted_by=" + inserted_by +
                ", inserted_at=" + inserted_at +
                '}';
    }
}
