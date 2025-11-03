package com.inventry.controller;

import com.inventry.dto.CreateSalesOrderRequest;
import com.inventry.dto.SalesOrderResponseDto;
import com.inventry.model.OrderStatus;
import com.inventry.service.SalesOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/sales-orders")
@RequiredArgsConstructor
@Log4j2
@Tag(name = "Sales Order Management", description = "APIs for managing sales orders, customers, and order workflows (Admin, Manager, Sales, Customer)")
public class SalesOrderController {

    private final SalesOrderService salesOrderService;

    // ========================= CREATE SALES ORDER =========================
    @Operation(
            summary = "Create a new Sales Order",
            description = "Creates a new sales order for a specific customer with provided order details such as product, quantity, and pricing. " +
                    "Accessible to SALES, CUSTOMER, ADMIN, and MANAGER roles.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Request body containing customer ID, product details, quantity, and price for creating a new sales order.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = CreateSalesOrderRequest.class))
            )
    )

    @PreAuthorize("hasAnyRole('SALES','CUSTOMER','ADMIN','MANAGER')")
    @PostMapping
    public ResponseEntity<SalesOrderResponseDto> createSalesOrder(@RequestBody CreateSalesOrderRequest request) {
        log.info("Creating sales order for customerId={}", request.getCustomerId());
        SalesOrderResponseDto dto = salesOrderService.createSalesOrder(request);
        log.info("Sales order created successfully with orderNo={}", dto.getOrderNo());
        return ResponseEntity.ok(dto);
    }

    // ========================= CANCEL SALES ORDER =========================
    @Operation(
            summary = "Cancel a Sales Order",
            description = "Cancels an existing sales order by ID. Only SALES, ADMIN, and MANAGER roles are authorized."
    )

    @PreAuthorize("hasAnyRole('SALES','ADMIN','MANAGER')")
    @PutMapping("/{id}/cancel")
    public ResponseEntity<SalesOrderResponseDto> cancelSalesOrder(
            @Parameter(name = "id", description = "Sales Order ID to cancel", required = true)
            @PathVariable Long id) {
        log.info("Cancelling sales order id={}", id);
        SalesOrderResponseDto dto = salesOrderService.cancelSalesOrder(id);
        log.info("Sales order id={} cancelled successfully", id);
        return ResponseEntity.ok(dto);
    }

    // ========================= GET SINGLE ORDER =========================
    @Operation(
            summary = "Get Sales Order by ID",
            description = "Fetches a single sales order details by its unique ID. Accessible to SALES, CUSTOMER, ADMIN, and MANAGER roles."
    )

    @PreAuthorize("hasAnyRole('SALES','CUSTOMER','ADMIN','MANAGER')")
    @GetMapping("/{id}")
    public ResponseEntity<SalesOrderResponseDto> getOrderById(
            @Parameter(name = "id", description = "Sales Order ID to retrieve", required = true)
            @PathVariable Long id) {
        log.info("Fetching sales order id={}", id);
        SalesOrderResponseDto dto = salesOrderService.getOrderById(id);
        if (dto == null) {
            log.warn("Sales order not found with id={}", id);
            return ResponseEntity.notFound().build();
        }
        log.info("Fetched sales order id={}", id);
        return ResponseEntity.ok(dto);
    }

    // ========================= GET ALL ORDERS =========================
    @Operation(
            summary = "Get All Sales Orders",
            description = "Fetches all sales orders. Optionally filter by customerId, date range, or status. " +
                    "Accessible to SALES, ADMIN, MANAGER, and AUDITOR roles."
    )

    @PreAuthorize("hasAnyRole('SALES','ADMIN','MANAGER','AUDITOR')")
    @GetMapping
    public ResponseEntity<List<SalesOrderResponseDto>> getAllOrders(
            @Parameter(description = "Customer ID to filter orders") @RequestParam(required = false) Long customerId,
            @Parameter(description = "Start date for filtering orders") @RequestParam(required = false) LocalDateTime from,
            @Parameter(description = "End date for filtering orders") @RequestParam(required = false) LocalDateTime to,
            @Parameter(description = "Order status filter (e.g., PENDING, SHIPPED, CANCELLED)") @RequestParam(required = false) OrderStatus status
    ) {
        log.info("Fetching all sales orders with filters - customerId={}, from={}, to={}, status={}",
                customerId, from, to, status);
        List<SalesOrderResponseDto> dtoList = salesOrderService.getSalesOrders(customerId, from, to, status);
        log.info("Fetched {} sales orders", dtoList.size());
        return ResponseEntity.ok(dtoList);
    }

    // ========================= GET ALL ORDERS WITH PAGINATION =========================
    @Operation(
            summary = "Get All Sales Orders (Paged)",
            description = "Fetches paginated list of sales orders with optional filters like customerId, date range, or status."
    )

    @PreAuthorize("hasAnyRole('SALES','ADMIN','MANAGER','AUDITOR')")
    @GetMapping("/paged")
    public ResponseEntity<Page<SalesOrderResponseDto>> getAllOrdersPaged(
            @Parameter(description = "Customer ID to filter orders") @RequestParam(required = false) Long customerId,
            @Parameter(description = "Start date for filtering orders") @RequestParam(required = false) LocalDateTime from,
            @Parameter(description = "End date for filtering orders") @RequestParam(required = false) LocalDateTime to,
            @Parameter(description = "Order status filter") @RequestParam(required = false) OrderStatus status,
            Pageable pageable
    ) {
        log.info("Fetching paged sales orders - page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        Page<SalesOrderResponseDto> dtoPage =
                salesOrderService.getSalesOrdersPaged(customerId, from, to, status, pageable);
        log.info("Fetched {} sales orders in page {}", dtoPage.getContent().size(), pageable.getPageNumber());
        return ResponseEntity.ok(dtoPage);
    }

    // ========================= UPDATE SALES ORDER =========================
    @Operation(
            summary = "Update existing Sales Order",
            description = "Update sales order details such as customer, product, quantity, or pricing for a specific order record. " +
                    "Accessible to SALES, ADMIN, and MANAGER roles.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Request body containing updated customer, product, quantity, or pricing details for the sales order.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = CreateSalesOrderRequest.class))
            )
    )

    @PreAuthorize("hasAnyRole('SALES','ADMIN','MANAGER')")
    @PutMapping("/{id}")
    public ResponseEntity<SalesOrderResponseDto> updateSalesOrder(
            @Parameter(name = "id", description = "Sales Order ID to update", required = true)
            @PathVariable Long id,
            @RequestBody CreateSalesOrderRequest request) {
        log.info("Updating sales order id={}", id);
        SalesOrderResponseDto dto = salesOrderService.updateSalesOrder(id, request);
        log.info("Sales order id={} updated successfully", id);
        return ResponseEntity.ok(dto);
    }
}
