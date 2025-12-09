package org.example.practos81.service;

import org.example.practos81.exception.BadRequestException;
import org.example.practos81.exception.ResourceNotFoundException;
import org.example.practos81.model.Category;
import org.example.practos81.model.Product;
import org.example.practos81.model.Supplier;
import org.example.practos81.repository.CategoryRepository;
import org.example.practos81.repository.ProductRepository;
import org.example.practos81.repository.SupplierRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    @Autowired
    public ProductService(ProductRepository productRepository,
                         CategoryRepository categoryRepository,
                         SupplierRepository supplierRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Товар с ID " + id + " не найден"));
    }

    public List<Product> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategory_CategoryId(categoryId);
    }

    public List<Product> getAvailableProducts() {
        return productRepository.findAvailableProducts();
    }

    public List<Product> searchProducts(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    public Product createProduct(Product product) {
        Category category = categoryRepository.findById(product.getCategory().getCategoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Категория не найдена"));
        
        Supplier supplier = supplierRepository.findById(product.getSupplier().getSupplierId())
            .orElseThrow(() -> new ResourceNotFoundException("Поставщик не найден"));

        product.setCategory(category);
        product.setSupplier(supplier);
        
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product productDetails) {
        Product product = getProductById(id);
        
        Category category = categoryRepository.findById(productDetails.getCategory().getCategoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Категория не найдена"));
        
        Supplier supplier = supplierRepository.findById(productDetails.getSupplier().getSupplierId())
            .orElseThrow(() -> new ResourceNotFoundException("Поставщик не найден"));

        product.setName(productDetails.getName());
        product.setCategory(category);
        product.setSupplier(supplier);
        product.setPrice(productDetails.getPrice());
        product.setStockQuantity(productDetails.getStockQuantity());
        product.setDescription(productDetails.getDescription());

        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        productRepository.delete(product);
    }

    public Product updateStock(Long id, Integer quantity) {
        Product product = getProductById(id);
        int newStock = product.getStockQuantity() + quantity;
        if (newStock < 0) {
            throw new BadRequestException("Недостаточно товара на складе");
        }
        product.setStockQuantity(newStock);
        return productRepository.save(product);
    }
}

