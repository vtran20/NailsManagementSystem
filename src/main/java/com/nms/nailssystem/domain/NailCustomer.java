package com.nms.nailssystem.domain;

//org.hibernate.LazyInitializationException: could not initialize proxy - no Session
/*
* Fix by using org.codehaus.jackson.annotate.JsonIgnore and comment out
*
*         <!--<dependency>-->
            <!--<groupId>com.fasterxml.jackson.core</groupId>-->
            <!--<artifactId>jackson-databind</artifactId>-->
            <!--<version>2.9.6</version>-->
        <!--</dependency>-->
        <!--<dependency>-->
            <!--<groupId>com.fasterxml.jackson.core</groupId>-->
            <!--<artifactId>jackson-annotations</artifactId>-->
            <!--<version>2.9.6</version>-->
        <!--</dependency>-->

* */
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
@Table(name="nail_customer")

public class NailCustomer extends AbstractEntity  {
    @Serial
    private static final long serialVersionUID = 1L;

    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    @Column(nullable = true, length = 1)
    private String active;
    private String status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    private NailStore store;
    @OneToMany(mappedBy = "nailCustomer", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<NailCustomerService> nailCustomerServices;
    @OneToMany(mappedBy = "nailCustomer", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<NailCustomerPayment> nailCustomerPayments;

    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime checkIn;


    /////////////////////////Transient Attribute////////////////////////
}
