package com.codeWithProjects.ecom.services.newsletter;

import com.codeWithProjects.ecom.entity.User;
import java.util.List;

public interface NewsletterService {
    int[] sendNewsletter(List<String> emails, String subject, String content);    void inscrireInvite(String email);
    void inscrireClient(Long userId);}
