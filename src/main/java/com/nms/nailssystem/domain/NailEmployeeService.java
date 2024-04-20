package com.nms.nailssystem.domain;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;

@Getter
@Setter
@Entity
@Table(name="nail_employee_service")
public class NailEmployeeService extends AbstractEntity  {

    @Serial
    private static final long serialVersionUID = 1L;

    private long servicePrice;
    private long tipPrice;

    @ManyToOne
    @JsonIgnore
    private NailEmployee nailEmployee;
    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    private NailCustomerService nailCustomerService;
    @ManyToOne
    @JsonIgnore
    private NailCustomerPayment nailCustomerPayment;

    /////////Transient attribute///////////
    @Transient
    private Long employeeId;
    @Transient
    private Long customerServiceId;

    @Transient
    public Long getEmployeeId() {
        return employeeId!= null? employeeId : (nailEmployee != null && nailEmployee.getId() != null)? nailEmployee.getId() : 0;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    @Transient
    public Long getCustomerServiceId() {
        return customerServiceId!= null? customerServiceId : (nailCustomerService != null && nailCustomerService.getId() != null)? nailCustomerService.getId() : 0;
    }

    public void setCustomerServiceId(Long customerServiceId) {
        this.customerServiceId = customerServiceId;
    }
}
