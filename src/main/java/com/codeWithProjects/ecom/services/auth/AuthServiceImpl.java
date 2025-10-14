package com.codeWithProjects.ecom.services.auth;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.codeWithProjects.ecom.dto.SingupRequest;
import com.codeWithProjects.ecom.dto.UserDto;
import com.codeWithProjects.ecom.entity.Reservation;
import com.codeWithProjects.ecom.entity.User;
import com.codeWithProjects.ecom.enums.CompteStatus;
import com.codeWithProjects.ecom.enums.UserRole;
import com.codeWithProjects.ecom.repository.DemandeEventsRepository;
import com.codeWithProjects.ecom.repository.ReservationEventsRepository;
import com.codeWithProjects.ecom.repository.ReservationRepository;
import com.codeWithProjects.ecom.repository.ServiceRespository;
import com.codeWithProjects.ecom.repository.UserRepository;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.Data;
@Data
@Service
public class AuthServiceImpl implements AuthService {

@Autowired
private UserRepository userRepository;

@Autowired
private BCryptPasswordEncoder bCryptPasswordEncoder;

@Autowired
private ReservationRepository reservationRepository;
private final ServiceRespository serviceRespository;
private final DemandeEventsRepository demandeEventsRepository;
private final ReservationEventsRepository reservationEventsRepository;



public UserDto createUser(SingupRequest singupRequest){
   User user = new User();

        user.setEmail(singupRequest.getEmail());
        user.setNom(singupRequest.getNom());
        user.setTelephone(singupRequest.getTelephone());
        user.setSexe(singupRequest.getSexe());
        user.setAdresse(singupRequest.getAdresse());

        user.setMotdepasse(new BCryptPasswordEncoder().encode(singupRequest.getMotdepasse()));
        user.setRole(UserRole.CLIENT);
        User createdUser = userRepository.save(user);

        // Order order = new Order();
        
        // order.setAmount(0L);
        // order.setTotaleAmount(0L);
        // order.setDiscount(0L);
        // order.setUser(createdUser);
        // order.setOrderStatus(OrderStatus.Pending);
        // orderRepository.save(order);



        UserDto userDto= new UserDto();
        userDto.setId(createdUser.getId());
        return userDto;
} 

public Boolean hasUserWidhEmail(String email){
  return  userRepository.findFirstByEmail(email).isPresent();
}

@PostConstruct
public void creatAdminAccount(){
User adminAccount =userRepository.findByRole(UserRole.ADMIN);

 if(null == adminAccount){
  User user =new User();
  user.setEmail("tansikadmin@gmail.com");
  user.setNom("admin");
  user.setRole(UserRole.ADMIN);
  user.setMotdepasse(new BCryptPasswordEncoder().encode("admin1"));
  userRepository.save(user);
}
}

public UserDto createUser(SingupRequest singupRequest, UserRole role) {
    User user = new User();
    user.setEmail(singupRequest.getEmail());
    user.setNom(singupRequest.getNom());
    user.setTelephone(singupRequest.getTelephone());
    user.setMatriculefiscale(singupRequest.getMatriculefiscale());
    user.setSexe(singupRequest.getSexe());
    user.setAdresse(singupRequest.getAdresse());
    user.setMotdepasse(bCryptPasswordEncoder.encode(singupRequest.getMotdepasse()));
    user.setRole(role);
    user.setCompteStatus(CompteStatus.DEBLOQUE); // ✅ Ajoute cette ligne ici


    User createdUser = userRepository.save(user);

    UserDto userDto = new UserDto();
    userDto.setId(createdUser.getId());
    userDto.setEmail(createdUser.getEmail());
    userDto.setNom(createdUser.getNom());
    userDto.setTelephone(createdUser.getTelephone());
    userDto.setSexe(createdUser.getSexe());
    userDto.setAdresse(createdUser.getAdresse());
    userDto.setMatriculefiscale(createdUser.getMatriculefiscale());
    userDto.setRole(createdUser.getRole());
    userDto.setCompteStatus(user.getCompteStatus()); // dans getDto()

    return userDto;
}

@Transactional
public boolean deletePrestataireById(Long id) {
    Optional<User> optionalPrestataire = userRepository.findById(id);

    if (optionalPrestataire.isPresent()) {
        User prestataire = optionalPrestataire.get();

        // 1. Supprimer toutes les demandes liées à ce prestataire
        demandeEventsRepository.deleteAllByUser(prestataire);

        // 2. Supprimer toutes les réservations liées à ce prestataire
        reservationEventsRepository.deleteAllByUser(prestataire);

        // 3. Supprimer tous les services créés par ce prestataire
        List<com.codeWithProjects.ecom.entity.Service> services = serviceRespository.findByPrestataireId(id);
        for (com.codeWithProjects.ecom.entity.Service service : services) {
            // Supprimer toutes les réservations liées à ce service
            reservationEventsRepository.deleteAllByService(service);
        }
        serviceRespository.deleteAll(services);

        // 4. Supprimer le prestataire
        userRepository.deleteById(id);

        return true;
    } else {
        return false;
    }
}



public boolean deleteCustomerAndOrders(Long userId) {
    Optional<User> userOpt = userRepository.findById(userId);

    if (userOpt.isPresent()) {
        User user = userOpt.get();

        if (user.getRole() == UserRole.CLIENT) {
            // Supprimer les commandes associées
            List<Reservation> orders = reservationRepository.findByUserId(userId);
            if (!orders.isEmpty()) {
                reservationRepository.deleteAll(orders);
            }

            // Supprimer le client
            userRepository.delete(user);
            return true;
        }
    }

    return false;
}

@Override
public boolean bloquerUser(Long id) {
    Optional<User> optionalUser = userRepository.findById(id);
    if (optionalUser.isPresent()) {
        User user = optionalUser.get();
        user.setCompteStatus(CompteStatus.BLOQUE);
        userRepository.save(user);
        return true;
    }
    return false;
}

@Override
public boolean debloquerUser(Long id) {
    Optional<User> optionalUser = userRepository.findById(id);
    if (optionalUser.isPresent()) {
        User user = optionalUser.get();
        user.setCompteStatus(CompteStatus.DEBLOQUE);
        userRepository.save(user);
        return true;
    }
    return false;
}



}
