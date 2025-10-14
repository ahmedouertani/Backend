package com.codeWithProjects.ecom.dto;

import lombok.Data;

import java.util.List;

@Data
public class NewsletterRequestDto {
    private List<String> emails;
    private String subject;
    private String content;
}