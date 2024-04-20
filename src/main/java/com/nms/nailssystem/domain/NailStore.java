package com.nms.nailssystem.domain;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "nail_store")
public class NailStore extends AbstractEntity {
    @Serial
    private static final long serialVersionUID = 1L;

    private String name;
    @Column(nullable = true, length = 1)
    private String active;
    private String address_1;
    private String address_2;
    private String district;
    private String city;
    private String state;
    private String zipCode;
    @Column(nullable = true, length = 50)
    private String latitude;
    @Column(nullable = true, length = 50)
    private String longitude;
    private String country;
    private String phone;
    private String cellPhone;
    private String email;

    private String hourSun;
    private String hourMon;
    private String hourTue;
    private String hourWed;
    private String hourThu;
    private String hourFri;
    private String hourSat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    private Site site;
    @OneToMany(mappedBy = "store", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<NailCustomer> nailCustomers;
    @OneToMany(mappedBy = "store", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<NailEmployee> nailEmployees;
    @OneToMany(mappedBy = "store", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<NailService> nailServices;
    @OneToMany(mappedBy = "store", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<NailCustomerPayment> nailCustomerPayments;


}
