package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.ProductCreateRequest;
import edu.sst.independentmakersmarketplace.dto.ProductPatchRequest;
import edu.sst.independentmakersmarketplace.dto.ProductReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.ResourceNotFoundException;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final SellerProfileRepository sellerProfileRepository;

    public ProductService(ProductRepository productRepository,
                          SellerProfileRepository sellerProfileRepository) {
        this.productRepository = productRepository;
        this.sellerProfileRepository = sellerProfileRepository;
    }

    public ProductResponse create(ProductCreateRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        String name = validateRequiredText(request.getName(), "Product name");
        SellerProfile owner = getOwnerOrThrow(request.getOwnerId());

        Product product = new Product();
        applyProductFields(product, name, request.getDescription(), request.getTags(), owner);

        Product savedProduct = productRepository.save(product);
        return ProductResponse.from(savedProduct);
    }

    public List<ProductResponse> findAll() {
        return toResponseList(productRepository.findAll());
    }

    public ProductResponse findById(Long id) {
        Product product = getProductOrThrow(id);
        return ProductResponse.from(product);
    }

    public ProductResponse replace(Long id, ProductReplaceRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        Product product = getProductOrThrow(id);
        String name = validateRequiredText(request.getName(), "Product name");
        SellerProfile owner = getOwnerOrThrow(request.getOwnerId());

        applyProductFields(product, name, request.getDescription(), request.getTags(), owner);

        Product savedProduct = productRepository.save(product);
        return ProductResponse.from(savedProduct);
    }

    public ProductResponse patch(Long id, ProductPatchRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        Product product = getProductOrThrow(id);

        if (request.getName() != null) {
            String name = validateRequiredText(request.getName(), "Product name");
            product.setName(name);
        }
        if (request.getDescription() != null) {
            product.setDescription(request.getDescription().trim());
        }
        if (request.getTags() != null) {
            product.setTags(cleanTags(request.getTags()));
        }
        if (request.getOwnerId() != null) {
            SellerProfile newOwner = getOwnerOrThrow(request.getOwnerId());
            product.setOwner(newOwner);
        }

        Product savedProduct = productRepository.save(product);
        return ProductResponse.from(savedProduct);
    }

    public List<ProductResponse> searchByTag(String tag) {
        String searchTag = validateRequiredText(tag, "Search tag");
        return toResponseList(productRepository.findDistinctByTag(searchTag));
    }

    public List<ProductResponse> findByOwnerId(Long ownerId) {
        if (ownerId == null) {
            throw new IllegalArgumentException("Owner id is required");
        }
        if (!sellerProfileRepository.existsById(ownerId)) {
            throw new ResourceNotFoundException("SellerProfile", "id", ownerId);
        }

        return toResponseList(productRepository.findByOwner_Id(ownerId));
    }

    private void applyProductFields(Product product,
                                    String name,
                                    String description,
                                    List<String> rawTags,
                                    SellerProfile owner) {
        product.setName(name);
        if (description != null) {
            product.setDescription(description.trim());
        } else {
            product.setDescription(null);
        }
        product.setTags(cleanTags(rawTags));
        product.setOwner(owner);
    }

    private List<ProductResponse> toResponseList(List<Product> products) {
        List<ProductResponse> responses = new ArrayList<>();
        for (Product product : products) {
            responses.add(ProductResponse.from(product));
        }
        return responses;
    }

    private Product getProductOrThrow(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Product id is required");
        }
        Optional<Product> optionalProduct = productRepository.findById(id);
        if (optionalProduct.isEmpty()) {
            throw new ResourceNotFoundException("Product", "id", id);
        }
        return optionalProduct.get();
    }

    private SellerProfile getOwnerOrThrow(Long ownerId) {
        if (ownerId == null) {
            throw new IllegalArgumentException("Owner id is required");
        }
        Optional<SellerProfile> optionalOwner = sellerProfileRepository.findById(ownerId);
        if (optionalOwner.isEmpty()) {
            throw new ResourceNotFoundException("SellerProfile", "id", ownerId);
        }
        return optionalOwner.get();
    }

    private String validateRequiredText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        return value.trim();
    }

    private List<String> cleanTags(List<String> rawTags) {
        List<String> cleaned = new ArrayList<>();
        if (rawTags == null) {
            return cleaned;
        }
        for (String tag : rawTags) {
            if (tag == null || tag.isBlank()) {
                throw new IllegalArgumentException("Tags must not contain blank values");
            }
            String trimmed = tag.trim();
            if (!containsIgnoreCase(cleaned, trimmed)) {
                cleaned.add(trimmed);
            }
        }
        return cleaned;
    }

    private boolean containsIgnoreCase(List<String> values, String candidate) {
        for (String existing : values) {
            if (existing.equalsIgnoreCase(candidate)) {
                return true;
            }
        }
        return false;
    }
}
