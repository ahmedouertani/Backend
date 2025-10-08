package com.codeWithProjects.ecom.services.customer.profile;

import com.codeWithProjects.ecom.dto.UserDto;
import org.springframework.web.multipart.MultipartFile;

public interface ProfileService {
    UserDto getProfile(Long userId) throws Exception;
    UserDto updateProfile(Long userId, String nom, String email, String motdepasse,Long telephone, MultipartFile imgFile, boolean removeImage) throws Exception;
}
