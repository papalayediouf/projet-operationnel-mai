package com.example.demo.Services;

import com.example.demo.DTO.CreateProductDTO;
import com.example.demo.DTO.ProductResponseDTO;
import com.example.demo.Entity.Product;
import com.example.demo.Exception.BusinessException;
import com.example.demo.Exception.ResourceNotFoundException;
import com.example.demo.Repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional
    public ProductResponseDTO addProduct(CreateProductDTO dto) {
        Product product = new Product();
        apply(product, dto);
        return ProductResponseDTO.from(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponseDTO> listProducts() {
        return productRepository.findAll().stream().map(ProductResponseDTO::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponseDTO getProduct(Long id) {
        return ProductResponseDTO.from(findProduct(id));
    }

    @Transactional
    public ProductResponseDTO updateProduct(Long id, CreateProductDTO dto) {
        Product product = findProduct(id);
        apply(product, dto);
        return ProductResponseDTO.from(productRepository.save(product));
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = findProduct(id);
        // On interdit de supprimer un produit déjà présent dans des commandes (historique)
        if (!product.getOrderDetails().isEmpty()) {
            throw new BusinessException("Impossible de supprimer ce produit : il apparaît dans des commandes");
        }
        productRepository.delete(product);
    }

    public Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable avec l'id " + id));
    }

    private void apply(Product product, CreateProductDTO dto) {
        product.setName(dto.name());
        product.setDescription(dto.description());
        product.setPrice(dto.price());
        product.setStock(dto.stock());
    }
}
