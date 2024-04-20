package com.nms.nailssystem.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Setter
@MappedSuperclass
public abstract class AbstractEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime createdDate;

    public AbstractEntity(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public AbstractEntity() {
        this.createdDate = LocalDateTime.now();
    }

    /**
     * ***********transient properties declare here***************
     */
    @Transient
    public String convertActiveFlag(String active) {
        if ("on".equalsIgnoreCase(active) || "Y".equalsIgnoreCase(active) || "true".equals(active)) {
            return "Y";
        } else {
            return "N";
        }
    }

    @Transient
    @JsonIgnore
    public boolean isEmptyId() {
        return (this.id == null || this.id == 0);
    }

    @Override
    @Transient
    @JsonIgnore
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AbstractEntity)) return false;

        AbstractEntity that = (AbstractEntity) o;

        if (!Objects.equals(id, that.id)) return false;

        return true;
    }

    @Override
    @Transient
    @JsonIgnore
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
