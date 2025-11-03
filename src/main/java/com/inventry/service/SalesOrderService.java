package com.inventry.service;

import com.inventry.dto.CreateSalesOrderRequest;
import com.inventry.dto.SalesOrderResponseDto;
import com.inventry.model.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface SalesOrderService {

    // ========================= CREATE SALES ORDER =========================
    // Creates a new sales order based on the provided request data
    SalesOrderResponseDto createSalesOrder(CreateSalesOrderRequest request);

    // ========================= GET SALES ORDERS =========================
    // Retrieves all sales orders filtered by customer, date range, and status
    List<SalesOrderResponseDto> getSalesOrders(Long customerId,
                                               LocalDateTime from,
                                               LocalDateTime to,
                                               OrderStatus status);

    // Retrieves a sales order by its ID
    SalesOrderResponseDto getOrderById(Long id);

    // ========================= CANCEL SALES ORDER =========================
    // Cancels a confirmed sales order and restores stock quantities
    SalesOrderResponseDto cancelSalesOrder(Long orderId);

    // ========================= UPDATE SALES ORDER =========================
    // Updates an existing confirmed sales order with new product items
    SalesOrderResponseDto updateSalesOrder(Long orderId, CreateSalesOrderRequest request);

    // ========================= PAGINATION SUPPORT =========================
    // Retrieves sales orders with pagination and optional filtering
    Page<SalesOrderResponseDto> getSalesOrdersPaged(
            Long customerId,
            LocalDateTime from,
            LocalDateTime to,
            OrderStatus status,
            Pageable pageable
    );
}
