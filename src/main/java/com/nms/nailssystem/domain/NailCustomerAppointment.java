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
@Table(name="nail_customer_appointment")
public class NailCustomerAppointment extends AbstractEntity  {

    @Serial
    private static final long serialVersionUID = 1L;

    //TODO: fix this issue
    //@JsonSerialize(using=DateSerializer.class)
    @JsonProperty("start")
    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime startTime;
    @JsonProperty("end")
    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime endTime;

    private String customerNote;
    @ManyToOne
    @JsonIgnore
    private NailCustomer nailCustomer;
    @ManyToOne
    @JsonIgnore
    private NailEmployee nailEmployee;
    @ManyToOne (fetch = FetchType.LAZY)
    @JsonIgnore
    private NailStore store;
    @OneToMany(mappedBy = "appointment", cascade = CascadeType.REMOVE, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<NailCustomerService> nailCustomerServices;

    /////////Transient attribute///////////
    @Transient
    private Long employeeId;
    @Transient
    private Long customerId;

    @Transient
    @JsonProperty("resourceId")
    public Long getEmployeeId() {
        return employeeId!= null? employeeId : (nailEmployee != null && nailEmployee.getId() != null)? nailEmployee.getId() : 0;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    @Transient
    @JsonProperty("customerId")
    public Long getCustomerId() {
        return customerId!= null? customerId : (nailCustomer != null && nailCustomer.getId() != null)? nailCustomer.getId() : 0;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }
    @Transient
    private String customerName;

    @Transient
    @JsonProperty("title")
    public String getCustomerName() {
        return this.nailCustomer != null? this.nailCustomer.getFirstName() + " " + this.nailCustomer.getLastName() : "" + " - " + this.nailCustomer.getPhone();
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
}

