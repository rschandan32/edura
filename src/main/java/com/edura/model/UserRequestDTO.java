package com.edura.model;

import java.util.List;

public class UserRequestDTO {

	private String userType;  // TPA, RECRUITER, INDIVIDUAL

    // Common fields
    private String officialEmail;
    private String officialContact;
    private String mobile;

    // TPA fields
    private String instituteCode;
    private String tpaName;

    // Recruiter fields
    private String contactPerson;
    private String designation;

    // Individual fields
    private String studentName;
    private String email;
    private String course;
    private String stream;
    private String semester;
    private String instituteName;
    private String institutePincode;
    private String instituteAddress;

    // Associated Users (for TPA)
    private List<AssociatedUserDTO> associatedUsers;

	public UserRequestDTO() {
		super();
	}

	public String getUserType() {
		return userType;
	}

	public void setUserType(String userType) {
		this.userType = userType;
	}

	public String getOfficialEmail() {
		return officialEmail;
	}

	public void setOfficialEmail(String officialEmail) {
		this.officialEmail = officialEmail;
	}

	public String getOfficialContact() {
		return officialContact;
	}

	public void setOfficialContact(String officialContact) {
		this.officialContact = officialContact;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getInstituteCode() {
		return instituteCode;
	}

	public void setInstituteCode(String instituteCode) {
		this.instituteCode = instituteCode;
	}

	public String getTpaName() {
		return tpaName;
	}

	public void setTpaName(String tpaName) {
		this.tpaName = tpaName;
	}

	public String getContactPerson() {
		return contactPerson;
	}

	public void setContactPerson(String contactPerson) {
		this.contactPerson = contactPerson;
	}

	public String getDesignation() {
		return designation;
	}

	public void setDesignation(String designation) {
		this.designation = designation;
	}

	public String getStudentName() {
		return studentName;
	}

	public void setStudentName(String studentName) {
		this.studentName = studentName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getCourse() {
		return course;
	}

	public void setCourse(String course) {
		this.course = course;
	}

	public String getStream() {
		return stream;
	}

	public void setStream(String stream) {
		this.stream = stream;
	}

	public String getSemester() {
		return semester;
	}

	public void setSemester(String semester) {
		this.semester = semester;
	}

	public String getInstituteName() {
		return instituteName;
	}

	public void setInstituteName(String instituteName) {
		this.instituteName = instituteName;
	}

	public String getInstitutePincode() {
		return institutePincode;
	}

	public void setInstitutePincode(String institutePincode) {
		this.institutePincode = institutePincode;
	}

	public String getInstituteAddress() {
		return instituteAddress;
	}

	public void setInstituteAddress(String instituteAddress) {
		this.instituteAddress = instituteAddress;
	}

	public List<AssociatedUserDTO> getAssociatedUsers() {
		return associatedUsers;
	}

	public void setAssociatedUsers(List<AssociatedUserDTO> associatedUsers) {
		this.associatedUsers = associatedUsers;
	}

	@Override
	public String toString() {
		return "UserRequestDTO [userType=" + userType + ", officialEmail=" + officialEmail + ", officialContact="
				+ officialContact + ", mobile=" + mobile + ", instituteCode=" + instituteCode + ", tpaName=" + tpaName
				+ ", contactPerson=" + contactPerson + ", designation=" + designation + ", studentName=" + studentName
				+ ", email=" + email + ", course=" + course + ", stream=" + stream + ", semester=" + semester
				+ ", instituteName=" + instituteName + ", institutePincode=" + institutePincode + ", instituteAddress="
				+ instituteAddress + ", associatedUsers=" + associatedUsers + "]";
	}
    
    
	
    
}
