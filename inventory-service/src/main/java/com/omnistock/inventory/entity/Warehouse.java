package com.omnistock.inventory.entity;

import jakarta.persistence.*;

@Entity
@Table(
    name = "warehouses",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_warehouse_code",
            columnNames = "code"
        )
    }
)
public class Warehouse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
        nullable = false,
        unique = true,
        length = 20
    )
    private String code;

    @Column(
        nullable = false,
        length = 100
    )
    private String name;

    @Column(
        nullable = false,
        length = 100
    )
    private String city;

    @Column(
        nullable = false,
        length = 100
    )
    private String state;

    @Column(
        nullable = false,
        length = 100
    )
    private String country;

    @Column(length = 200)
    private String address;

    @Column(nullable = false)
    private Boolean active = true;


    public Warehouse() {
    }


    public Warehouse(
            String code,
            String name,
            String city,
            String state,
            String country,
            String address,
            Boolean active) {

        this.code = code;
        this.name = name;
        this.city = city;
        this.state = state;
        this.country = country;
        this.address = address;
        this.active = active;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }


    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }


    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }


    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }


    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}