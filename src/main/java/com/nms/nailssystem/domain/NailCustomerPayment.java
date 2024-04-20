package com.nms.nailssystem.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;

@Getter
@Setter
@Entity
@Table(name="nail_customer_payment")

public class NailCustomerPayment extends AbstractEntity  {
    @Serial
    private static final long serialVersionUID = 1L;
    @ManyToOne
    @JsonIgnore
    private NailCustomer nailCustomer;
    @ManyToOne  (fetch = FetchType.LAZY)
    @JsonIgnore
    private NailStore store;

    private Long totalPrice;
    private Long servicePrice;
    private Long taxPrice;
    private Long tipPrice;
    @Column(name = "isCredit", nullable = true, length = 1)
    private String credit;
    @Column(name = "isCash", nullable = true, length = 1)
    private String cash;
    @Column(name = "isCheck", nullable = true, length = 1)
    private String check;
    @Column(name = "isGiftcard", nullable = true, length = 1)
    private String giftcard;
    private Long creditAmount;
    private Long cashAmount;
    private Long checkAmount;
    private Long giftcardAmount;
    private String giftcardNumber;
    @Lob
    private String serviceSession;


    /////////////////////////Transient Attribute////////////////////////
    @Transient
    private Long customerId;

    @Transient
    public Long getCustomerId() {
        return customerId != null ? customerId: (nailCustomer != null && nailCustomer.getId() != null)? nailCustomer.getId() : 0;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }
}
