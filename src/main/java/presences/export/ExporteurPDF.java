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

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final Color COULEUR_PRIMAIRE = new Color(33, 64, 115);
    private static final Color COULEUR_FOND_ZEBRE = new Color(242, 245, 250);
    private static final Color COULEUR_PRESENT = new Color(22, 128, 61);
    private static final Color COULEUR_ABSENT = new Color(185, 28, 28);

    @Override
    public void exporter(FicheAppel fiche, String chemin) throws IOException {
        Document document = new Document(PageSize.A4, 36, 36, 40, 40);
        try (FileOutputStream fos = new FileOutputStream(chemin)) {
            PdfWriter.getInstance(document, fos);
            document.open();

            Font policeTitre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, COULEUR_PRIMAIRE);
            Font policeLabel = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.DARK_GRAY);
            Font policeValeur = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
            Font policeEnteteTableau = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
            Font policeCellule = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);
            Font policeTotal = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, COULEUR_PRIMAIRE);

            // Titre
            Paragraph titre = new Paragraph("FICHE DE PRÉSENCE", policeTitre);
            titre.setAlignment(Element.ALIGN_CENTER);
            titre.setSpacingAfter(14);
            document.add(titre);

            // En-tête d'informations
            PdfPTable tableInfo = new PdfPTable(new float[]{1.2f, 2.8f});
            tableInfo.setWidthPercentage(100);
            tableInfo.setSpacingAfter(16);

            ajouterLigneInfo(tableInfo, "Date et heure", fiche.getDateHeure().format(FORMAT_DATE), policeLabel, policeValeur);
            ajouterLigneInfo(tableInfo, "Enseignant", fiche.getNomEnseignant(), policeLabel, policeValeur);
            ajouterLigneInfo(tableInfo, "Classe", fiche.getNomClasse(), policeLabel, policeValeur);
            ajouterLigneInfo(tableInfo, "Matière", fiche.getLibelleMatiere(), policeLabel, policeValeur);
            document.add(tableInfo);

            // Tableau nominatif
            PdfPTable table = new PdfPTable(new float[]{0.6f, 1.8f, 2.0f, 2.0f, 1.3f});
            table.setWidthPercentage(100);
            table.setHeaderRows(1);

            String[] entetes = {"N°", "Matricule", "Nom", "Prénom", "Statut"};
            for (String entete : entetes) {
                PdfPCell cell = new PdfPCell(new Phrase(entete, policeEnteteTableau));
                cell.setBackgroundColor(COULEUR_PRIMAIRE);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(6);
                table.addCell(cell);
            }

            int numero = 1;
            int totalPresents = 0;
            int totalAbsents = 0;

            for (LignePresence ligne : fiche.getLignes()) {
                Color fond = (numero % 2 == 0) ? COULEUR_FOND_ZEBRE : Color.WHITE;
                boolean estPresent = ligne.getStatut() == StatutPresence.PRESENT;
                if (estPresent) {
                    totalPresents++;
                } else {
                    totalAbsents++;
                }

                table.addCell(creerCellule(String.valueOf(numero), policeCellule, fond, Element.ALIGN_CENTER));
                table.addCell(creerCellule(ligne.getMatricule(), policeCellule, fond, Element.ALIGN_LEFT));
                table.addCell(creerCellule(ligne.getNom(), policeCellule, fond, Element.ALIGN_LEFT));
                table.addCell(creerCellule(ligne.getPrenom(), policeCellule, fond, Element.ALIGN_LEFT));

                Font policeStatut = FontFactory.getFont(
                        FontFactory.HELVETICA_BOLD, 9, estPresent ? COULEUR_PRESENT : COULEUR_ABSENT
                );
                table.addCell(creerCellule(estPresent ? "PRÉSENT" : "ABSENT", policeStatut, fond, Element.ALIGN_CENTER));
                numero++;
            }

            document.add(table);

            // Totaux en bas
            Paragraph totaux = new Paragraph(
                    String.format("Total des présents : %d    |    Total des absents : %d    |    Effectif : %d",
                            totalPresents, totalAbsents, totalPresents + totalAbsents),
                    policeTotal
            );
            totaux.setSpacingBefore(14);
            totaux.setAlignment(Element.ALIGN_RIGHT);
            document.add(totaux);

            document.close();
        } catch (DocumentException e) {
            throw new IOException("Erreur lors de la génération du PDF.", e);
        }
    }

    private void ajouterLigneInfo(PdfPTable table, String label, String valeur,
                                  Font policeLabel, Font policeValeur) {
        PdfPCell cLabel = new PdfPCell(new Phrase(label, policeLabel));
        cLabel.setBackgroundColor(COULEUR_FOND_ZEBRE);
        cLabel.setPadding(6);
        cLabel.setBorderColor(Color.LIGHT_GRAY);
        table.addCell(cLabel);

        PdfPCell cValeur = new PdfPCell(new Phrase(valeur != null ? valeur : "", policeValeur));
        cValeur.setPadding(6);
        cValeur.setBorderColor(Color.LIGHT_GRAY);
        table.addCell(cValeur);
    }

    private PdfPCell creerCellule(String texte, Font police, Color fond, int alignement) {
        PdfPCell cell = new PdfPCell(new Phrase(texte != null ? texte : "", police));
        cell.setBackgroundColor(fond);
        cell.setHorizontalAlignment(alignement);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(5);
        cell.setBorderColor(new Color(210, 215, 222));
        return cell;
    }
}
