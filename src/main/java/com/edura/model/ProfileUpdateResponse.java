package com.edura.model;
//DTO for response
public class ProfileUpdateResponse {
 private String message;
 private String photoBase64;

 public ProfileUpdateResponse() {}
 public ProfileUpdateResponse(String message, String photoBase64) {
     this.message = message;
     this.photoBase64 = photoBase64;
 }
 public String getMessage() { return message; }
 public void setMessage(String message) { this.message = message; }
 public String getPhotoBase64() { return photoBase64; }
 public void setPhotoBase64(String photoBase64) { this.photoBase64 = photoBase64; }
}
