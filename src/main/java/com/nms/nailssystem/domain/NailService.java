package com.nms.nailssystem.domain;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Entity
@Table(name="nail_service")
public class NailService extends AbstractEntity  {
    private static final long serialVersionUID = 1L;

    private String name;
    private String description;
    private long price;
    private int minutes;
    @Column(nullable = true, length = 1)
    private String active;
    private float sequence;
    private String imageUrl;
    private String crop;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    private NailStore store;
    @ManyToOne(fetch = FetchType.EAGER)
    @JsonIgnore
    private NailService group;
    @OneToMany(mappedBy = "group", cascade = CascadeType.REMOVE, fetch = FetchType.LAZY)
    @JsonIgnore
    private List <NailService> services;
    @OneToMany(mappedBy = "nailService", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<NailCustomerService> nailCustomerServices;

    /////////Transient attribute///////////
    @Transient
    private Long serviceGroupId;

    @Transient
    public Long getGroupId() {
        return serviceGroupId != null? serviceGroupId : (group != null && group.getId() != null)? group.getId() : 0;
    }

    public void setGroupId(Long serviceGroupId) {
        this.serviceGroupId = serviceGroupId;
    }
}
