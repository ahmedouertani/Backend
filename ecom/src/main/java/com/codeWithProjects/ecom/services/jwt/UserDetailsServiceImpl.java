package com.codeWithProjects.ecom.services.jwt;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.codeWithProjects.ecom.entity.User;
import com.codeWithProjects.ecom.enums.UserRole;
import com.codeWithProjects.ecom.repository.UserRepository;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<User> optionalUser = userRepository.findFirstByEmail(username);
        if(optionalUser.isEmpty()) throw new UsernameNotFoundException("Username Not Found",null);
        return new org.springframework.security.core.userdetails.User(
            optionalUser.get().getEmail(),
            optionalUser.get().getMotdepasse(),
            new ArrayList<>()
        );
    }        


    public List<User> getAllPrestataires() {
        return userRepository.findAllByRole(UserRole.PRESTATAIRE); // ✅
    }

   
    
    public List<User> getAllClients() {
        return userRepository.findAllByRole(UserRole.CLIENT); // ✅
    }

}
