package univ.gov.campusfaso.accreditations_service.dao.entity;


import lombok.Data;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatut;

import javax.persistence.*;
import java.io.Serializable;
import java.time.Instant;

/**
 * Base abstract class for entities which will hold definitions for created, last modified by and created,
 * last modified by date.
 *
 * @author :  <A HREF="mailto:y.peterpan.dev.com">Yigalpen BADO</A>
 * @version : 1.0
 * @since : 06/07/2022 à 11:20
 * Copyright (c) 2021 DGSI, All rights reserved.
 */
@Data
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class AbstractAuditingEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @CreatedBy
    @Column(name = "created_by", nullable = false, length = 50, updatable = false)
    private String createdBy = "system";

    @CreatedDate
    @Column(name = "created_date", nullable = false, updatable = false)
    private Instant createdDate = Instant.now();

    @LastModifiedBy
    @Column(name = "last_modified_by", length = 50)
    private String lastModifiedBy;

    @LastModifiedDate
    @Column(name = "last_modified_date")
    private Instant lastModifiedDate;

    /**
     * Statut de l'entité.
     */
    @ManyToOne
    @JoinColumn(name = "STATUT")
    private Statut statut = new Statut(EStatut.ACTIF);
}
