package org.mycompany.something_service.controller;

import lombok.RequiredArgsConstructor;
import org.mycompany.something_service.dto.response.ApiResponse;
import org.mycompany.something_service.dto.response.OrderRes;
import org.mycompany.something_service.service.Impl.OrderService;
import org.mycompany.something_service.service.Impl.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/v1/order")
public class OrderController extends BaseController {
    private final OrderService orderService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<OrderRes>>> getOrders(
            @PageableDefault(page = 0,size = 50,sort = "statusId.sortOrder") Pageable pageable) {
//        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
//        Pageable pageable = PageRequest.of(page, size, sort);
        return success(orderService.getOrders(pageable));
    }

//    @GetMapping
//    public ResponseEntity<ApiResponse<OrderRes>> getUserOrders(@RequestHeader String userId){
//        return  null;//success(orderService);
//    }

}
