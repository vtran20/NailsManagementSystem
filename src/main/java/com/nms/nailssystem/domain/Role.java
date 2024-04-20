package com.nms.nailssystem.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Role is defined as a privilege for a function. Role will be represented as a tree. If you have a role 'A', you will have
 * all roles that are the children of it
 */
@Setter
@Getter
@Entity
@Table(name = "role")
public class Role implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "role" )
    private String role;
    @Id
    @Column(name = "child_role")
    private String childRole = "NONE";

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Role role1 = (Role) o;
        return Objects.equals(role, role1.role) && Objects.equals(childRole, role1.childRole);
    }

    @Override
    public int hashCode() {
        return Objects.hash(role, childRole);
    }
}
