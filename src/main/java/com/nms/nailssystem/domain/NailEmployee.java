package com.nms.nailssystem.domain;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;

import java.time.LocalDateTime;
import java.util.List;
@Getter
@Setter
@Entity
@Table(name="nail_employee")
public class NailEmployee extends AbstractEntity  {
    @Serial
    private static final long serialVersionUID = 1L;

    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    @Column(nullable = true, length = 1)
    private String active;
    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime checkIn;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    private NailStore store;
    @OneToMany(mappedBy = "nailEmployee", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<NailEmployeeService> nailEmployeeServices;


    /////////Transient attribute///////////
    @Transient
    @JsonProperty("name")
    public String getName() {
        return this.firstName + " " + this.lastName;
    }

}
