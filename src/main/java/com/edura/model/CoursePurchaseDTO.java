package com.edura.model;

public class CoursePurchaseDTO {
    private String userId;
    private String courseId;
    private String courseTitle;
    private String imagePath;
    private String purchaseDate;
    private double pricePaid;
    private String paymentMethod;
    private String mcqsetId;
    private String moduleNo;
   private String isCourseCompleted;
    
    

    public CoursePurchaseDTO() {
		super();
	}
	// getters and setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(String purchaseDate) { this.purchaseDate = purchaseDate; }

    public double getPricePaid() { return pricePaid; }
    public void setPricePaid(double pricePaid) { this.pricePaid = pricePaid; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
	public String getMcqsetId() {
		return mcqsetId;
	}
	public void setMcqsetId(String mcqsetId) {
		this.mcqsetId = mcqsetId;
	}
	public String getModuleNo() {
		return moduleNo;
	}
	public void setModuleNo(String moduleNo) {
		this.moduleNo = moduleNo;
	}
	public String getIsCourseCompleted() {
		return isCourseCompleted;
	}
	public void setIsCourseCompleted(String isCourseCompleted) {
		this.isCourseCompleted = isCourseCompleted;
	}

	
    
    
}

