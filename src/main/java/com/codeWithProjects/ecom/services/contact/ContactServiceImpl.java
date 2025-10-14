package com.codeWithProjects.ecom.services.contact;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.codeWithProjects.ecom.dto.ContactDto;
import com.codeWithProjects.ecom.entity.Contact;
import com.codeWithProjects.ecom.repository.ContactRepository;


@Service  // ✅ Très important

public class ContactServiceImpl implements ContactService{

     @Autowired
    private ContactRepository contactRepository;

 @Override
    public ContactDto saveContact(ContactDto contactDto) {
        Contact contact = new Contact();
        contact.setNom(contactDto.getNom());
        contact.setEmail(contactDto.getEmail());
        contact.setMessage(contactDto.getMessage());
        contact.setSujet(contactDto.getSujet());

        Contact saved = contactRepository.save(contact);
        return saved.getDto();
    }

    @Override
public List<ContactDto> getAllContacts() {
    return contactRepository.findAll()
        .stream()
        .map(Contact::getDto)
        .collect(Collectors.toList());
}
}
