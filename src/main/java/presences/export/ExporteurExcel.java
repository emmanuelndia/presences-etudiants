package presences.export;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import presences.modele.FicheAppel;
import presences.modele.LignePresence;
import presences.modele.StatutPresence;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

/**
 * Exporte une fiche d'appel au format Excel (.xlsx) avec Apache POI.
 */
public class ExporteurExcel implements Exporteur {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @Override
    public void exporter(FicheAppel fiche, String chemin) throws IOException {
        try (Workbook classeur = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(chemin)) {

            Sheet feuille = classeur.createSheet("Fiche de présence");

            // Styles
            Font fontTitre = classeur.createFont();
            fontTitre.setBold(true);
            fontTitre.setFontHeightInPoints((short) 14);
            fontTitre.setColor(IndexedColors.DARK_BLUE.getIndex());
            CellStyle styleTitre = classeur.createCellStyle();
            styleTitre.setFont(fontTitre);
            styleTitre.setAlignment(HorizontalAlignment.CENTER);

            Font fontGras = classeur.createFont();
            fontGras.setBold(true);
            CellStyle styleLabel = classeur.createCellStyle();
            styleLabel.setFont(fontGras);

            Font fontEntete = classeur.createFont();
            fontEntete.setBold(true);
            fontEntete.setColor(IndexedColors.WHITE.getIndex());
            CellStyle styleEntete = classeur.createCellStyle();
            styleEntete.setFont(fontEntete);
            styleEntete.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            styleEntete.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            styleEntete.setAlignment(HorizontalAlignment.CENTER);
            appliquerBordures(styleEntete);

            CellStyle styleCellule = classeur.createCellStyle();
            appliquerBordures(styleCellule);

            CellStyle styleCentre = classeur.createCellStyle();
            styleCentre.setAlignment(HorizontalAlignment.CENTER);
            appliquerBordures(styleCentre);

            // Titre
            Row rowTitre = feuille.createRow(0);
            Cell cellTitre = rowTitre.createCell(0);
            cellTitre.setCellValue("FICHE DE PRÉSENCE");
            cellTitre.setCellStyle(styleTitre);
            feuille.addMergedRegion(new CellRangeAddress(0, 0, 0, 4));

            // Métadonnées
            ecrireInfo(feuille, 2, "Date et heure", fiche.getDateHeure().format(FORMAT_DATE), styleLabel);
            ecrireInfo(feuille, 3, "Enseignant", fiche.getNomEnseignant(), styleLabel);
            ecrireInfo(feuille, 4, "Classe", fiche.getNomClasse(), styleLabel);
            ecrireInfo(feuille, 5, "Matière", fiche.getLibelleMatiere(), styleLabel);

            // En-têtes du tableau
            int indexEntete = 7;
            Row rowEntete = feuille.createRow(indexEntete);
            String[] entetes = {"N°", "Matricule", "Nom", "Prénom", "Statut"};
            for (int i = 0; i < entetes.length; i++) {
                Cell cell = rowEntete.createCell(i);
                cell.setCellValue(entetes[i]);
                cell.setCellStyle(styleEntete);
            }

            // Lignes nominatives
            int rowIndex = indexEntete + 1;
            int numero = 1;
            int totalPresents = 0;
            int totalAbsents = 0;

            for (LignePresence ligne : fiche.getLignes()) {
                Row row = feuille.createRow(rowIndex++);
                boolean estPresent = ligne.getStatut() == StatutPresence.PRESENT;
                if (estPresent) {
                    totalPresents++;
                } else {
                    totalAbsents++;
                }

                Cell cNum = row.createCell(0);
                cNum.setCellValue(numero++);
                cNum.setCellStyle(styleCentre);

                Cell cMat = row.createCell(1);
                cMat.setCellValue(ligne.getMatricule());
                cMat.setCellStyle(styleCellule);

                Cell cNom = row.createCell(2);
                cNom.setCellValue(ligne.getNom());
                cNom.setCellStyle(styleCellule);

                Cell cPrenom = row.createCell(3);
                cPrenom.setCellValue(ligne.getPrenom());
                cPrenom.setCellStyle(styleCellule);

                Cell cStatut = row.createCell(4);
                cStatut.setCellValue(estPresent ? "PRÉSENT" : "ABSENT");
                cStatut.setCellStyle(styleCentre);
            }

            // Totaux
            Row rowTotal = feuille.createRow(rowIndex + 1);
            Cell cellTotal = rowTotal.createCell(0);
            cellTotal.setCellValue(String.format(
                    "Total présents : %d    |    Total absents : %d    |    Effectif : %d",
                    totalPresents, totalAbsents, totalPresents + totalAbsents
            ));
            cellTotal.setCellStyle(styleLabel);
            feuille.addMergedRegion(new CellRangeAddress(rowIndex + 1, rowIndex + 1, 0, 4));

            for (int i = 0; i < entetes.length; i++) {
                feuille.autoSizeColumn(i);
                feuille.setColumnWidth(i, Math.max(feuille.getColumnWidth(i) + 600, 3200));
            }

            classeur.write(fos);
        }
    }

    private void ecrireInfo(Sheet feuille, int indexLigne, String label, String valeur, CellStyle styleLabel) {
        Row row = feuille.createRow(indexLigne);
        Cell cLabel = row.createCell(0);
        cLabel.setCellValue(label);
        cLabel.setCellStyle(styleLabel);
        Cell cVal = row.createCell(1);
        cVal.setCellValue(valeur != null ? valeur : "");
        feuille.addMergedRegion(new CellRangeAddress(indexLigne, indexLigne, 1, 4));
    }

    private void appliquerBordures(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }
}
