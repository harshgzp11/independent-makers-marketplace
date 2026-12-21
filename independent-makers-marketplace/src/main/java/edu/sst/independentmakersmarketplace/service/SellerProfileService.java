package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.DuplicateResourceException;
import edu.sst.independentmakersmarketplace.exception.ResourceNotFoundException;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SellerProfileService {

    private final SellerProfileRepository sellerProfileRepository;

    public SellerProfileService(SellerProfileRepository sellerProfileRepository) {
        this.sellerProfileRepository = sellerProfileRepository;
    }

    public SellerProfileResponse create(SellerProfileCreateRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        String shopName = validateRequiredText(request.getShopName(), "Shop name");
        String email = validateRequiredText(request.getEmail(), "Email");
        checkEmailNotTaken(email, null);

        SellerProfile profile = new SellerProfile();
        applyProfileFields(profile, shopName, email, request.getShopDescription(), request.getCategories());

        SellerProfile savedProfile = sellerProfileRepository.save(profile);
        return SellerProfileResponse.from(savedProfile);
    }

    public List<SellerProfileResponse> findAll() {
        return toResponseList(sellerProfileRepository.findAll());
    }

    public SellerProfileResponse findById(Long id) {
        SellerProfile profile = getProfileOrThrow(id);
        return SellerProfileResponse.from(profile);
    }

    public SellerProfileResponse replace(Long id, SellerProfileReplaceRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        SellerProfile profile = getProfileOrThrow(id);
        String shopName = validateRequiredText(request.getShopName(), "Shop name");
        String email = validateRequiredText(request.getEmail(), "Email");
        checkEmailNotTaken(email, id);

        applyProfileFields(profile, shopName, email, request.getShopDescription(), request.getCategories());

        SellerProfile savedProfile = sellerProfileRepository.save(profile);
        return SellerProfileResponse.from(savedProfile);
    }

    public SellerProfileResponse patch(Long id, SellerProfilePatchRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        SellerProfile profile = getProfileOrThrow(id);

        if (request.getShopName() != null) {
            String shopName = validateRequiredText(request.getShopName(), "Shop name");
            profile.setShopName(shopName);
        }
        if (request.getEmail() != null) {
            String email = validateRequiredText(request.getEmail(), "Email");
            checkEmailNotTaken(email, id);
            profile.setEmail(email);
        }
        if (request.getShopDescription() != null) {
            profile.setShopDescription(request.getShopDescription().trim());
        }
        if (request.getCategories() != null) {
            profile.setCategories(cleanCategories(request.getCategories()));
        }

        SellerProfile savedProfile = sellerProfileRepository.save(profile);
        return SellerProfileResponse.from(savedProfile);
    }

    public List<SellerProfileResponse> searchByTag(String tag) {
        String searchTag = validateRequiredText(tag, "Search tag");
        return toResponseList(sellerProfileRepository.findDistinctByTag(searchTag));
    }

    private void applyProfileFields(SellerProfile profile,
                                    String shopName,
                                    String email,
                                    String shopDescription,
                                    List<String> rawCategories) {
        profile.setShopName(shopName);
        profile.setEmail(email);
        if (shopDescription != null) {
            profile.setShopDescription(shopDescription.trim());
        } else {
            profile.setShopDescription(null);
        }
        profile.setCategories(cleanCategories(rawCategories));
    }

    private List<SellerProfileResponse> toResponseList(List<SellerProfile> profiles) {
        List<SellerProfileResponse> responses = new ArrayList<>();
        for (SellerProfile profile : profiles) {
            responses.add(SellerProfileResponse.from(profile));
        }
        return responses;
    }

    private SellerProfile getProfileOrThrow(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Profile id is required");
        }
        Optional<SellerProfile> optionalProfile = sellerProfileRepository.findById(id);
        if (optionalProfile.isEmpty()) {
            throw new ResourceNotFoundException("SellerProfile", "id", id);
        }
        return optionalProfile.get();
    }

    private void checkEmailNotTaken(String email, Long currentProfileId) {
        Optional<SellerProfile> existingOptional = sellerProfileRepository.findByEmailIgnoreCase(email);
        if (existingOptional.isPresent()) {
            SellerProfile existing = existingOptional.get();
            if (currentProfileId == null || !existing.getId().equals(currentProfileId)) {
                throw new DuplicateResourceException("SellerProfile", "email", email);
            }
        }
    }

    private String validateRequiredText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        return value.trim();
    }

    private List<String> cleanCategories(List<String> rawCategories) {
        List<String> cleaned = new ArrayList<>();
        if (rawCategories == null) {
            return cleaned;
        }
        for (String category : rawCategories) {
            if (category == null || category.isBlank()) {
                throw new IllegalArgumentException("Categories must not contain blank values");
            }
            String trimmed = category.trim();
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
