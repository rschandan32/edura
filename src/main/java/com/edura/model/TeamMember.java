package com.edura.model;


public class TeamMember {
    private String name;
    private String designation;
    private String image;

    public TeamMember(String name, String designation, String image) {
        this.name = name;
        this.designation = designation;
        this.image = image;
    }

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDesignation() {
		return designation;
	}

	public void setDesignation(String designation) {
		this.designation = designation;
	}

	public String getImage() {
		return image;
	}

	public void setImage(String image) {
		this.image = image;
	}

  
}
