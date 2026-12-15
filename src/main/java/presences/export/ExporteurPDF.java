package presences.export;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import presences.modele.FicheAppel;
import presences.modele.LignePresence;
import presences.modele.StatutPresence;

import java.awt.Color;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

/**
 * Exporte une fiche d'appel au format PDF avec OpenPDF.
 */
public class ExporteurPDF implements Exporteur {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Color COULEUR_BORDURE = new Color(80, 80, 80);
    private static final Color COULEUR_ENTETE_FOND = new Color(235, 235, 235);

    @Override
    public void exporter(FicheAppel fiche, String chemin) throws IOException {
        Document document = new Document(PageSize.A4, 42, 42, 45, 45);
        try (FileOutputStream fos = new FileOutputStream(chemin)) {
            PdfWriter.getInstance(document, fos);
            document.open();

            Font policeTitre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.BLACK);
            Font policeSousTitre = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.DARK_GRAY);
            Font policeLabel = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
            Font policeValeur = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
            Font policeEnteteTableau = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
            Font policeCellule = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
            Font policeTotal = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);

            // Titre simple et sobre
            Paragraph sousTitre = new Paragraph("Année académique 2026-2027", policeSousTitre);
            sousTitre.setAlignment(Element.ALIGN_CENTER);
            document.add(sousTitre);

            Paragraph titre = new Paragraph("FICHE DE PRÉSENCE", policeTitre);
            titre.setAlignment(Element.ALIGN_CENTER);
            titre.setSpacingBefore(2);
            titre.setSpacingAfter(18);
            document.add(titre);

            // Informations de la séance sur 2 colonnes sans bordures lourdes
            PdfPTable tableInfo = new PdfPTable(new float[]{1f, 1f});
            tableInfo.setWidthPercentage(100);
            tableInfo.setSpacingAfter(16);

            tableInfo.addCell(creerCelluleInfo("Classe : ", fiche.getNomClasse(), policeLabel, policeValeur));
            tableInfo.addCell(creerCelluleInfo("Date et heure : ", fiche.getDateHeure().format(FORMAT_DATE), policeLabel, policeValeur));
            tableInfo.addCell(creerCelluleInfo("Matière : ", fiche.getLibelleMatiere(), policeLabel, policeValeur));
            tableInfo.addCell(creerCelluleInfo("Enseignant : ", fiche.getNomEnseignant(), policeLabel, policeValeur));
            document.add(tableInfo);

            // Tableau nominatif classique (imprimable en noir et blanc)
            PdfPTable table = new PdfPTable(new float[]{0.6f, 1.8f, 2.1f, 2.1f, 1.2f});
            table.setWidthPercentage(100);
            table.setHeaderRows(1);

            String[] entetes = {"N°", "Matricule", "Nom", "Prénom", "Statut"};
            for (String entete : entetes) {
                PdfPCell cell = new PdfPCell(new Phrase(entete, policeEnteteTableau));
                cell.setBackgroundColor(COULEUR_ENTETE_FOND);
                cell.setBorderColor(COULEUR_BORDURE);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setPadding(6);
                table.addCell(cell);
            }

            int numero = 1;
            int totalPresents = 0;
            int totalAbsents = 0;

            for (LignePresence ligne : fiche.getLignes()) {
                boolean estPresent = ligne.getStatut() == StatutPresence.PRESENT;
                if (estPresent) {
                    totalPresents++;
                } else {
                    totalAbsents++;
                }

                table.addCell(creerCellule(String.valueOf(numero), policeCellule, Element.ALIGN_CENTER));
                table.addCell(creerCellule(ligne.getMatricule(), policeCellule, Element.ALIGN_LEFT));
                table.addCell(creerCellule(ligne.getNom(), policeCellule, Element.ALIGN_LEFT));
                table.addCell(creerCellule(ligne.getPrenom(), policeCellule, Element.ALIGN_LEFT));
                table.addCell(creerCellule(estPresent ? "Présent" : "Absent", policeCellule, Element.ALIGN_CENTER));
                numero++;
            }

            document.add(table);

            // Récapitulatif simple
            Paragraph totaux = new Paragraph(
                    String.format("Effectif : %d   -   Présents : %d   -   Absents : %d",
                            totalPresents + totalAbsents, totalPresents, totalAbsents),
                    policeTotal
            );
            totaux.setSpacingBefore(14);
            document.add(totaux);

            // Zone signature enseignant
            Paragraph signature = new Paragraph("Signature de l'enseignant : _______________________", policeValeur);
            signature.setSpacingBefore(28);
            signature.setAlignment(Element.ALIGN_RIGHT);
            document.add(signature);

            document.close();
        } catch (DocumentException e) {
            throw new IOException("Erreur lors de la génération du PDF.", e);
        }
    }

    private PdfPCell creerCelluleInfo(String label, String valeur, Font policeLabel, Font policeValeur) {
        Phrase phrase = new Phrase();
        phrase.add(new com.lowagie.text.Chunk(label, policeLabel));
        phrase.add(new com.lowagie.text.Chunk(valeur != null ? valeur : "", policeValeur));
        PdfPCell cell = new PdfPCell(phrase);
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.setPaddingBottom(6);
        cell.setPaddingLeft(0);
        return cell;
    }

    private PdfPCell creerCellule(String texte, Font police, int alignement) {
        PdfPCell cell = new PdfPCell(new Phrase(texte != null ? texte : "", police));
        cell.setHorizontalAlignment(alignement);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(5);
        cell.setBorderColor(COULEUR_BORDURE);
        return cell;
    }
}
