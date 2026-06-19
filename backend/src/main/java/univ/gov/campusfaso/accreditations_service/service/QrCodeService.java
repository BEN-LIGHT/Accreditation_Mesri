package univ.gov.campusfaso.accreditations_service.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Génère un QR Code PNG à partir d'une URL.
 * Utilisé pour intégrer un code de vérification dans l'arrêté.
 */
@Service
public class QrCodeService {

    private static final int TAILLE_PAR_DEFAUT = 200;

    /**
     * Encode l'URL en QR Code PNG et retourne les octets de l'image.
     */
    public byte[] genererPng(String contenu) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(contenu, BarcodeFormat.QR_CODE, TAILLE_PAR_DEFAUT, TAILLE_PAR_DEFAUT);
            ByteArrayOutputStream sortie = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", sortie);
            return sortie.toByteArray();
        } catch (com.google.zxing.WriterException | IOException e) {
            throw new IllegalStateException("Echec de la generation du QR Code", e);
        }
    }
}
