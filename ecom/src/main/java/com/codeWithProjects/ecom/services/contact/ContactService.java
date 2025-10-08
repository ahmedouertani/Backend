package com.codeWithProjects.ecom.services.contact;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.codeWithProjects.ecom.dto.ContactDto;


@Repository
public interface ContactService {
ContactDto saveContact(ContactDto contactDto);
List<ContactDto> getAllContacts();

}
