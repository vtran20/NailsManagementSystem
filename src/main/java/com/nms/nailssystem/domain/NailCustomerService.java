package com.nms.nailssystem.domain;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.time.LocalDateTime;
import java.util.List;
@Getter
@Setter
@Entity
@Table(name="nail_customer_service")
public class NailCustomerService extends AbstractEntity  {

    @Serial
    private static final long serialVersionUID = 1L;
    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime serviceDate;

    private String customerNote;
    private long price;

    @ManyToOne
    @JsonIgnore
    private NailCustomer nailCustomer;
    @ManyToOne (fetch = FetchType.LAZY)
    @JsonIgnore
    private NailCustomerAppointment appointment;
    @ManyToOne (fetch = FetchType.LAZY)
    @JsonIgnore
    private NailService nailService;
    @OneToMany(mappedBy = "nailCustomerService", cascade = CascadeType.REMOVE, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<NailEmployeeService> nailEmployeeServices;


    /////////Transient attribute///////////
    @Transient
    private Long serviceId;
    @Transient
    private Long customerId;
    @Transient
    private Long appointmentId;

    @Transient
    public Long getServiceId() {
        return serviceId != null? serviceId: (nailService != null && nailService.getId() != null)? nailService.getId() : 0;
    }

    public void setServiceId(Long serviceId) {
        this.serviceId = serviceId;
    }

    @Transient
    public Long getCustomerId() {
        return customerId != null ? customerId: (nailCustomer != null && nailCustomer.getId() != null)? nailCustomer.getId() : 0;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getAppointmentId() {
        return appointmentId != null? appointmentId: (appointment != null && appointment.getId() != null)? appointment.getId() : 0;
    }

    public void setAppointmentId(Long appointmentId) {
        this.appointmentId = appointmentId;
    }
}

