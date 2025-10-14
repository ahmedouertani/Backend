package com.codeWithProjects.ecom.services.contact;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.codeWithProjects.ecom.dto.ContactDto;

@RestController
@RequestMapping("/api/contact")
public class ContactController {
 @Autowired
    private ContactService contactService;

    @PostMapping
    public ResponseEntity<ContactDto> saveContact(@RequestBody ContactDto contactDto) {
        ContactDto saved = contactService.saveContact(contactDto);
        return ResponseEntity.ok(saved);
    }
@GetMapping("/ContactList")
public ResponseEntity<List<ContactDto>> getAllContacts() {
    return ResponseEntity.ok(contactService.getAllContacts());
}

}
