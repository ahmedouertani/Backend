package com.codeWithProjects.ecom.services.admin;

import java.io.IOException;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.codeWithProjects.ecom.dto.CoponDto;
import com.codeWithProjects.ecom.entity.Copon;
import com.codeWithProjects.ecom.enums.ServiceStatus;
import com.codeWithProjects.ecom.exeptions.ValidationExeption;
import com.codeWithProjects.ecom.services.admin.copon.AdminCoponService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/copon")
@RequiredArgsConstructor
public class AdminCoponController {


    private final AdminCoponService adminCoponService;

@PostMapping(value = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public ResponseEntity<?> createCopon(
        @RequestParam("name") String name,
        @RequestParam("code") String code,
        @RequestParam("discount") Long discount,
        @RequestParam("expirationDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date expirationDate,
        @RequestParam(value = "description", required = false) String description,
        @RequestParam(value = "img", required = false) MultipartFile imgFile,
        @RequestParam(value = "montantReservationExiges", required = false) Long montantReservationExiges)
 
        {
    try {
        Copon copon = new Copon();
        copon.setName(name);
        copon.setCode(code);
        copon.setDiscount(discount);
        copon.setExpirationDate(expirationDate);
        copon.setDescription(description);
        if (imgFile != null && !imgFile.isEmpty()) {
            copon.setImg(imgFile.getBytes());
        }
        copon.setMontantReservationExiges(montantReservationExiges);

        Copon saved = adminCoponService.createCopon(copon);
        return ResponseEntity.ok(saved.getDto());
    } catch (Exception ex) {
        ex.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erreur lors de la création du copon");
    }
        }

    @GetMapping("/copons")
    public ResponseEntity<List<Copon>> getAllCopons(){
        return ResponseEntity.ok(adminCoponService.getAllCopons());
    }
        @DeleteMapping("/delete-copon/{coponId}")
    public ResponseEntity<Map<String, String>> deleteOrder(@PathVariable Long coponId) {
        try {
            boolean isDeleted = adminCoponService.deleteCopon(coponId);
            if (isDeleted) {
                return ResponseEntity.ok()
                    .body(Collections.singletonMap("message", "Copon deleted successfully"));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                   .body(Collections.singletonMap("error", "Copon not found"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                   .body(Collections.singletonMap("error", "Delete failed: " + e.getMessage()));
        }
    }

    @PutMapping(value = "update-copon/{coponId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CoponDto> updateCopon(
        @PathVariable Long coponId,
        @RequestParam("name") String name,
        @RequestParam("code") String code,
        @RequestParam("discount") Long discount,
        @RequestParam("expirationDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date expirationDate,
        @RequestParam(value = "description", required = false) String description,
        @RequestParam(value = "img", required = false) MultipartFile imgFile,
        @RequestParam(value = "montantReservationExiges", required = false) Long montantReservationExiges

    ) throws IOException {
        CoponDto dto = new CoponDto();
        dto.setName(name);
        dto.setCode(code);
        dto.setDiscount(discount);
        dto.setExpirationDate(expirationDate);
        dto.setDescription(description);
        dto.setImg(imgFile);
        dto.setMontantReservationExiges(montantReservationExiges);

    
        CoponDto updated = adminCoponService.updateCopon(coponId, dto);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }
     @PutMapping("/update/status/{coponId}")
    public ResponseEntity<String> updateStatus(
            @PathVariable Long coponId,
            @RequestParam String status) {
        try {
            ServiceStatus parsedStatus = ServiceStatus.valueOf(status.toUpperCase());
            boolean updated = adminCoponService.updateStatus(coponId, parsedStatus);
            return updated
                ? ResponseEntity.ok("Statut mis à jour avec succès.")
                : ResponseEntity.status(HttpStatus.NOT_FOUND).body("Produit non trouvé.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Statut invalide.");
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }
    
}
