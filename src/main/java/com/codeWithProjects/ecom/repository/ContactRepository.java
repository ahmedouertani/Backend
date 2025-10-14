package com.codeWithProjects.ecom.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.codeWithProjects.ecom.entity.Contact;

public interface ContactRepository extends JpaRepository<Contact, Long> {

}
