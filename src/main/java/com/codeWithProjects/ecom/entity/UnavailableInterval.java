package com.codeWithProjects.ecom.entity;

import java.time.LocalDateTime;

import lombok.Data;

@Data

public class UnavailableInterval {
    private LocalDateTime start;
    private LocalDateTime end;
}
