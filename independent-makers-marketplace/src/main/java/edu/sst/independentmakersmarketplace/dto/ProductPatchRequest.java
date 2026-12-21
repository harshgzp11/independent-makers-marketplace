package edu.sst.independentmakersmarketplace.dto;

import java.util.List;

public class ProductPatchRequest {

    private String name;
    private String description;
    private List<String> tags;
    private Long ownerId;

    public ProductPatchRequest() {
    }

    public ProductPatchRequest(String name, String description, List<String> tags, Long ownerId) {
        this.name = name;
        this.description = description;
        this.tags = tags;
        this.ownerId = ownerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
