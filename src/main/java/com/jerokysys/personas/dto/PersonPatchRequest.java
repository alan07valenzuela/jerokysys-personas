package com.jerokysys.personas.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Size;

/** Tracks field presence so PATCH can distinguish omission from explicit null. */
public abstract class PersonPatchRequest {

    private String firstName;
    private String lastName;
    private String phone;
    private String email;
    private String ruc;
    private String address;
    private boolean firstNamePresent;
    private boolean lastNamePresent;
    private boolean phonePresent;
    private boolean emailPresent;
    private boolean rucPresent;
    private boolean addressPresent;

    @Size(max = 100)
    public String getFirstName() {
        return firstName;
    }

    @JsonProperty("firstName")
    public void setFirstName(String firstName) {
        this.firstName = firstName;
        this.firstNamePresent = true;
    }

    @JsonIgnore
    public boolean isFirstNamePresent() {
        return firstNamePresent;
    }

    @Size(max = 100)
    public String getLastName() {
        return lastName;
    }

    @JsonProperty("lastName")
    public void setLastName(String lastName) {
        this.lastName = lastName;
        this.lastNamePresent = true;
    }

    @JsonIgnore
    public boolean isLastNamePresent() {
        return lastNamePresent;
    }

    @Size(max = 20)
    public String getPhone() {
        return phone;
    }

    @JsonProperty("phone")
    public void setPhone(String phone) {
        this.phone = phone;
        this.phonePresent = true;
    }

    @JsonIgnore
    public boolean isPhonePresent() {
        return phonePresent;
    }

    @Size(max = 100)
    public String getEmail() {
        return email;
    }

    @JsonProperty("email")
    public void setEmail(String email) {
        this.email = email;
        this.emailPresent = true;
    }

    @JsonIgnore
    public boolean isEmailPresent() {
        return emailPresent;
    }

    @Size(max = 20)
    public String getRuc() {
        return ruc;
    }

    @JsonProperty("ruc")
    public void setRuc(String ruc) {
        this.ruc = ruc;
        this.rucPresent = true;
    }

    @JsonIgnore
    public boolean isRucPresent() {
        return rucPresent;
    }

    @Size(max = 255)
    public String getAddress() {
        return address;
    }

    @JsonProperty("address")
    public void setAddress(String address) {
        this.address = address;
        this.addressPresent = true;
    }

    @JsonIgnore
    public boolean isAddressPresent() {
        return addressPresent;
    }

    @JsonIgnore
    public boolean hasPersonChanges() {
        return firstNamePresent || lastNamePresent || phonePresent || emailPresent
                || rucPresent || addressPresent;
    }

    @JsonAnySetter
    public void rejectUnknownField(String name, Object value) {
        throw new IllegalArgumentException("Unknown patch field: " + name);
    }
}
