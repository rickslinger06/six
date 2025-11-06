package com.six_service_files.config;

import com.six_service_files.dto.Volume;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
@Component
@ConfigurationProperties(prefix = "volumes-config")
public class FilesConfig {

    private String currentVolume;
    private List<Volume> volumes;

    public String getCurrentVolume() { return currentVolume; }
    public void setCurrentVolume(String currentVolume) { this.currentVolume = currentVolume; }

    public List<Volume> getVolumes() { return volumes; }
    public void setVolumes(List<Volume> volumes) { this.volumes = volumes; }


}
