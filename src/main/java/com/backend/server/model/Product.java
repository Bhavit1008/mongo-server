package com.backend.server.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("Product")
public class Product {

	@Id
    private String id;
	private String category;
    private String productCode;
    private String slabNumber;
    private String godownLocation;
    /** Sub-godown within godownLocation, for godowns that are split (e.g. Kishangarh: Showroom / Main Godown / Small Godown). Empty otherwise. */
    private String subGodown;
    private String productQuality;
    private String productFinished;
    private float productLength;
    private float productHeight;
    private float productThickness;
    private float productWidth;
    private float productWeight;
    private int numberOfPeice;
    private int quantity;
    
    private double exFactoryCost;
    private double freightCost;
    private double miscellaneousCost;
    private double inHouseCost;
    private double sellingCost;
    private double royaltyCost;
    
    private String status;
    private String description;

    private double size;

    /** Piece count from the SLAB ENTRY GRID specifically — sum of each grid row's own Qty, independent of the top-level quantity. */
    private int gridQuantity;
    /** Sqft from the SLAB ENTRY GRID specifically — independent of size, which is driven by SLAB DETAILS' Size L x W x Quantity. */
    private double gridSqft;

    private String imageUrl;
    private List<String> imageUrls;
    /** Which of imageUrls (Slabs only, for now) is the chosen thumbnail — used in preference to the piece/gallery fallback everywhere a product's photo is shown. */
    private String favoriteImageUrl;

    /** Captured when a product is marked Sold — who it was sold to. */
    private String partyName;
    /** Captured when a Slab is marked Sold — how many slabs were sold. */
    private int soldQuantity;
    /** Captured when a Slab is marked Sold — the running sqft sold. */
    private double soldSqft;
    /** Captured when a Block is marked Sold — the weight sold, in tons. */
    private double weightSold;
    /** Captured when a product is marked Sold — the actual date of sale, picked in the Sold form (epoch millis). */
    private Long soldDate;

    private List<SlabPieces> pieces;

	private double totalArea;

	private double rate;
	private double rateQty;

	private double royaltyQty;

	private double freightQty;

	private Long createdAt;

	/** Links a Block back to the catalogue (Marble Master) record it was created from. */
	private String catalogueItemId;

	/** Frozen snapshot of the source block's own details, set only on a Slab that was converted from a Block. */
	private SourceBlockDetails sourceBlock;

	public Product() {
	}

	public Product(String id, String category, String productCode, String godownLocation, String productQuality, 
			String productFinished, float productLength, float productHeight, float productThickness, 
			float productWidth, float weight, int numberOfPeice, int quantity, double exFactoryCost, 
			double freightCost, double miscellaneousCost, double inHouseCost, double sellingCost, double royaltyCost, 
			String status, String description , List pieces, double totalArea) {
		this.id = id;
		this.category = category;
		this.productCode = productCode;
		this.godownLocation = godownLocation;
		this.productQuality = productQuality;
		this.productFinished = productFinished;
		this.productLength = productLength;
		this.productHeight = productHeight;
		this.productThickness = productThickness;
		this.productWidth = productWidth;
		this.productWeight = weight;
		this.numberOfPeice = numberOfPeice;
		this.quantity = quantity;
		this.exFactoryCost = exFactoryCost;
		this.freightCost = freightCost;
		this.miscellaneousCost = miscellaneousCost;
		this.inHouseCost = inHouseCost;
		this.sellingCost = sellingCost;
		this.royaltyCost = royaltyCost;
		this.status = status;
		this.description = description;
		this.setPieces(pieces);
		this.totalArea = totalArea;
	}

	public Product(String id, String category, String productCode, String godownLocation, String productQuality, String productFinished, float productLength, float productHeight, float productThickness, float productWidth, float productWeight, int numberOfPeice, int quantity, double exFactoryCost, double freightCost, double miscellaneousCost, double inHouseCost, double sellingCost, double royaltyCost, String status, String description, String imageUrl, List<SlabPieces> pieces, double totalArea, double rate, double rateQty, double royaltyQty, double freightQty) {
		this.id = id;
		this.category = category;
		this.productCode = productCode;
		this.godownLocation = godownLocation;
		this.productQuality = productQuality;
		this.productFinished = productFinished;
		this.productLength = productLength;
		this.productHeight = productHeight;
		this.productThickness = productThickness;
		this.productWidth = productWidth;
		this.productWeight = productWeight;
		this.numberOfPeice = numberOfPeice;
		this.quantity = quantity;
		this.exFactoryCost = exFactoryCost;
		this.freightCost = freightCost;
		this.miscellaneousCost = miscellaneousCost;
		this.inHouseCost = inHouseCost;
		this.sellingCost = sellingCost;
		this.royaltyCost = royaltyCost;
		this.status = status;
		this.description = description;
		this.imageUrl = imageUrl;
		this.pieces = pieces;
		this.totalArea = totalArea;
		this.rate = rate;
		this.rateQty = rateQty;
		this.royaltyQty = royaltyQty;
		this.freightQty = freightQty;
	}

	public double getRate() {
		return rate;
	}

	public void setRate(double rate) {
		this.rate = rate;
	}

	public double getRateQty() {
		return rateQty;
	}

	public void setRateQty(double rateQty) {
		this.rateQty = rateQty;
	}

	public double getRoyaltyQty() {
		return royaltyQty;
	}

	public void setRoyaltyQty(double royaltyQty) {
		this.royaltyQty = royaltyQty;
	}

	public double getFreightQty() {
		return freightQty;
	}

	public void setFreightQty(double freightQty) {
		this.freightQty = freightQty;
	}

	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getProductCode() {
		return productCode;
	}
	public void setProductCode(String productCode) {
		this.productCode = productCode;
	}
	public String getSlabNumber() {
		return slabNumber;
	}
	public void setSlabNumber(String slabNumber) {
		this.slabNumber = slabNumber;
	}
	public String getSubGodown() {
		return subGodown;
	}

	public void setSubGodown(String subGodown) {
		this.subGodown = subGodown;
	}

	public String getGodownLocation() {
		return godownLocation;
	}
	public void setGodownLocation(String godownLocation) {
		this.godownLocation = godownLocation;
	}
	public String getProductQuality() {
		return productQuality;
	}
	public void setProductQuality(String productQuality) {
		this.productQuality = productQuality;
	}
	public String getProductFinished() {
		return productFinished;
	}
	public void setProductFinished(String productFinished) {
		this.productFinished = productFinished;
	}
	public float getProductLength() {
		return productLength;
	}
	public void setProductLength(float productLength) {
		this.productLength = productLength;
	}
	public float getProductHeight() {
		return productHeight;
	}
	public void setProductHeight(float productHeight) {
		this.productHeight = productHeight;
	}
	public float getProductThickness() {
		return productThickness;
	}
	public void setProductThickness(float productThickness) {
		this.productThickness = productThickness;
	}
	public float getProductWidth() {
		return productWidth;
	}
	public void setProductWidth(float productWidth) {
		this.productWidth = productWidth;
	}
	public float getProductWeight() {
		return productWeight;
	}
	public void setProductWeight(float productWeight) {
		this.productWeight = productWeight;
	}
	public int getNumberOfPeice() {
		return numberOfPeice;
	}
	public void setNumberOfPeice(int numberOfPeice) {
		this.numberOfPeice = numberOfPeice;
	}
	public int getQuantity() {
		return quantity;
	}
	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}
	public double getExFactoryCost() {
		return exFactoryCost;
	}
	public void setExFactoryCost(double exFactoryCost) {
		this.exFactoryCost = exFactoryCost;
	}
	public double getFreightCost() {
		return freightCost;
	}
	public void setFreightCost(double freightCost) {
		this.freightCost = freightCost;
	}
	public double getMiscellaneousCost() {
		return miscellaneousCost;
	}
	public void setMiscellaneousCost(double miscellaneousCost) {
		this.miscellaneousCost = miscellaneousCost;
	}
	public double getInHouseCost() {
		return inHouseCost;
	}
	public void setInHouseCost(double inHouseCost) {
		this.inHouseCost = inHouseCost;
	}
	public double getSellingCost() {
		return sellingCost;
	}
	public void setSellingCost(double sellingCost) {
		this.sellingCost = sellingCost;
	}
	public double getRoyaltyCost() {
		return royaltyCost;
	}
	public void setRoyaltyCost(double royaltyCost) {
		this.royaltyCost = royaltyCost;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getCategory() {
		return category;
	}
	public void setCategory(String category) {
		this.category = category;
	}

	public List<SlabPieces> getPieces() {
		return pieces;
	}

	public void setPieces(List<SlabPieces> pieces) {
		this.pieces = pieces;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	public List<String> getImageUrls() {
		return imageUrls;
	}

	public void setImageUrls(List<String> imageUrls) {
		this.imageUrls = imageUrls;
	}

	public String getFavoriteImageUrl() {
		return favoriteImageUrl;
	}

	public void setFavoriteImageUrl(String favoriteImageUrl) {
		this.favoriteImageUrl = favoriteImageUrl;
	}

	public double getTotalArea() {
		return totalArea;
	}

	public void setTotalArea(double totalArea) {
		this.totalArea = totalArea;
	}

	public Long getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Long createdAt) {
		this.createdAt = createdAt;
	}

	public String getCatalogueItemId() {
		return catalogueItemId;
	}

	public void setCatalogueItemId(String catalogueItemId) {
		this.catalogueItemId = catalogueItemId;
	}

	public SourceBlockDetails getSourceBlock() {
		return sourceBlock;
	}

	public void setSourceBlock(SourceBlockDetails sourceBlock) {
		this.sourceBlock = sourceBlock;
	}

	public double getSize() {
		return size;
	}

	public void setSize(double size) {
		this.size = size;
	}

	public int getGridQuantity() {
		return gridQuantity;
	}

	public void setGridQuantity(int gridQuantity) {
		this.gridQuantity = gridQuantity;
	}

	public double getGridSqft() {
		return gridSqft;
	}

	public void setGridSqft(double gridSqft) {
		this.gridSqft = gridSqft;
	}

	public String getPartyName() {
		return partyName;
	}

	public void setPartyName(String partyName) {
		this.partyName = partyName;
	}

	public int getSoldQuantity() {
		return soldQuantity;
	}

	public void setSoldQuantity(int soldQuantity) {
		this.soldQuantity = soldQuantity;
	}

	public double getSoldSqft() {
		return soldSqft;
	}

	public void setSoldSqft(double soldSqft) {
		this.soldSqft = soldSqft;
	}

	public double getWeightSold() {
		return weightSold;
	}

	public void setWeightSold(double weightSold) {
		this.weightSold = weightSold;
	}

	public Long getSoldDate() {
		return soldDate;
	}

	public void setSoldDate(Long soldDate) {
		this.soldDate = soldDate;
	}
}
