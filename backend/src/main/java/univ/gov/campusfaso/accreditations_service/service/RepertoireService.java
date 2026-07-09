package univ.gov.campusfaso.accreditations_service.service;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.accreditations_service.dao.entity.Etablissement;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutEtablissement;
import univ.gov.campusfaso.accreditations_service.dao.repository.EtablissementRepository;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * Service du répertoire public des établissements accrédités (cahier §6.4).
 * Permet la consultation filtrée et l'export CSV / Excel.
 */
@Service
public class RepertoireService {

    private final EtablissementRepository etablissementRepository;

    @Autowired
    public RepertoireService(EtablissementRepository etablissementRepository) {
        this.etablissementRepository = etablissementRepository;
    }

    /** Liste des établissements actuellement accrédités (statut OUVERT). */
    public List<Etablissement> listerAccredites() {
        return etablissementRepository.findByStatutEtablissement(EStatutEtablissement.OUVERT);
    }

    /** Filtre par région. */
    public List<Etablissement> listerAccreditesParRegion(String region) {
        return etablissementRepository.findByStatutEtablissementAndRegion(
                EStatutEtablissement.OUVERT, region);
    }

    /**
     * Construit un CSV en mémoire des établissements accrédités.
     * Format simple : un en-tête + une ligne par établissement.
     */
    public String exporterCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append("nom;sigle;region;province;commune;email;site_web\n");
        for (Etablissement e : listerAccredites()) {
            sb.append(echapper(e.getNomEtablissement())).append(';')
              .append(echapper(e.getSigle())).append(';')
              .append(echapper(e.getRegion())).append(';')
              .append(echapper(e.getProvince())).append(';')
              .append(echapper(e.getCommune())).append(';')
              .append(echapper(e.getEmailEtablissement())).append(';')
              .append(echapper(e.getSiteWeb())).append('\n');
        }
        return sb.toString();
    }

    /** Construit un fichier .xlsx (Excel) des établissements accrédités. */
    public byte[] exporterExcel() throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream sortie = new ByteArrayOutputStream()) {

            XSSFSheet feuille = workbook.createSheet("Etablissements accredites");
            String[] entetes = {"Nom", "Sigle", "Region", "Province", "Commune", "Email", "Site web"};
            Row enteteLigne = feuille.createRow(0);
            for (int i = 0; i < entetes.length; i++) {
                Cell c = enteteLigne.createCell(i);
                c.setCellValue(entetes[i]);
            }

            int ligne = 1;
            for (Etablissement e : listerAccredites()) {
                Row r = feuille.createRow(ligne++);
                r.createCell(0).setCellValue(nullSafe(e.getNomEtablissement()));
                r.createCell(1).setCellValue(nullSafe(e.getSigle()));
                r.createCell(2).setCellValue(nullSafe(e.getRegion()));
                r.createCell(3).setCellValue(nullSafe(e.getProvince()));
                r.createCell(4).setCellValue(nullSafe(e.getCommune()));
                r.createCell(5).setCellValue(nullSafe(e.getEmailEtablissement()));
                r.createCell(6).setCellValue(nullSafe(e.getSiteWeb()));
            }

            workbook.write(sortie);
            return sortie.toByteArray();
        }
    }

    /** Évite les NPE dans le CSV et échappe les ';'. */
    private String echapper(String valeur) {
        if (valeur == null) return "";
        return valeur.replace(';', ',').replace('\n', ' ');
    }

    private String nullSafe(String s) {
        return s == null ? "" : s;
    }
}
