package com.edura.model;


public class Testimonial {
    private String name;
    private String profession;
    private String message;
    private String image;

    public Testimonial(String name, String profession, String message, String image) {
        this.name = name;
        this.profession = profession;
        this.message = message;
        this.image = image;
    }

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getProfession() {
		return profession;
	}

	public void setProfession(String profession) {
		this.profession = profession;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public String getImage() {
		return image;
	}

	public void setImage(String image) {
		this.image = image;
	}

  
}
