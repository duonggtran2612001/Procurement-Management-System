package org.mycompany.something_service.service.Impl;

import lombok.RequiredArgsConstructor;
import org.mycompany.something_service.dto.response.OrderRes;
import org.mycompany.something_service.entity.Order;
import org.mycompany.something_service.mapper.IOrderMapper;
import org.mycompany.something_service.repository.IOrderRepo;
import org.mycompany.something_service.service.IOderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService implements IOderService {
    private final IOrderRepo orderRepo;
    private  final IOrderMapper  orderMapper;
    public Page<OrderRes> getOrders(Pageable pageable) {
        Page<Order> orders = orderRepo.findAll(pageable);
        return orders.map(order -> orderMapper.toOrderRes(order));
    }
}
