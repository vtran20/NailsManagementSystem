package com.nms.nailssystem.domain;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "site")
public class Site extends AbstractEntity  {

    @Serial
    private static final long serialVersionUID = 1L;

    /*siteCode also is prefix string of subDomain. Ex: siteCode m01 -> subDomain will be m01.example.com
    * This code will be exactly the same with user.siteCode*/
    private String siteCode;
    private String name;
    private String description;
    private String domain;
    private String subDomain;
    private String defaultSite;
    private String active;
//    private String appId;
    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime startDate;
    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime endDate;
    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime updatedDate;
    /*siteType=1: Owner
    * siteType=2: client sites
    * siteType=3: Partner
    * */
    public static Integer OWNER = 1;
    public static Integer CLIENT = 2;
    public static Integer PARTNER = 3;
    private Integer siteType;

    @OneToMany(mappedBy = "site", fetch = FetchType.LAZY)
    private List<NailStore> stores;



}
