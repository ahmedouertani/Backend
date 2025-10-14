package com.codeWithProjects.ecom.services.customer.profile;

import com.codeWithProjects.ecom.dto.UserDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/profile")
@CrossOrigin(origins = "http://localhost:4200")
public class ProfileController {

    @Autowired
    private ProfileService profileService;

    @GetMapping("/{userId}")
    public ResponseEntity<?> getProfile(@PathVariable Long userId) {
        try {
            UserDto userProfile = profileService.getProfile(userId);
            return ResponseEntity.ok(userProfile);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Erreur : " + e.getMessage());
        }
    }

    @PutMapping(value = "/update/{userId}", consumes = "multipart/form-data")
    public ResponseEntity<?> updateProfileWithImage(
            @PathVariable Long userId,
            @RequestParam("nom") String nom,
            @RequestParam("email") String email,
            @RequestParam(value = "motdepasse", required = false) String motdepasse,
            @RequestParam("telephone") Long telephone,
            @RequestParam(value = "imgFile", required = false) MultipartFile imgFile,
            @RequestParam(value = "removeImage", required = false, defaultValue = "false") boolean removeImage) {
    
        try {
            UserDto updated = profileService.updateProfile(userId, nom, email, motdepasse, telephone, imgFile, removeImage);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Erreur : " + e.getMessage());
        }
    }
    
}
