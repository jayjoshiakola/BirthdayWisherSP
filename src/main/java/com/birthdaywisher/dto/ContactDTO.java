package com.birthdaywisher.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ContactDTO {
    @JsonProperty("id")
    private Long id;
    @JsonProperty("name")
    private String name;
    @JsonProperty("mobileNumber")
    private String mobileNumber;
    @JsonProperty("dob")
    private String dob;
    @JsonProperty("anniversary")
    private String anniversary;

    // Default constructor
    public ContactDTO() {}

    // Constructor for entity to DTO conversion
    public ContactDTO(Long id, String name, String mobileNumber, String dob, String anniversary) {
        this.id = id;
        this.name = name;
        this.mobileNumber = mobileNumber;
        this.dob = dob;
        this.anniversary = anniversary;
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    public String getAnniversary() {
        return anniversary;
    }

    public void setAnniversary(String anniversary) {
        this.anniversary = anniversary;
    }
}
