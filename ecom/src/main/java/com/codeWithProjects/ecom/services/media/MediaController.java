package com.codeWithProjects.ecom.services.media;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.codeWithProjects.ecom.entity.ServiceMedia;
import com.codeWithProjects.ecom.enums.ServiceStatus;
import com.codeWithProjects.ecom.repository.ServiceMediaRepository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/service-media")
public class MediaController {

    @Autowired
    private MediaService mediaService;
@Autowired
private ServiceMediaRepository serviceMediaRepository;
    @PostMapping("/{serviceId}/media")
    public ResponseEntity<?> addMedia(
            @PathVariable Long serviceId,
            @RequestPart(required = false) List<MultipartFile> images,
            @RequestPart(required = false) List<MultipartFile> videos) {
        try {
            mediaService.addMediaToService(serviceId, images, videos);
    
            // ✅ On retourne un objet JSON propre
            return ResponseEntity.ok().body(
                Map.of("message", "Médias ajoutés avec succès.")
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                Map.of("message", "Erreur : " + e.getMessage())
            );
        }
    }
    

    @GetMapping("/{serviceId}")
public ResponseEntity<List<Map<String, String>>> getMediaByService(@PathVariable Long serviceId) {
    List<ServiceMedia> mediaList = serviceMediaRepository.findByServiceId(serviceId);
    List<Map<String, String>> response = new ArrayList<>();

    for (ServiceMedia media : mediaList) {
        Map<String, String> item = new HashMap<>();
        item.put("id", String.valueOf(media.getId()));
        item.put("type", media.getType());
        item.put("status", media.getStatus().name());
        item.put("base64", Base64.getEncoder().encodeToString(media.getMedia()));
        response.add(item);
    }

    return ResponseEntity.ok(response);
}


@PutMapping("/{mediaId}/status")
public ResponseEntity<Map<String, String>> updateMediaStatus(
        @PathVariable Long mediaId,
        @RequestParam String status) {

    try {
        ServiceStatus newStatus = ServiceStatus.valueOf(status.toUpperCase());

        return serviceMediaRepository.findById(mediaId)
            .map(media -> {
                media.setStatus(newStatus);
                serviceMediaRepository.save(media);
                return ResponseEntity.ok()
                    .body(Map.of("message", "Statut mis à jour avec succès"));
            })
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Média non trouvé")));

    } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest()
            .body(Map.of("error", "Statut invalide. Utilisez ACTIF ou ANNULE"));
    }
}
}
