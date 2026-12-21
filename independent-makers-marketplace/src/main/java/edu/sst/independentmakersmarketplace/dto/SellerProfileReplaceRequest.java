package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public class SellerProfileReplaceRequest {

    @NotBlank(message = "Shop name is required")
    private String shopName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    private String email;

    private String shopDescription;
    private List<String> categories;

    public SellerProfileReplaceRequest() {
    }

    public SellerProfileReplaceRequest(String shopName, String email, String shopDescription, List<String> categories) {
        this.shopName = shopName;
        this.email = email;
        this.shopDescription = shopDescription;
        this.categories = categories;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getShopDescription() {
        return shopDescription;
    }

    public void setShopDescription(String shopDescription) {
        this.shopDescription = shopDescription;
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCategories(List<String> categories) {
        this.categories = categories;
    }
}
