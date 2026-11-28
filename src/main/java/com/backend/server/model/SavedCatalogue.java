package com.backend.server.model;

import java.util.List;
import java.util.Map;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * A saved/draft Catalogue Generator configuration — the filter criteria,
 * which slabs were picked, the custom rate typed for each one, and the
 * presentation settings (layout/fields/company details) — so an employee
 * can come back and finish or re-generate it later instead of redoing
 * everything from scratch. Actual slab data is never duplicated here; only
 * the ids + custom rates are kept, resolved back against live inventory
 * when the catalogue is reopened.
 */
@Document("saved_catalogues")
public class SavedCatalogue {

    @Id
    private String id;

    private String customerName;
    private String catalogueName;
    private String status;          // "draft" | "final"

    // ── Filter criteria snapshot (re-appliable when reopened) ──────────────
    private String material;
    private String collection;
    private String location;
    private Double minPrice;
    private Double maxPrice;
    private String thickness;
    private String quality;
    private String availability;

    // ── Selection + pricing ─────────────────────────────────────────────────
    private List<String> selectedSlabIds;
    private Map<String, Double> customRates;   // slabId -> "Your Rate"
    private Map<String, String> customImages;  // slabId -> chosen photo URL

    // ── Presentation settings ───────────────────────────────────────────────
    private String layoutFormat;     // "premium" | "standard" | "quick" | "pricelist"
    private List<String> infoFields;
    private List<String> companyFields;
    private String validity;
    private String salespersonName;
    private String salespersonContact;
    private String catalogueNote;

    private Long createdAt;
    private Long updatedAt;
    private String createdBy;

    public SavedCatalogue() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCatalogueName() { return catalogueName; }
    public void setCatalogueName(String catalogueName) { this.catalogueName = catalogueName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    public String getCollection() { return collection; }
    public void setCollection(String collection) { this.collection = collection; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public Double getMinPrice() { return minPrice; }
    public void setMinPrice(Double minPrice) { this.minPrice = minPrice; }

    public Double getMaxPrice() { return maxPrice; }
    public void setMaxPrice(Double maxPrice) { this.maxPrice = maxPrice; }

    public String getThickness() { return thickness; }
    public void setThickness(String thickness) { this.thickness = thickness; }

    public String getQuality() { return quality; }
    public void setQuality(String quality) { this.quality = quality; }

    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }

    public List<String> getSelectedSlabIds() { return selectedSlabIds; }
    public void setSelectedSlabIds(List<String> selectedSlabIds) { this.selectedSlabIds = selectedSlabIds; }

    public Map<String, Double> getCustomRates() { return customRates; }
    public void setCustomRates(Map<String, Double> customRates) { this.customRates = customRates; }

    public Map<String, String> getCustomImages() { return customImages; }
    public void setCustomImages(Map<String, String> customImages) { this.customImages = customImages; }

    public String getLayoutFormat() { return layoutFormat; }
    public void setLayoutFormat(String layoutFormat) { this.layoutFormat = layoutFormat; }

    public List<String> getInfoFields() { return infoFields; }
    public void setInfoFields(List<String> infoFields) { this.infoFields = infoFields; }

    public List<String> getCompanyFields() { return companyFields; }
    public void setCompanyFields(List<String> companyFields) { this.companyFields = companyFields; }

    public String getValidity() { return validity; }
    public void setValidity(String validity) { this.validity = validity; }

    public String getSalespersonName() { return salespersonName; }
    public void setSalespersonName(String salespersonName) { this.salespersonName = salespersonName; }

    public String getSalespersonContact() { return salespersonContact; }
    public void setSalespersonContact(String salespersonContact) { this.salespersonContact = salespersonContact; }

    public String getCatalogueNote() { return catalogueNote; }
    public void setCatalogueNote(String catalogueNote) { this.catalogueNote = catalogueNote; }

    public Long getCreatedAt() { return createdAt; }
    public void setCreatedAt(Long createdAt) { this.createdAt = createdAt; }

    public Long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Long updatedAt) { this.updatedAt = updatedAt; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}
