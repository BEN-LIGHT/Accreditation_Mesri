package univ.gov.campusfaso.accreditations_service.dao.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.time.Instant;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "notification")
public class Notification extends AbstractAuditingEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_notification")
	private Long idNotification;
	
	@Column(name = "message")
	private String message;
	
	@Column(name = "date_envoi")
	private Instant dateEnvoi = Instant.now();

	/** Indique si la notification a été lue (false = badge rouge visible). */
	@Column(name = "lu", nullable = false)
	private boolean lu = false;

	/** Canal SSE de destination : 'PROMOTEUR:<email>' ou 'AGENT'. */
	@Column(name = "canal", length = 255)
	private String canal;

	@ManyToOne(optional = false)
	@JoinColumn(name = "id_type_notification")
	private TypeNotification typeNotification;
	
	@ManyToOne(optional = false)
	@JoinColumn(name = "id_demande_accreditation")
	private DemandeAccreditation demandeAccreditation;
	
	@OneToMany(mappedBy = "notification", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<Document> documents;
}
