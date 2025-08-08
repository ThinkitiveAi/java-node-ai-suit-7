package com.healthfirst.model;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Embeddable
public class Address {
    @NotBlank
    @Size(max = 200)
    private String street;
    @NotBlank
    @Size(max = 100)
    private String city;
    @NotBlank
    @Size(max = 50)
    private String state;
    @NotBlank
    @Size(max = 20)
    private String zip;

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getZip() { return zip; }
    public void setZip(String zip) { this.zip = zip; }
} 