package com.codeWithProjects.ecom.services.media;

import java.io.IOException;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

public interface MediaService {
 void addMediaToService(Long serviceId, List<MultipartFile> images, List<MultipartFile> videos) throws IOException ;
}
