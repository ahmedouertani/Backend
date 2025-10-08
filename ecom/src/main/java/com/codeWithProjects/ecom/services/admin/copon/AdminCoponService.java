package com.codeWithProjects.ecom.services.admin.copon;

import java.io.IOException;
import java.util.List;

import com.codeWithProjects.ecom.dto.CoponDto;
import com.codeWithProjects.ecom.entity.Copon;
import com.codeWithProjects.ecom.enums.ServiceStatus;

public interface AdminCoponService {
Copon createCopon(Copon copon);

 List <Copon> getAllCopons();
 boolean deleteCopon(Long coponId);

     CoponDto updateCopon(Long coponId , CoponDto coponDto) throws IOException;
 boolean updateStatus(Long id, ServiceStatus status);
}
