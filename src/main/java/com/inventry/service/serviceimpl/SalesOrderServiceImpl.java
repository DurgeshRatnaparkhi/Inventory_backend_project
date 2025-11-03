package com.inventry.service.serviceimpl;

import com.inventry.config.OrderConfig;
import com.inventry.dto.CreateSalesOrderRequest;
import com.inventry.dto.SalesOrderItemDto;
import com.inventry.dto.SalesOrderResponseDto;
import com.inventry.model.*;
import com.inventry.repository.*;
import com.inventry.service.SalesOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SalesOrderServiceImpl implements SalesOrderService {

    // Repositories and dependencies required for sales order operations
    private final SalesOrderRepository salesOrderRepository;
    private final SalesOrderItemRepository salesOrderItemRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final StockRepository stockRepository;
    private final AuditLogRepository auditLogRepository;
    private final OrderConfig orderConfig;
    private final SalesInvoiceRepository salesInvoiceRepository;

    // ========================= CREATE SALES ORDER =========================
    @Override
    @Transactional
    public SalesOrderResponseDto createSalesOrder(CreateSalesOrderRequest request) {

        // Validate and fetch customer
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // Generate unique order number
        Long maxId = salesOrderRepository.findMaxId();
        long nextNumber = (maxId == null ? 1L : maxId + 1L);
        String orderNo = String.format("SO-%04d", nextNumber);

        // Create base SalesOrder entity
        SalesOrder order = SalesOrder.builder()
                .orderNo(orderNo)
                .customer(customer)
                .status(OrderStatus.CONFIRMED)
                .build();

        salesOrderRepository.save(order);

        List<SalesOrderItem> items = new ArrayList<>();

        // Loop through each product in request to create order items
        for (CreateSalesOrderRequest.ProductOrderDto p : request.getProducts()) {
            Product product = productRepository.findById(p.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            Warehouse warehouse = warehouseRepository.findById(p.getWarehouseId())
                    .orElseThrow(() -> new RuntimeException("Warehouse not found"));

            Stock stock = stockRepository.findByProductIdAndWarehouseId(product.getId(), warehouse.getId())
                    .orElseThrow(() -> new RuntimeException("Stock not found"));

            // Check stock availability
            if (stock.getQuantity() < p.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product " + product.getName());
            }

            // Deduct stock for ordered quantity
            stock.setQuantity(stock.getQuantity() - p.getQuantity());
            stockRepository.saveAndFlush(stock);

            // Update total stock count for the product
            product.setStock(stockRepository.sumQuantityByProductId(product.getId()));
            productRepository.save(product);

            // Create new SalesOrderItem entry
            SalesOrderItem item = SalesOrderItem.builder()
                    .salesOrder(order)
                    .product(product)
                    .warehouse(warehouse)
                    .quantity(p.getQuantity())
                    .build();
            salesOrderItemRepository.save(item);
            items.add(item);

            // Record audit log for item creation
            AuditLog log = AuditLog.builder()
                    .entityName("SalesOrder")
                    .action("CREATE")
                    .userId(customer.getId())
                    .productId(product.getId())
                    .quantity(p.getQuantity())
                    .warehouseId(warehouse.getId())
                    .timestamp(LocalDateTime.now())
                    .build();
            auditLogRepository.save(log);
        }

        order.setItems(items);
        return convertToDto(order);
    }

    // ========================= CANCEL SALES ORDER =========================
    @Override
    @Transactional
    public SalesOrderResponseDto cancelSalesOrder(Long orderId) {
        // Validate order existence
        SalesOrder order = salesOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Sales order not found"));

        // Ensure only confirmed orders can be cancelled
        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new RuntimeException("Only CONFIRMED orders can be cancelled");
        }

        // Validate cancellation within allowed time frame
        LocalDate today = LocalDate.now();
        LocalDate orderDate = order.getCreatedAt().toLocalDate();
        int allowedDays = orderConfig.getCancelAllowedDays();

        if (ChronoUnit.DAYS.between(orderDate, today) >= allowedDays) {
            throw new RuntimeException("Order can only be cancelled within " + allowedDays + " day(s) of creation");
        }

        // Restore stock quantities for each item in the cancelled order
        for (SalesOrderItem item : order.getItems()) {
            Stock stock = stockRepository.findByProductIdAndWarehouseId(
                            item.getProduct().getId(), item.getWarehouse().getId())
                    .orElseThrow(() -> new RuntimeException("Stock record not found"));

            stock.setQuantity(stock.getQuantity() + item.getQuantity());
            stockRepository.saveAndFlush(stock);

            Product product = item.getProduct();
            product.setStock(stockRepository.sumQuantityByProductId(product.getId()));
            productRepository.save(product);

            // Record audit log for cancellation
            AuditLog log = AuditLog.builder()
                    .entityName("SalesOrder")
                    .action("CANCEL")
                    .userId(order.getCustomer().getId())
                    .productId(product.getId())
                    .quantity(item.getQuantity())
                    .warehouseId(item.getWarehouse().getId())
                    .timestamp(LocalDateTime.now())
                    .build();
            auditLogRepository.save(log);
        }

        // Update order status to cancelled
        order.setStatus(OrderStatus.CANCELLED);
        salesOrderRepository.save(order);

        return convertToDto(order);
    }

    // ========================= GET SALES ORDERS =========================
    @Override
    public List<SalesOrderResponseDto> getSalesOrders(Long customerId, LocalDateTime from, LocalDateTime to, OrderStatus status) {
        // Retrieve filtered list of orders and map to DTOs
        return salesOrderRepository.findByFilters(customerId, from, to, status)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    // ========================= GET SALES ORDERS PAGED =========================
    @Override
    public Page<SalesOrderResponseDto> getSalesOrdersPaged(Long customerId, LocalDateTime from,
                                                           LocalDateTime to, OrderStatus status,
                                                           Pageable pageable) {
        // Apply sorting by ID in descending order
        Pageable sortedPageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("id").descending()
        );

        // Return paginated response
        return salesOrderRepository.findByFilters(customerId, from, to, status, sortedPageable)
                .map(this::convertToDto);
    }

    // ========================= GET ORDER BY ID =========================
    @Override
    public SalesOrderResponseDto getOrderById(Long id) {
        // Fetch specific order by ID and convert to DTO
        return salesOrderRepository.findById(id)
                .map(this::convertToDto)
                .orElse(null);
    }

    // ========================= UPDATE SALES ORDER =========================
    @Transactional
    public SalesOrderResponseDto updateSalesOrder(Long orderId, CreateSalesOrderRequest request) {
        // Validate and fetch existing order
        SalesOrder order = salesOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Sales order not found"));

        // Only confirmed orders can be updated
        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new RuntimeException("Only CONFIRMED orders can be updated");
        }

        // Restore stock for old order items
        for (SalesOrderItem oldItem : order.getItems()) {
            Stock stock = stockRepository.findByProductIdAndWarehouseId(
                    oldItem.getProduct().getId(), oldItem.getWarehouse().getId()
            ).orElseThrow(() -> new RuntimeException("Stock not found"));

            stock.setQuantity(stock.getQuantity() + oldItem.getQuantity());
            stockRepository.saveAndFlush(stock);

            Product product = oldItem.getProduct();
            product.setStock(stockRepository.sumQuantityByProductId(product.getId()));
            productRepository.save(product);
        }

        // Delete previous order items
        salesOrderItemRepository.deleteAll(order.getItems());
        order.getItems().clear();

        List<SalesOrderItem> newItems = new ArrayList<>();

        // Add updated items and deduct stock accordingly
        for (CreateSalesOrderRequest.ProductOrderDto p : request.getProducts()) {
            Product product = productRepository.findById(p.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            Warehouse warehouse = warehouseRepository.findById(p.getWarehouseId())
                    .orElseThrow(() -> new RuntimeException("Warehouse not found"));

            Stock stock = stockRepository.findByProductIdAndWarehouseId(product.getId(), warehouse.getId())
                    .orElseThrow(() -> new RuntimeException("Stock not found"));

            if (stock.getQuantity() < p.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product " + product.getName());
            }

            stock.setQuantity(stock.getQuantity() - p.getQuantity());
            stockRepository.saveAndFlush(stock);

            product.setStock(stockRepository.sumQuantityByProductId(product.getId()));
            productRepository.save(product);

            SalesOrderItem newItem = SalesOrderItem.builder()
                    .salesOrder(order)
                    .product(product)
                    .warehouse(warehouse)
                    .quantity(p.getQuantity())
                    .build();

            salesOrderItemRepository.save(newItem);
            newItems.add(newItem);

            // Audit entry for update
            AuditLog log = AuditLog.builder()
                    .entityName("SalesOrder")
                    .action("UPDATE_ADD_ITEM")
                    .userId(order.getCustomer().getId())
                    .productId(product.getId())
                    .quantity(p.getQuantity())
                    .warehouseId(warehouse.getId())
                    .timestamp(LocalDateTime.now())
                    .build();
            auditLogRepository.save(log);
        }

        // Save updated order with new items
        order.setItems(newItems);
        salesOrderRepository.save(order);

        // Update related invoice totals if it exists
        salesInvoiceRepository.findBySalesOrderId(orderId).ifPresent(invoice -> {
            double subtotal = order.getItems().stream()
                    .mapToDouble(i -> i.getQuantity() * i.getProduct().getPrice())
                    .sum();

            double tax = order.getItems().stream()
                    .mapToDouble(i -> i.getQuantity() * i.getProduct().getPrice() * 0.18)
                    .sum();

            double grandTotal = subtotal + tax;

            invoice.setSubtotal(subtotal);
            invoice.setTax(tax);
            invoice.setGrandTotal(grandTotal);

            salesInvoiceRepository.save(invoice);
        });

        return convertToDto(order);
    }


    // ========================= HELPER METHOD =========================
    private SalesOrderResponseDto convertToDto(SalesOrder order) {
        // Convert SalesOrder entity to DTO
        SalesOrderResponseDto dto = new SalesOrderResponseDto();
        dto.setId(order.getId());
        dto.setOrderNo(order.getOrderNo());
        dto.setCustomerId(order.getCustomer().getId());
        dto.setCustomerName(order.getCustomer().getName());
        dto.setStatus(order.getStatus().name());
        dto.setCreatedAt(order.getCreatedAt());

        List<SalesOrderItemDto> itemDtos = new ArrayList<>();
        // Convert SalesOrderItems to DTOs
        double totalAmount = 0;
        for (SalesOrderItem item : order.getItems()) {
            SalesOrderItemDto itemDto = new SalesOrderItemDto();
            itemDto.setProductId(item.getProduct().getId());
            itemDto.setProductName(item.getProduct().getName());
            itemDto.setWarehouseId(item.getWarehouse().getId());
            itemDto.setWarehouseName(item.getWarehouse().getName());
            itemDto.setQuantity(item.getQuantity());
            itemDto.setPrice(item.getProduct().getPrice());


            totalAmount += item.getQuantity() * item.getProduct().getPrice();

            Stock stock = stockRepository.findByProductIdAndWarehouseId(
                    item.getProduct().getId(), item.getWarehouse().getId()
            ).orElse(null);

            // Set available stock details
            if (stock != null) {
                itemDto.setWarehouseQuantity(stock.getQuantity());
                itemDto.setAvailableStock(stock.getQuantity());
            }

            itemDtos.add(itemDto);
        }
        dto.setItems(itemDtos);
        dto.setTotalAmount(totalAmount);

        return dto;
    }
}
