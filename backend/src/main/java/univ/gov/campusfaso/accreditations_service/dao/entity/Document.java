package univ.gov.campusfaso.accreditations_service.dao.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutValidationDocument;

import javax.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "document")
public class Document extends AbstractAuditingEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_document")
	private Long idDocument;
	
	@Column(name = "nom_document")
	private String nomDocument;
	
	@Column(name = "date_depot")
	private Instant dateDepot = Instant.now();
	
	@Column(name = "lien_document")
	private String lienDocument;

	@Enumerated(EnumType.STRING)
	@Column(name = "statut_validation", nullable = false)
	private EStatutValidationDocument statutValidation = EStatutValidationDocument.EN_ATTENTE;

	@Column(name = "commentaire_validation", length = 1000)
	private String commentaireValidation;

	@Column(name = "valide_par", length = 100)
	private String validePar;

	@Column(name = "date_validation")
	private Instant dateValidation;

	@ManyToOne(optional = false)
	@JoinColumn(name = "id_type_document")
	private TypeDocument typeDocument;
	
	@ManyToOne(optional = true)
	@JoinColumn(name = "id_demande_accreditation")
	private DemandeAccreditation demandeAccreditation;
	
	@ManyToOne(optional = true)
	@JoinColumn(name = "id_notification")
	private Notification notification;
	
	@ManyToOne(optional = true)
	@JoinColumn(name = "id_dossier_suivi")
	private DossierSuivi dossierSuivi;
}
