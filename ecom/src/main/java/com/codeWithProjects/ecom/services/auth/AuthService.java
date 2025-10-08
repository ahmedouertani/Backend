package com.codeWithProjects.ecom.services.auth;

import com.codeWithProjects.ecom.dto.SingupRequest;
import com.codeWithProjects.ecom.dto.UserDto;
import com.codeWithProjects.ecom.enums.UserRole;

public interface AuthService {
  public  UserDto createUser(SingupRequest singupRequest);
    Boolean hasUserWidhEmail(String email);
     UserDto createUser(SingupRequest singupRequest, UserRole role) ;
boolean deletePrestataireById(Long id) ;
 boolean deleteCustomerAndOrders(Long userId);
 boolean bloquerUser(Long id);
 boolean debloquerUser(Long id);
 }