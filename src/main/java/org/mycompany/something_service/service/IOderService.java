package org.mycompany.something_service.service;

import org.mycompany.something_service.dto.response.OrderRes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public interface IOderService {
    Page<OrderRes> getOrders(Pageable pageable);
}
