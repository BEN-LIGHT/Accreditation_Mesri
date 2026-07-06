package univ.gov.campusfaso.accreditations_service.service;

import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.LineSeparator;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import univ.gov.campusfaso.accreditations_service.dao.entity.Arrete;
import univ.gov.campusfaso.accreditations_service.dao.entity.DemandeAccreditation;
import univ.gov.campusfaso.accreditations_service.dao.entity.RenouvellementDemande;
import univ.gov.campusfaso.accreditations_service.dao.repository.ArreteRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.RenouvellementDemandeRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Génère l'arrêté d'accréditation (PDF + QR Code) et persiste son
 * enregistrement (cahier §7.2).
 *
 * Convention : durée d'accréditation par défaut = 5 ans.
 */
@Service
public class ArreteService {

    private static final int DUREE_VALIDITE_ANNEES = 5;

    // Palette Burkina Faso : vert #047857, rouge #EF2B2D
    private static final DeviceRgb VERT_BURKINA  = new DeviceRgb(0x04, 0x78, 0x57);
    private static final DeviceRgb ROUGE_BURKINA = new DeviceRgb(0xEF, 0x2B, 0x2D);
    private static final DeviceRgb GRIS_CLAIR    = new DeviceRgb(0xF3, 0xF4, 0xF6);
    private static final DeviceRgb GRIS_TEXTE    = new DeviceRgb(0x37, 0x41, 0x51);

    private static final DateTimeFormatter FMT_DATE =
            DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.FRENCH);

    private final ArreteRepository arreteRepository;
    private final NumeroAccreditationService numeroAccreditationService;
    private final QrCodeService qrCodeService;
    private final AuditService auditService;
    private final NotificationPublisher notificationPublisher;
    private final RenouvellementDemandeRepository renouvellementDemandeRepository;

    @Value("${app.verification.base-url:https://campusfaso.bf/verifier-arrete}")
    private String urlVerificationBase;

    @Value("${file.upload.base-dir:accreditations/uploads}")
    private String dossierStockage;

    @Autowired
    public ArreteService(ArreteRepository arreteRepository,
                         NumeroAccreditationService numeroAccreditationService,
                         QrCodeService qrCodeService,
                         AuditService auditService,
                         NotificationPublisher notificationPublisher,
                         RenouvellementDemandeRepository renouvellementDemandeRepository) {
        this.arreteRepository = arreteRepository;
        this.numeroAccreditationService = numeroAccreditationService;
        this.qrCodeService = qrCodeService;
        this.auditService = auditService;
        this.notificationPublisher = notificationPublisher;
        this.renouvellementDemandeRepository = renouvellementDemandeRepository;
    }

    /**
     * Génère un arrêté pour une demande favorable.
     * Persiste l'entité Arrete et écrit le PDF sur disque.
     */
    @Transactional
    public Arrete genererPourDemande(DemandeAccreditation demande) {
        String numero = numeroAccreditationService.genererProchainNumero();
        LocalDate dateSignature = LocalDate.now();
        LocalDate dateExpiration = dateSignature.plusYears(DUREE_VALIDITE_ANNEES);
        String urlVerification = urlVerificationBase + "?numero=" + numero;

        // La date de délibération = dateDecision si déjà positionnée, sinon aujourd'hui.
        LocalDate dateDeliberation = demande.getDateDecision() != null
                ? demande.getDateDecision()
                : dateSignature;

        String cheminPdf = ecrirePdf(numero, dateSignature, dateDeliberation, demande, urlVerification);

        Arrete arrete = new Arrete();
        arrete.setNumeroArrete(numero);
        arrete.setDateSignature(dateSignature);
        arrete.setDateExpiration(dateExpiration);
        arrete.setCheminPdf(cheminPdf);
        arrete.setUrlVerification(urlVerification);
        arrete.setDemandeAccreditation(demande);

        Arrete sauvegarde = arreteRepository.save(arrete);
        auditService.tracer("ARRETE_GENERE", "Arrete", sauvegarde.getIdArrete(), "numero=" + numero);
        return sauvegarde;
    }

    // ------------------------------------------------------------------
    // Renouvellement
    // ------------------------------------------------------------------

    /**
     * Renouvelle l'accréditation pour 1 an supplémentaire.
     * Nouveau numéro + nouveau PDF. L'entité Arrete est mise à jour
     * (contrainte @OneToOne unique : pas de doublon par demande).
     */
    @Transactional
    public Arrete renouvelerAccreditation(String numeroExistant) {
        Arrete existant = arreteRepository.findByNumeroArrete(numeroExistant)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Aucun arrêté trouvé avec le numéro : " + numeroExistant));

        DemandeAccreditation demande = existant.getDemandeAccreditation();

        LocalDate base = (existant.getDateExpiration() != null
                && existant.getDateExpiration().isAfter(LocalDate.now()))
                ? existant.getDateExpiration()
                : LocalDate.now();
        LocalDate nouvelleExpiration = base.plusYears(1);

        String nouveauNumero = numeroAccreditationService.genererProchainNumero();
        LocalDate dateSignature = LocalDate.now();
        String urlVerification = urlVerificationBase + "?numero=" + nouveauNumero;

        String cheminPdf = ecrirePdf(nouveauNumero, dateSignature, dateSignature, demande, urlVerification);

        // Historise le renouvellement AVANT d'écraser l'arrêté existant :
        // jusqu'ici l'ancien numéro n'était conservé que dans le texte libre
        // du journal d'audit, sans ligne structurée exploitable.
        RenouvellementDemande renouvellement = new RenouvellementDemande();
        renouvellement.setDemandeAccreditation(demande);
        renouvellement.setLibelle("Renouvellement " + nouvelleExpiration.getYear());
        renouvellement.setAncienNumeroAccreditation(numeroExistant);
        renouvellement.setNouveauNumeroAccreditation(nouveauNumero);
        renouvellement.setDateRenouvellement(java.time.Instant.now());
        renouvellement.setRenouvelePar(acteurCourant());
        renouvellementDemandeRepository.save(renouvellement);

        existant.setNumeroArrete(nouveauNumero);
        existant.setDateSignature(dateSignature);
        existant.setDateExpiration(nouvelleExpiration);
        existant.setCheminPdf(cheminPdf);
        existant.setUrlVerification(urlVerification);

        demande.setNumeroAccreditation(nouveauNumero);
        demande.setDateExpiration(nouvelleExpiration);

        Arrete sauvegarde = arreteRepository.save(existant);
        auditService.tracer("ARRETE_RENOUVELE", "Arrete", sauvegarde.getIdArrete(),
                "ancienNumero=" + numeroExistant + " nouveauNumero=" + nouveauNumero);

        // Notifier le promoteur : email + cloche + push SSE (best-effort).
        String nomEtab = demande.getEtablissement() != null
                ? demande.getEtablissement().getNomEtablissement() : "votre établissement";
        notificationPublisher.notifierPromoteur(demande,
                "Accréditation renouvelée — nouveau n° " + nouveauNumero,
                "Madame, Monsieur,\n\n"
                        + "Nous vous informons que l'accréditation de l'établissement « " + nomEtab + " » "
                        + "a été renouvelée pour une durée d'un (1) an.\n\n"
                        + "Nouveau numéro d'arrêté : " + nouveauNumero + "\n"
                        + "Date de signature : " + dateSignature.format(FMT_DATE) + "\n"
                        + "Valable jusqu'au : " + nouvelleExpiration.format(FMT_DATE) + "\n\n"
                        + "Le nouvel arrêté est disponible au téléchargement sur la plateforme.\n\n"
                        + "Veuillez agréer, Madame, Monsieur, l'expression de nos salutations distinguées.\n\n"
                        + "Direction Générale de la Recherche et de l'Innovation — DGRI\n"
                        + "Ministère de l'Enseignement Supérieur, de la Recherche et de l'Innovation\n"
                        + "Burkina Faso",
                "Décision finale");
        return sauvegarde;
    }

    // ------------------------------------------------------------------
    // Génération du PDF
    // ------------------------------------------------------------------

    private String ecrirePdf(String numero,
                              LocalDate dateSignature,
                              LocalDate dateDeliberation,
                              DemandeAccreditation demande,
                              String urlVerification) {
        try {
            Path dossier = Paths.get(dossierStockage, "arretes");
            Files.createDirectories(dossier);
            Path chemin = dossier.resolve("arrete-" + numero + ".pdf");

            try (PdfWriter writer = new PdfWriter(chemin.toString());
                 PdfDocument pdf   = new PdfDocument(writer);
                 Document doc      = new Document(pdf, PageSize.A4)) {

                doc.setMargins(40, 50, 40, 50);

                // ── En-tête institutionnel ──────────────────────────────
                ajouterEnTete(doc);

                // ── Séparateur ─────────────────────────────────────────
                doc.add(separateur());

                // ── Titre de l'arrêté ──────────────────────────────────
                doc.add(new Paragraph("\n"));
                doc.add(new Paragraph("ARRÊTÉ D'ACCRÉDITATION")
                        .setTextAlignment(TextAlignment.CENTER)
                        .setBold().setFontSize(16)
                        .setFontColor(VERT_BURKINA));
                doc.add(new Paragraph("N° " + numero)
                        .setTextAlignment(TextAlignment.CENTER)
                        .setBold().setFontSize(14)
                        .setFontColor(VERT_BURKINA));
                doc.add(new Paragraph("\n"));

                // ── Décision de la commission ──────────────────────────
                ajouterBandeauDecision(doc);

                doc.add(new Paragraph("\n"));

                // ── Corps : informations structurées ───────────────────
                ajouterSectionInfos(doc, numero, dateSignature, dateDeliberation, demande);

                doc.add(new Paragraph("\n"));

                // ── Attestation officielle ─────────────────────────────
                ajouterAttestation(doc, demande, numero, dateSignature, dateDeliberation);

                doc.add(new Paragraph("\n\n"));

                // ── QR Code + mention de vérification ─────────────────
                ajouterQrCode(doc, urlVerification);

                // ── Pied de page ───────────────────────────────────────
                doc.add(separateur());
                ajouterPiedDePage(doc, dateSignature);
            }

            return chemin.toString();
        } catch (IOException e) {
            throw new IllegalStateException("Echec de l'ecriture du PDF d'arrete", e);
        }
    }

    // ------------------------------------------------------------------
    // Sections du document
    // ------------------------------------------------------------------

    private void ajouterEnTete(Document doc) {
        // Ligne 1 : BURKINA FASO
        doc.add(new Paragraph("BURKINA FASO")
                .setTextAlignment(TextAlignment.CENTER)
                .setBold().setFontSize(13)
                .setFontColor(ROUGE_BURKINA));

        // Devise
        doc.add(new Paragraph("Unité — Progrès — Justice")
                .setTextAlignment(TextAlignment.CENTER)
                .setItalic().setFontSize(10)
                .setFontColor(GRIS_TEXTE));

        doc.add(new Paragraph("\n"));

        // Ministère
        doc.add(new Paragraph("MINISTÈRE DE L'ENSEIGNEMENT SUPÉRIEUR,")
                .setTextAlignment(TextAlignment.CENTER)
                .setBold().setFontSize(10));
        doc.add(new Paragraph("DE LA RECHERCHE ET DE L'INNOVATION (MESRI)")
                .setTextAlignment(TextAlignment.CENTER)
                .setBold().setFontSize(10));

        doc.add(new Paragraph("Direction Générale de la Recherche et de l'Innovation (DGRI)")
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(9)
                .setFontColor(GRIS_TEXTE));
    }

    private LineSeparator separateur() {
        SolidLine ligne = new SolidLine(1f);
        ligne.setColor(VERT_BURKINA);
        return new LineSeparator(ligne).setMarginTop(4).setMarginBottom(4);
    }

    private void ajouterBandeauDecision(Document doc) {
        Table bandeau = new Table(UnitValue.createPercentArray(new float[]{1}))
                .useAllAvailableWidth()
                .setBackgroundColor(VERT_BURKINA)
                .setBorder(Border.NO_BORDER);

        Cell cell = new Cell()
                .add(new Paragraph("✓  ACCRÉDITATION ACCORDÉE")
                        .setBold().setFontSize(13)
                        .setFontColor(ColorConstants.WHITE)
                        .setTextAlignment(TextAlignment.CENTER))
                .setBorder(Border.NO_BORDER)
                .setPadding(10);
        bandeau.addCell(cell);
        doc.add(bandeau);
    }

    private void ajouterSectionInfos(Document doc,
                                      String numero,
                                      LocalDate dateSignature,
                                      LocalDate dateDeliberation,
                                      DemandeAccreditation demande) {
        // Tableau à 2 colonnes : libellé | valeur
        Table table = new Table(UnitValue.createPercentArray(new float[]{35, 65}))
                .useAllAvailableWidth();

        ajouterLigne(table, "Numéro d'arrêté",       numero);
        ajouterLigne(table, "Date de délibération",   dateDeliberation.format(FMT_DATE));
        ajouterLigne(table, "Date de signature",      dateSignature.format(FMT_DATE));
        ajouterLigne(table, "Établissement",
                demande.getEtablissement() != null
                        ? demande.getEtablissement().getNomEtablissement() : "—");
        if (demande.getEtablissement() != null && demande.getEtablissement().getSigle() != null) {
            ajouterLigne(table, "Sigle", demande.getEtablissement().getSigle());
        }
        if (demande.getEtablissement() != null) {
            String adresse = concat(demande.getEtablissement().getCommune(),
                    demande.getEtablissement().getRegion());
            ajouterLigne(table, "Adresse", adresse);
        }
        ajouterLigne(table, "Promoteur",
                demande.getPromoteur() != null
                        ? demande.getPromoteur().getNomPromoteur() + " "
                          + demande.getPromoteur().getPrenomPromoteur()
                        : "—");
        if (demande.getPromoteur() != null && demande.getPromoteur().getGradePromoteur() != null) {
            ajouterLigne(table, "Grade", demande.getPromoteur().getGradePromoteur());
        }
        ajouterLigne(table, "Type de demande",
                demande.getTypeDemande() != null
                        ? demande.getTypeDemande().getLibelleTypeDemande() : "—");
        ajouterLigne(table, "Décision", "ACCRÉDITÉ(E)");

        doc.add(table);
    }

    private void ajouterLigne(Table table, String libelle, String valeur) {
        table.addCell(new Cell()
                .add(new Paragraph(libelle).setBold().setFontSize(9).setFontColor(GRIS_TEXTE))
                .setBackgroundColor(GRIS_CLAIR)
                .setBorder(new SolidBorder(ColorConstants.WHITE, 1))
                .setPadding(5));
        table.addCell(new Cell()
                .add(new Paragraph(valeur != null ? valeur : "—").setFontSize(9))
                .setBorder(new SolidBorder(ColorConstants.WHITE, 1))
                .setPadding(5));
    }

    private void ajouterAttestation(Document doc,
                                     DemandeAccreditation demande,
                                     String numero,
                                     LocalDate dateSignature,
                                     LocalDate dateDeliberation) {
        String nomEtablissement = demande.getEtablissement() != null
                ? demande.getEtablissement().getNomEtablissement() : "l'établissement";
        String typeLibelle = demande.getTypeDemande() != null
                ? demande.getTypeDemande().getLibelleTypeDemande().toLowerCase() : "l'accréditation";
        LocalDate dateExpiration = dateSignature.plusYears(DUREE_VALIDITE_ANNEES);

        doc.add(new Paragraph("ATTESTATION OFFICIELLE D'ACCRÉDITATION")
                .setBold().setFontSize(11)
                .setFontColor(VERT_BURKINA)
                .setMarginTop(8));

        String texte =
                "Le Ministère de l'Enseignement Supérieur, de la Recherche et de l'Innovation "
                + "du Burkina Faso, agissant par délégation de la Direction Générale de la "
                + "Recherche et de l'Innovation (DGRI), atteste par le présent arrêté n° " + numero
                + " que l'établissement « " + nomEtablissement + " » a obtenu l'autorisation "
                + "de " + typeLibelle + " suite à la délibération de la commission d'experts "
                + "en date du " + dateDeliberation.format(FMT_DATE) + ".\n\n"
                + "Le présent arrêté est délivré conformément à la réglementation en vigueur "
                + "relative à l'accréditation des établissements privés de recherche au Burkina Faso "
                + "et prend effet à compter de la date de signature, soit le "
                + dateSignature.format(FMT_DATE) + ", pour une durée de "
                + DUREE_VALIDITE_ANNEES + " (cinq) ans, jusqu'au "
                + dateExpiration.format(FMT_DATE) + ".\n\n"
                + "Tout manquement aux engagements pris ou aux normes en vigueur pourra entraîner "
                + "la suspension ou le retrait du présent arrêté selon les procédures établies.";

        doc.add(new Paragraph(texte)
                .setFontSize(9.5f)
                .setTextAlignment(TextAlignment.JUSTIFIED)
                .setFontColor(GRIS_TEXTE)
                .setMarginTop(4)
                .setFixedLeading(14f));
    }

    private void ajouterQrCode(Document doc, String urlVerification) {
        try {
            byte[] qr = qrCodeService.genererPng(urlVerification);
            Image imgQr = new Image(ImageDataFactory.create(qr))
                    .setWidth(90).setHeight(90)
                    .setHorizontalAlignment(HorizontalAlignment.CENTER);

            Table tableQr = new Table(UnitValue.createPercentArray(new float[]{1}))
                    .useAllAvailableWidth();
            tableQr.addCell(new Cell()
                    .add(imgQr)
                    .setBorder(Border.NO_BORDER)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setPadding(4));
            tableQr.addCell(new Cell()
                    .add(new Paragraph("Scannez ce QR code pour vérifier l'authenticité de cet arrêté")
                            .setFontSize(8).setItalic()
                            .setFontColor(GRIS_TEXTE)
                            .setTextAlignment(TextAlignment.CENTER))
                    .setBorder(Border.NO_BORDER)
                    .setPadding(2));
            tableQr.addCell(new Cell()
                    .add(new Paragraph(urlVerification)
                            .setFontSize(7).setFontColor(VERT_BURKINA)
                            .setTextAlignment(TextAlignment.CENTER))
                    .setBorder(Border.NO_BORDER)
                    .setPadding(2));
            doc.add(tableQr);
        } catch (Exception e) {
            doc.add(new Paragraph("Vérification : " + urlVerification)
                    .setFontSize(8).setFontColor(GRIS_TEXTE));
        }
    }

    private void ajouterPiedDePage(Document doc, LocalDate dateSignature) {
        doc.add(new Paragraph(
                "Ouagadougou, le " + dateSignature.format(FMT_DATE)
                + "  —  Document généré automatiquement par la plateforme DGRI")
                .setFontSize(8).setItalic()
                .setFontColor(GRIS_TEXTE)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(6));
    }

    /** Login de l'utilisateur courant depuis le contexte de sécurité, "system" par défaut. */
    private String acteurCourant() {
        try {
            String name = SecurityContextHolder.getContext().getAuthentication().getName();
            return (name == null || name.isEmpty()) ? "system" : name;
        } catch (Exception e) {
            return "system";
        }
    }

    private String concat(String... parties) {
        StringBuilder sb = new StringBuilder();
        for (String p : parties) {
            if (p != null && !p.trim().isEmpty()) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(p.trim());
            }
        }
        return sb.length() > 0 ? sb.toString() : "—";
    }
}
