package com.nms.nailssystem.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.util.Collection;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User extends AbstractEntity  implements UserDetails {
    @Serial
    private static final long serialVersionUID = 1L;
    private String username;
    private String password;
    @Column(name = "tempPassword")
    private String tempPassword;
    private String email;
//    private String siteAdmin;
//    private String siteUser;
    private String blocked;
//    private String userSessionId;
//
//    //billing address
    @Column(name = "firstName")
    private String firstName;
    @Column(name = "lastName")
    private String lastName;
//    private String address_1;
//    private String address_2;
//    private String district;
//    private String city;
//    private String state;
//    private String zipCode;
//    private String country;
//    private String phone;
//
//    //shipping address
//    private String firstNameShipping;
//    private String lastNameShipping;
//    private String address_1Shipping;
//    private String address_2Shipping;
//    private String districtShipping;
//    private String cityShipping;
//    private String stateShipping;
//    private String zipCodeShipping;
//    private String countryShipping;
//    private String phoneShipping;
//
//    public static int PARTNER_GROUP_PERSONAL = 1;
//    public static int PARTNER_GROUP_BUSINESS = 2;
//    private int partner;
//    private String partnerStatus;
//    private long balance;
//    /*
//    * PERSONAL: Level 1,2,3,4,5
//    * BUSINESS: Level 1,2,3,4,5
//    * */
//    private int partnerLevel;
//    private Date updatedDate;

    @OneToMany(mappedBy="user", fetch= FetchType.LAZY)
    @JsonIgnore
    private List<UserRole> userRoles;
//    private List<UserBalanceHistory> userBalanceHistories = new ArrayList<UserBalanceHistory>();


//
//    @OneToMany(mappedBy="user", fetch=FetchType.LAZY)
//    public List<UserBalanceHistory> getUserBalanceHistories() {
//        return userBalanceHistories;
//    }
//
//    public void setUserBalanceHistories(List<UserBalanceHistory> userBalanceHistories) {
//        this.userBalanceHistories = userBalanceHistories;
//    }
//
//    @Column(name = "user_session_id", nullable = true, length = 50)
//    public String getUserSessionId() {
//        return userSessionId;
//    }
//
//    public void setUserSessionId(String userSessionId) {
//        this.userSessionId = userSessionId;
//    }
//
//    public int getPartnerLevel() {
//        return partnerLevel;
//    }
//
//    public void setPartnerLevel(int partnerLevel) {
//        this.partnerLevel = partnerLevel;
//    }
//
//    public int getPartner() {
//        return partner;
//    }
//
//    public void setPartner(int partner) {
//        this.partner = partner;
//    }
//
//    @Column(nullable = true, length = 1)
//    public String getPartnerStatus() {
//        return partnerStatus;
//    }
//
//    public void setPartnerStatus(String partnerStatus) {
//        this.partnerStatus = partnerStatus;
//    }
//
//    public Date getUpdatedDate() {
//        return updatedDate;
//    }
//
//    public void setUpdatedDate(Date updatedDate) {
//        this.updatedDate = updatedDate;
//    }
//
//    public long getBalance() {
//        return balance;
//    }
//
//    public void setBalance(long balance) {
//        this.balance = balance;
//    }
//
//    /**
//     * ***********transient properties declare here***************
//     */
    @Transient
    public boolean isBlockedAsBoolean() {
        return "Y".equals(getBlocked());
    }

    //TODO: correct roles
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ADMIN_ROLE"));
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return !"Y".equals(getBlocked());
    }
}
