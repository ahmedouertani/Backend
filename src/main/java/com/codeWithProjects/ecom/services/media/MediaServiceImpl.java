package com.codeWithProjects.ecom.services.media;

import com.codeWithProjects.ecom.entity.ServiceMedia;
import com.codeWithProjects.ecom.enums.ServiceStatus;
import com.codeWithProjects.ecom.repository.ServiceMediaRepository;
import com.codeWithProjects.ecom.repository.ServiceRespository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class MediaServiceImpl implements MediaService {

    @Autowired
    private ServiceMediaRepository serviceMediaRepository;

    @Autowired
    private ServiceRespository serviceRespository;

    @Override
    public void addMediaToService(Long serviceId, List<MultipartFile> images, List<MultipartFile> videos) throws IOException {
        com.codeWithProjects.ecom.entity.Service service = serviceRespository.findById(serviceId)
                .orElseThrow(() -> new RuntimeException("Service introuvable"));

        // Ajouter les images
        if (images != null) {
            for (MultipartFile img : images) {
                if (!img.isEmpty()) {
                    ServiceMedia media = new ServiceMedia();
                    media.setService(service);
                    media.setMedia(img.getBytes());
                    media.setType("IMAGE");
                    media.setStatus(ServiceStatus.ACTIF); // ✅ ici

                    serviceMediaRepository.save(media);
                }
            }
        }

        // Ajouter les vidéos
        if (videos != null) {
            for (MultipartFile vid : videos) {
                if (!vid.isEmpty()) {
                    ServiceMedia media = new ServiceMedia();
                    media.setService(service);
                    media.setMedia(vid.getBytes());
                    media.setType("VIDEO");
                    media.setStatus(ServiceStatus.ACTIF); // ✅ ici

                    serviceMediaRepository.save(media);
                }
            }
        }
    }
}
