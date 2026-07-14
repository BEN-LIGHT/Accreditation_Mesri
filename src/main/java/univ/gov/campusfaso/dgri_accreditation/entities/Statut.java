package univ.gov.campusfaso.dgri_accreditation.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;

/**
 * Entité de gestion des Status.
 *
 * @author :  <A HREF="mailto:y.peterpan.dev.com">Yigalpen BADO</A>
 * @version : 1.0
 * @since : 06/07/2022 à 11:20
 * Copyright (c) 2021 DGSI, All rights reserved.
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "statut")
@EqualsAndHashCode(callSuper = false, onlyExplicitlyIncluded = true)
public class Statut implements Serializable {
    /**
     *
     */
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "id_statut")
    @EqualsAndHashCode.Include
    private Integer idStatut;

    @Column(name = "lb_statut")
    private String libStatut;

    /**
     * Constructor.
     *
     * @param statut
     */
    public Statut(final Integer statut) {
        this.idStatut = statut;
    }
}
