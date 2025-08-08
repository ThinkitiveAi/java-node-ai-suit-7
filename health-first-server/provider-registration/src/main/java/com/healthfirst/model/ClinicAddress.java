package com.healthfirst.model;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Embeddable
public class ClinicAddress {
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

    public ClinicAddress() {}
    public ClinicAddress(String street, String city, String state, String zip) {
        this.street = street;
        this.city = city;
        this.state = state;
        this.zip = zip;
    }
    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getZip() { return zip; }
    public void setZip(String zip) { this.zip = zip; }
    public static ClinicAddressBuilder builder() { return new ClinicAddressBuilder(); }
    public static class ClinicAddressBuilder {
        private String street;
        private String city;
        private String state;
        private String zip;
        public ClinicAddressBuilder street(String street) { this.street = street; return this; }
        public ClinicAddressBuilder city(String city) { this.city = city; return this; }
        public ClinicAddressBuilder state(String state) { this.state = state; return this; }
        public ClinicAddressBuilder zip(String zip) { this.zip = zip; return this; }
        public ClinicAddress build() { return new ClinicAddress(street, city, state, zip); }
    }
} 