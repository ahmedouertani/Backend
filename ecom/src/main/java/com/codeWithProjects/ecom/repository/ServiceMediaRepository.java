package com.codeWithProjects.ecom.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.codeWithProjects.ecom.entity.ServiceMedia;
import com.codeWithProjects.ecom.enums.ServiceStatus;

public interface ServiceMediaRepository extends JpaRepository<ServiceMedia, Long> {
    List<ServiceMedia> findByServiceId(Long serviceId);

    List<ServiceMedia> findByServiceIdAndStatus(Long serviceId, ServiceStatus actif);
}