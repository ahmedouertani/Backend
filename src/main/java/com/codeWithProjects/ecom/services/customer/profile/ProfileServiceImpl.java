package com.codeWithProjects.ecom.services.customer.profile;

import com.codeWithProjects.ecom.dto.UserDto;
import com.codeWithProjects.ecom.entity.User;
import com.codeWithProjects.ecom.repository.UserRepository;

import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


@Service
public class ProfileServiceImpl implements ProfileService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public UserDto getProfile(Long userId) throws Exception {
        return userRepository.findById(userId)
                .map(this::convertToDto)
                .orElseThrow(() -> new Exception("Utilisateur non trouvé avec l'ID: " + userId));
    }

    @Override
    public UserDto updateProfile(Long userId, String nom, String email, String motdepasse, Long telephone, MultipartFile imgFile, boolean removeImage) throws Exception {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new Exception("Utilisateur non trouvé avec l'ID: " + userId));
    
        // Vérifier si un autre utilisateur utilise déjà cet email
        Optional<User> existingUserOpt = userRepository.findFirstByEmail(email);
        if (existingUserOpt.isPresent() && !Objects.equals(existingUserOpt.get().getId(), userId)) {
            throw new Exception("Cet email correspond à un autre utilisateur.");
        }
        
        
    
        user.setNom(nom);
        user.setEmail(email);
        user.setTelephone(telephone);
    
        if (motdepasse != null && !motdepasse.isBlank()) {
            user.setMotdepasse(passwordEncoder.encode(motdepasse));
        }
    
        if (removeImage) {
            user.setImg(null); // suppression image
        } else if (imgFile != null && !imgFile.isEmpty()) {
            validateImageFile(imgFile);
            user.setImg(imgFile.getBytes());
        }
    
        User saved = userRepository.save(user);
        return convertToDto(saved);
    }
    
    private void validateImageFile(MultipartFile file) {
        if (!file.getContentType().startsWith("image/")) {
            throw new IllegalArgumentException("Le fichier doit être une image.");
        }
        if (file.getSize() > 2 * 1024 * 1024) {
            throw new IllegalArgumentException("L’image ne doit pas dépasser 2 Mo.");
        }
    }

    private UserDto convertToDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setNom(user.getNom());
        dto.setEmail(user.getEmail());
        dto.setImg(user.getImg());
        dto.setTelephone(user.getTelephone());
        dto.setMatriculefiscale(user.getMatriculefiscale());
        dto.setRole(user.getRole());
        return dto;
    }
}
