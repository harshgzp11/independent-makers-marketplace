package edu.sst.independentmakersmarketplace.dto;

import edu.sst.independentmakersmarketplace.entity.SellerProfile;

import java.util.ArrayList;
import java.util.List;

public class SellerProfileResponse {

    private Long id;
    private String shopName;
    private String email;
    private String shopDescription;
    private List<String> categories;

    public SellerProfileResponse() {
    }

    public static SellerProfileResponse from(SellerProfile profile) {
        SellerProfileResponse response = new SellerProfileResponse();
        response.setId(profile.getId());
        response.setShopName(profile.getShopName());
        response.setEmail(profile.getEmail());
        response.setShopDescription(profile.getShopDescription());

        List<String> categoryList = new ArrayList<>();
        if (profile.getCategories() != null) {
            for (String category : profile.getCategories()) {
                categoryList.add(category);
            }
        }
        response.setCategories(categoryList);

        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
