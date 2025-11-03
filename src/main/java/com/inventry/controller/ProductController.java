package com.inventry.controller;

import com.inventry.dto.ProductDto;
import com.inventry.dto.ProductHistoryDto;
import com.inventry.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
@Tag(
        name = "Product Management",
        description = "APIs for managing products, their categories, stock updates, and supplier associations. " +
                "Accessible to ADMIN, MANAGER, SALES, AUDITOR, and CUSTOMER roles."
)

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private static final Logger logger = LogManager.getLogger(ProductController.class);
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // ===== CRUD for Products =====

    @Operation(
            summary = "Create a new product",
            description = "Creates a new product record. Only users with roles ADMIN or MANAGER are allowed."
    )

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PostMapping
    public ResponseEntity<ProductDto> addProduct(
            @RequestBody(description = "Product details to create", required = true)
            @Valid @org.springframework.web.bind.annotation.RequestBody ProductDto productDto) {
        logger.info("Creating product: {}", productDto.getName());
        ProductDto created = productService.addProduct(productDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(
            summary = "Update existing product",
            description = "Updates an existing product by ID. Only users with roles ADMIN or MANAGER are allowed."
    )

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(
            @Parameter(description = "Product ID to update", required = true)
            @PathVariable Long id,
            @RequestBody(description = "Updated product details", required = true)
            @Valid @org.springframework.web.bind.annotation.RequestBody ProductDto productDto) {
        logger.info("Updating product with ID: {}", id);
        ProductDto updated = productService.updateProduct(id, productDto);
        return ResponseEntity.ok(updated);
    }

    @Operation(
            summary = "Delete product by ID",
            description = "Deletes a product from the database. Only ADMIN and MANAGER roles can perform this action."
    )

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @Parameter(description = "Product ID to delete", required = true)
            @PathVariable Long id) {
        logger.info("Deleting product with ID: {}", id);
        productService.deleteProduct(id);
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Get all products with filters and pagination",
            description = "Fetches a paginated list of all products with optional filters such as categoryId, name, or SKU. " +
                    "Accessible by ADMIN, MANAGER, SALES, AUDITOR, and CUSTOMER roles."
    )

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'SALES', 'AUDITOR', 'CUSTOMER')")
    @GetMapping
    public ResponseEntity<Page<ProductDto>> listAllProducts(
            @Parameter(description = "Filter by Category ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "Filter by Product Name") @RequestParam(required = false) String name,
            @Parameter(description = "Filter by SKU") @RequestParam(required = false) String sku,
            @Parameter(description = "Page number for pagination (default 0)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (default 10)") @RequestParam(defaultValue = "10") int size) {

        logger.info("Fetching products with filters categoryId={}, name={}, sku={}, page={}, size={}",
                categoryId, name, sku, page, size);

        Page<ProductDto> products = productService.getAllProducts(categoryId, name, sku, page, size);
        return ResponseEntity.ok(products);
    }

    @Operation(
            summary = "Get product by ID",
            description = "Retrieves a single product by its ID. Accessible to ADMIN, MANAGER, SALES, AUDITOR, and CUSTOMER roles."
    )

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'SALES', 'AUDITOR', 'CUSTOMER')")
    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(
            @Parameter(description = "Product ID to fetch", required = true)
            @PathVariable Long id) {
        logger.info("Fetching product by ID: {}", id);
        ProductDto dto = productService.getProductById(id);
        return ResponseEntity.ok(dto);
    }

    // ===== Search Products =====

    @Operation(
            summary = "Search products by query and date filters",
            description = "Searches for products using query text, date range, and pagination parameters."
    )

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'SALES', 'AUDITOR', 'CUSTOMER')")
    @GetMapping("/search")
    public ResponseEntity<Page<ProductDto>> searchProducts(
            @Parameter(description = "Search text for product name or SKU") @RequestParam(required = false) String query,
            @Parameter(description = "Page number for pagination (default 0)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (default 10)") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Start date for filtering (ISO format)") @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @Parameter(description = "End date for filtering (ISO format)") @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate
    ) {
        logger.info("Searching products. query='{}', page={}, size={}, fromDate={}, toDate={}",
                query, page, size, fromDate, toDate);
        Page<ProductDto> result = productService.searchProducts(query, page, size, fromDate, toDate);
        return ResponseEntity.ok(result);
    }

    // ===== Product History =====

    @Operation(
            summary = "Fetch product history records",
            description = "Retrieves paginated product history entries. Accessible only by ADMIN, MANAGER, and AUDITOR roles."
    )

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'AUDITOR')")
    @GetMapping("/history")
    public ResponseEntity<Page<ProductHistoryDto>> getAllProductHistory(
            @Parameter(description = "Page number for pagination (default 0)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (default 10)") @RequestParam(defaultValue = "10") int size) {
        logger.info("Fetching product history records, page={}, size={}", page, size);
        return ResponseEntity.ok(productService.getAllProductHistory(page, size));
    }

    @Operation(
            summary = "Get products by supplier ID",
            description = "Fetches all products supplied by a specific supplier ID."
    )

    @GetMapping("/supplier/{supplierId}")
    public ResponseEntity<List<ProductDto>> getProductsBySupplier(
            @Parameter(description = "Supplier ID to fetch products for", required = true)
            @PathVariable Long supplierId) {
        List<ProductDto> products = productService.getProductsBySupplierId(supplierId);
        return ResponseEntity.ok(products);
    }
}
