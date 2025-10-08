package com.codeWithProjects.ecom.controller;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.codeWithProjects.ecom.dto.AuthentificationRequest;
import com.codeWithProjects.ecom.dto.SingupRequest;
import com.codeWithProjects.ecom.dto.UserDto;
import com.codeWithProjects.ecom.entity.User;
import com.codeWithProjects.ecom.enums.CompteStatus;
import com.codeWithProjects.ecom.enums.UserRole;
import com.codeWithProjects.ecom.repository.UserRepository;
import com.codeWithProjects.ecom.services.auth.AuthService;
import com.codeWithProjects.ecom.services.jwt.UserDetailsServiceImpl;
import com.codeWithProjects.ecom.utils.JwtUtil;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;

    private final UserDetailsService userDetailsService;

private final UserDetailsServiceImpl userDetailsServices;


    private final UserRepository userRepository;

    private final JwtUtil jwtUtil;

    public static final String TOKEN_PREFIX = "Bearer";

    public static final String HEADER_STRING = "Authorization";

    private final AuthService authService;

    @PostMapping("/authentificate")
    public void createAuthentificationToken(@RequestBody AuthentificationRequest authentificationRequest,
                                            HttpServletResponse response) throws IOException, JSONException {

        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    authentificationRequest.getUsername(),
                    authentificationRequest.getMotdepasse()));
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Incorrect username or password");
        }

        final UserDetails userDetails = userDetailsService.loadUserByUsername(authentificationRequest.getUsername());
        Optional<User> optionalUser = userRepository.findFirstByEmail(userDetails.getUsername());

        if (optionalUser.isPresent() && optionalUser.get().getCompteStatus() == CompteStatus.BLOQUE) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.getWriter().write(new JSONObject()
                    .put("error", "Ce compte est bloqué. Veuillez contacter l'administration.")
                    .toString());
            return;
        }

        final String jwt = jwtUtil.generateToken(userDetails.getUsername(), null);

        if (optionalUser.isPresent()) {
            // ✅ FIX 1: Ensure space after "Bearer"
            String tokenValue = "Bearer " + jwt;

            // ✅ FIX 2: Set header only ONCE (not addHeader twice)
            response.setHeader(HEADER_STRING, tokenValue);

            response.setContentType("application/json");

            // ✅ FIX 3: Remove token from response body
            response.getWriter().write(new JSONObject()
                    .put("userId", optionalUser.get().getId())
                    .put("role", optionalUser.get().getRole())
                    .toString());

            response.addHeader("Access-Control-Expose-Headers", "Authorization");
            response.addHeader("Access-Control-Allow-Headers", "Authorization,X-PINGOTHER,Origin,X-Requested-With,Content-Type,Accept,X-Custom-header");
        }
    }


    @PostMapping("/sign-up")
    public ResponseEntity<?> signupUser(@RequestBody SingupRequest singupRequest) {
        if (authService.hasUserWidhEmail(singupRequest.getEmail())) {
            return new ResponseEntity<>("User already exists", HttpStatus.NOT_ACCEPTABLE);

        }

        UserDto userDto = authService.createUser(singupRequest);
        return new ResponseEntity<>(userDto, HttpStatus.OK);
    }


    @PostMapping("/sign-up/prestataire")
public ResponseEntity<?> signupPrestataire(@RequestBody SingupRequest singupRequest) {
    if (authService.hasUserWidhEmail(singupRequest.getEmail())) {
        return ResponseEntity
        .status(HttpStatus.NOT_ACCEPTABLE)
        .body(Collections.singletonMap("message", "Email déjà utilisé"));    }

    UserDto userDto = authService.createUser(singupRequest, UserRole.PRESTATAIRE); // 👈 custom role
    return new ResponseEntity<>(userDto, HttpStatus.OK);
}



@GetMapping("/prestataires")
public ResponseEntity<List<User>> getPrestataires() {
    List<User> prestataires = userDetailsServices.getAllPrestataires();
    return ResponseEntity.ok(prestataires);
}


@DeleteMapping("/prestataire/{id}")
public ResponseEntity<?> deletePrestataire(@PathVariable Long id) {
    try {
        boolean deleted = authService.deletePrestataireById(id);

        if (deleted) {
            return ResponseEntity.ok("Prestataire supprimé avec succès !");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("❌ Prestataire introuvable");
        }
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("❌ Erreur technique lors de la suppression : " + e.getMessage());
    }
}

@GetMapping("/clients")
public ResponseEntity<List<User>> getAllClients() {
    List<User> clients = userDetailsServices.getAllClients();
    return ResponseEntity.ok(clients);
}

@DeleteMapping("/clients/{userId}")
public ResponseEntity<String> deleteCustomerAndOrders(@PathVariable Long userId) {
    boolean deleted = authService.deleteCustomerAndOrders(userId);
    if (deleted) return ResponseEntity.ok("Client et commandes supprimés.");
    return ResponseEntity.notFound().build();
}

@PutMapping("/bloquer/{id}")
    public ResponseEntity<String> bloquerUser(@PathVariable Long id) {
        boolean success = authService.bloquerUser(id);
        return success
            ? ResponseEntity.ok("Utilisateur bloqué avec succès.")
            : ResponseEntity.status(404).body("Utilisateur non trouvé.");
    }

    @PutMapping("/debloquer/{id}")
    public ResponseEntity<String> debloquerUser(@PathVariable Long id) {
        boolean success = authService.debloquerUser(id);
        return success
            ? ResponseEntity.ok("Utilisateur débloqué avec succès.")
            : ResponseEntity.status(404).body("Utilisateur non trouvé.");
    }

}
