package com.inventry.service.serviceimpl;

import com.inventry.dto.ProductDto;
import com.inventry.dto.ProductHistoryDto;
import com.inventry.exception.BadRequestException;
import com.inventry.exception.CategoryNotFoundException;
import com.inventry.exception.ProductNotFoundException;
import com.inventry.mapper.ProductHistoryMapper;
import com.inventry.mapper.ProductMapper;
import com.inventry.model.*;
import com.inventry.repository.*;
import com.inventry.service.ProductService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    private static final Logger logger = LogManager.getLogger(ProductServiceImpl.class);

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final StockRepository stockRepository;
    private final SupplierRepository supplierRepository;
    private final WarehouseRepository warehouseRepository;
    private final ProductHistoryRepository productHistoryRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    public ProductServiceImpl(ProductRepository productRepository,
                              CategoryRepository categoryRepository,
                              StockRepository stockRepository,
                              SupplierRepository supplierRepository,
                              WarehouseRepository warehouseRepository,
                              ProductHistoryRepository productHistoryRepository,
                              UserRepository userRepository, ModelMapper modelMapper) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.stockRepository = stockRepository;
        this.supplierRepository = supplierRepository;
        this.warehouseRepository = warehouseRepository;
        this.productHistoryRepository = productHistoryRepository;
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
    }

    // --------------------------------------------------
    // CRUD Methods
    // --------------------------------------------------

    @Override
    public ProductDto addProduct(ProductDto dto) {
        logger.info("Adding product: {}", dto.getName());

        // Validate category ID before proceeding
        if (dto.getCategoryId() == null) {
            throw new BadRequestException("Category ID must be provided");
        }

        // Fetch category or throw if not found
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new CategoryNotFoundException(dto.getCategoryId()));

        // Fetch all suppliers if provided
        Set<Supplier> suppliers = (dto.getSupplierIds() != null)
                ? supplierRepository.findAllById(dto.getSupplierIds()).stream().collect(Collectors.toSet())
                : Set.of();

        // Fetch warehouse if provided
        Warehouse warehouse = null;
        if (dto.getWarehouseId() != null) {
            warehouse = warehouseRepository.findById(dto.getWarehouseId())
                    .orElseThrow(() -> new BadRequestException("Warehouse not found: " + dto.getWarehouseId()));
        }

        // Always generate a new SKU based on product name
        dto.setSku(generateSku(dto.getName()));

        final Warehouse finalWarehouse = warehouse;
        final Set<Supplier> finalSuppliers = suppliers;

        // Check if an identical product already exists (same name, price, warehouse, suppliers)
        Optional<Product> existingOpt = productRepository.findAll().stream()
                .filter(p -> p.getName().equalsIgnoreCase(dto.getName()))
                .filter(p -> p.getPrice().equals(dto.getPrice()))
                .filter(p -> (finalWarehouse == null && p.getWarehouse() == null)
                        || (finalWarehouse != null && p.getWarehouse() != null
                        && p.getWarehouse().getId().equals(finalWarehouse.getId())))
                .filter(p -> p.getSuppliers().equals(finalSuppliers))
                .findFirst();

        Product saved;
        if (existingOpt.isPresent()) {
            // If product exists, update stock instead of creating duplicate
            Product existing = existingOpt.get();
            existing.setStock(existing.getStock() + (dto.getStock() != null ? dto.getStock() : 0));
            existing.setSuppliers(suppliers);
            existing.setWarehouse(warehouse);
            existing.setUpdatedAt(LocalDateTime.now());
            saved = productRepository.save(existing);
            saveProductHistory(saved, "UPDATE");
        } else {
            // Create and save a completely new product
            Product product = ProductMapper.toEntity(dto, category, List.of(), suppliers, warehouse);
            product.setCreatedAt(LocalDateTime.now());
            product.setUpdatedAt(LocalDateTime.now());
            saved = productRepository.save(product);
            saveProductHistory(saved, "INSERT");
        }

        // Handle stock update if stock and warehouse are provided
        if (warehouse != null && dto.getStock() != null && dto.getStock() > 0) {
            updateStock(saved, warehouse, dto.getStock());
        }

        return ProductMapper.toDto(saved);
    }

    @Override
    public ProductDto updateProduct(Long id, ProductDto dto) {
        logger.info("Updating product with ID: {}", id);

        // Fetch existing product or throw exception
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        // Fetch category or throw exception
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new CategoryNotFoundException(dto.getCategoryId()));

        // Fetch all suppliers if provided
        Set<Supplier> suppliers = (dto.getSupplierIds() != null)
                ? supplierRepository.findAllById(dto.getSupplierIds()).stream().collect(Collectors.toSet())
                : Set.of();

        // Update basic product details
        existing.setName(dto.getName());
        existing.setSku(generateSku(dto.getName())); // Regenerate SKU on update
        existing.setDescription(dto.getDescription());
        existing.setPrice(dto.getPrice());
        existing.setUnit(dto.getUnit());
        existing.setCategory(category);
        existing.setSuppliers(suppliers);

        // Handle warehouse association if provided
        Warehouse warehouse = null;
        if (dto.getWarehouseId() != null) {
            warehouse = warehouseRepository.findById(dto.getWarehouseId())
                    .orElseThrow(() -> new BadRequestException("Warehouse not found: " + dto.getWarehouseId()));
        }
        existing.setWarehouse(warehouse);

        // Update stock quantity for the specific warehouse
        if (dto.getStock() != null && warehouse != null) {
            updateStockAbsolute(existing, warehouse, dto.getStock());
        }

        existing.setUpdatedAt(LocalDateTime.now());
        Product updated = productRepository.save(existing);
        saveProductHistory(updated, "UPDATE");
        return ProductMapper.toDto(updated);
    }

    @Override
    public void deleteProduct(Long id) {
        logger.warn("Deleting product with ID: {}", id);

        // Find product or throw if not found
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        // Save delete history before removal
        saveProductHistory(product, "DELETE");
        productRepository.deleteById(id);
    }

    @Override
    public ProductDto getProductById(Long id) {
        logger.info("Fetching product by ID: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return ProductMapper.toDto(product);
    }

    // --------------------------------------------------
    // Pagination and Filtering Methods
    // --------------------------------------------------

    @Override
    public Page<ProductDto> getAllProducts(Long categoryId, String search, String sortBy, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy != null ? sortBy : "createdAt").descending());
        Page<Product> products;

        // Filter products based on category or search keyword
        if (categoryId != null) {
            products = productRepository.findByCategoryId(categoryId, pageable);
        } else if (search != null && !search.isBlank()) {
            products = productRepository.searchByKeyword(search, pageable);
        } else {
            products = productRepository.findAll(pageable);
        }
        return products.map(ProductMapper::toDto);
    }

    @Override
    public Page<ProductDto> getAllProducts(Long categoryId, String search, String sortBy,
                                           int page, int size, LocalDateTime startDate, LocalDateTime endDate) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy != null ? sortBy : "createdAt").descending());
        Page<Product> products;

        // Filter products based on date range, category, or keyword
        if (startDate != null && endDate != null) {
            products = productRepository.findByCreatedAtBetween(startDate, endDate, pageable);
        } else if (categoryId != null) {
            products = productRepository.findByCategoryId(categoryId, pageable);
        } else if (search != null && !search.isBlank()) {
            products = productRepository.searchByKeyword(search, pageable);
        } else {
            products = productRepository.findAll(pageable);
        }
        return products.map(ProductMapper::toDto);
    }

    @Override
    public Page<ProductDto> searchProducts(String keyword, int page, int size,
                                           LocalDateTime fromDate, LocalDateTime toDate) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasDateRange = fromDate != null && toDate != null;

        // Determine search criteria based on provided filters
        Page<Product> products;
        if (hasKeyword && hasDateRange) {
            products = productRepository.findByCreatedAtBetweenAndKeyword(fromDate, toDate, keyword.trim(), pageable);
        } else if (hasKeyword) {
            products = productRepository.searchByKeyword(keyword.trim(), pageable);
        } else if (hasDateRange) {
            products = productRepository.findByCreatedAtBetween(fromDate, toDate, pageable);
        } else {
            products = productRepository.findAll(pageable);
        }

        // Throw exception if no records found
        if (products.isEmpty()) {
            throw new ProductNotFoundException("No products found with the given filters");
        }

        return products.map(ProductMapper::toDto);
    }

    @Override
    public Page<ProductHistoryDto> getAllProductHistory(int page, int size) {
        logger.info("Fetching product history records with pagination: page={}, size={}", page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by("modifiedDate").descending());
        Page<ProductHistory> historyPage = productHistoryRepository.findAll(pageable);
        return historyPage.map(ProductHistoryMapper::toDto);
    }

    // --------------------------------------------------
    // Helper Methods
    // --------------------------------------------------

    // Generate SKU dynamically from product name
    private String generateSku(String productName) {
        String prefix = productName.length() >= 3
                ? productName.substring(0, 3).toUpperCase()
                : productName.toUpperCase();
        return prefix + "-" + System.currentTimeMillis();
    }

    // Retrieve current authenticated username for audit logs
    private String getCurrentUserName() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            String loginId = auth.getName();
            return userRepository.findByUsername(loginId)
                    .map(User::getName)
                    .orElse(loginId);
        }
        return "SYSTEM";
    }

    // Save product changes to product history table
    private void saveProductHistory(Product product, String action) {
        ProductHistory history = new ProductHistory();
        history.setProductId(product.getId());
        history.setName(product.getName());
        history.setSku(product.getSku());
        history.setDescription(product.getDescription());
        history.setPrice(product.getPrice());
        history.setStock(product.getStock());
        history.setUnit(product.getUnit());
        history.setActive(product.isActive());
        history.setCategory(product.getCategory());
        history.setWarehouse(product.getWarehouse());

        if (product.getSuppliers() != null && !product.getSuppliers().isEmpty()) {
            history.setSupplier(product.getSuppliers().iterator().next());
        }

        history.setAction(action);
        history.setModifiedBy(getCurrentUserName());
        history.setModifiedDate(LocalDateTime.now());

        productHistoryRepository.save(history);
    }

    // Update stock incrementally for a given product and warehouse
    private void updateStock(Product product, Warehouse warehouse, Integer quantity) {
        Optional<Stock> stockOpt = stockRepository.findByProductIdAndWarehouseId(product.getId(), warehouse.getId());
        Stock stock;
        if (stockOpt.isPresent()) {
            stock = stockOpt.get();
            stock.setQuantity(quantity);
        } else {
            stock = new Stock();
            stock.setProduct(product);
            stock.setWarehouse(warehouse);
            stock.setQuantity(quantity);
        }
        stockRepository.save(stock);

        // Recalculate total stock across all warehouses
        int totalStock = stockRepository.findByProductId(product.getId())
                .stream().mapToInt(Stock::getQuantity).sum();
        product.setStock(totalStock);
        productRepository.save(product);
    }

    /** Overwrite stock value for a specific product and warehouse */
    private void updateStockAbsolute(Product product, Warehouse warehouse, Integer quantity) {
        Optional<Stock> stockOpt = stockRepository.findByProductIdAndWarehouseId(product.getId(), warehouse.getId());
        Stock stock;
        if (stockOpt.isPresent()) {
            stock = stockOpt.get();
            stock.setQuantity(quantity); // Overwrite quantity directly
        } else {
            stock = new Stock();
            stock.setProduct(product);
            stock.setWarehouse(warehouse);
            stock.setQuantity(quantity);
        }
        stockRepository.save(stock);

        // Update total stock count across all warehouses
        int totalStock = stockRepository.findByProductId(product.getId())
                .stream().mapToInt(Stock::getQuantity).sum();
        product.setStock(totalStock);
        productRepository.save(product);
    }

    @Override
    public List<ProductDto> getProductsBySupplierId(Long supplierId) {
        // Fetch all products associated with the given supplier
        List<Product> products = productRepository.findBySuppliers_Id(supplierId);

        // Map products to DTOs and include supplier info
        return products.stream().map(product -> {
            ProductDto dto = new ProductDto();
            dto.setId(product.getId());
            dto.setName(product.getName());
            dto.setSku(product.getSku());
            dto.setDescription(product.getDescription());
            dto.setPrice(product.getPrice());
            dto.setStock(product.getStock());
            dto.setCategoryId(product.getCategory().getId());
            dto.setWarehouseId(product.getWarehouse().getId());

            if (product.getSuppliers() != null) {
                Set<Long> supplierIds = product.getSuppliers().stream()
                        .map(Supplier::getId)
                        .collect(Collectors.toSet());
                Set<String> supplierNames = product.getSuppliers().stream()
                        .map(Supplier::getName)
                        .collect(Collectors.toSet());

                dto.setSupplierIds(supplierIds);
                dto.setSupplierNames(supplierNames);
            }

            return dto;
        }).collect(Collectors.toList());
    }

}
