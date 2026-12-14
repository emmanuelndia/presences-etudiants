package presences.dao;

import presences.modele.Enseignant;
import presences.modele.FicheAppel;
import presences.modele.LignePresence;
import presences.modele.StatutPresence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Accès aux données des tables fiche_appel et ligne_presence.
 */
public class FicheDAO {

    /**
     * Enregistre une fiche d'appel et toutes ses lignes dans une seule transaction.
     */
    public int enregistrer(FicheAppel fiche) throws SQLException {
        String sqlFiche = """
                INSERT INTO fiche_appel (date_heure, enseignant_id, nom_enseignant, nom_classe, libelle_matiere)
                VALUES (?, ?, ?, ?, ?)
                """;
        String sqlLigne = """
                INSERT INTO ligne_presence (fiche_id, matricule, nom, prenom, statut)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConnexionBD.getConnexion()) {
            conn.setAutoCommit(false);
            try {
                int ficheId;
                try (PreparedStatement ps = conn.prepareStatement(sqlFiche, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, fiche.getDateHeure().toString());
                    ps.setInt(2, fiche.getEnseignantId());
                    ps.setString(3, fiche.getNomEnseignant());
                    ps.setString(4, fiche.getNomClasse());
                    ps.setString(5, fiche.getLibelleMatiere());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("Impossible de récupérer l'identifiant de la fiche enregistrée.");
                        }
                        ficheId = rs.getInt(1);
                    }
                }

                try (PreparedStatement psLigne = conn.prepareStatement(sqlLigne)) {
                    for (LignePresence ligne : fiche.getLignes()) {
                        psLigne.setInt(1, ficheId);
                        psLigne.setString(2, ligne.getMatricule());
                        psLigne.setString(3, ligne.getNom());
                        psLigne.setString(4, ligne.getPrenom());
                        psLigne.setString(5, ligne.getStatut().name());
                        psLigne.addBatch();
                    }
                    psLigne.executeBatch();
                }

                conn.commit();
                fiche.setId(ficheId);
                return ficheId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /**
     * Retourne les fiches d'un enseignant, de la plus récente à la plus ancienne, avec totaux calculés.
     */
    public List<FicheAppel> trouverParEnseignant(Enseignant enseignant) throws SQLException {
        List<FicheAppel> liste = new ArrayList<>();
        String sql = """
                SELECT f.id, f.date_heure, f.enseignant_id, f.nom_enseignant, f.nom_classe, f.libelle_matiere,
                       SUM(CASE WHEN l.statut = 'PRESENT' THEN 1 ELSE 0 END) AS nb_presents,
                       SUM(CASE WHEN l.statut = 'ABSENT' THEN 1 ELSE 0 END) AS nb_absents
                FROM fiche_appel f
                LEFT JOIN ligne_presence l ON l.fiche_id = f.id
                WHERE f.enseignant_id = ?
                GROUP BY f.id, f.date_heure, f.enseignant_id, f.nom_enseignant, f.nom_classe, f.libelle_matiere
                ORDER BY f.date_heure DESC, f.id DESC
                """;
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, enseignant.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    FicheAppel fiche = new FicheAppel(
                            rs.getInt("id"),
                            LocalDateTime.parse(rs.getString("date_heure")),
                            rs.getInt("enseignant_id"),
                            rs.getString("nom_enseignant"),
                            rs.getString("nom_classe"),
                            rs.getString("libelle_matiere")
                    );
                    fiche.setNombrePresents(rs.getInt("nb_presents"));
                    fiche.setNombreAbsents(rs.getInt("nb_absents"));
                    liste.add(fiche);
                }
            }
        }
        return liste;
    }

    /**
     * Charge une fiche complète avec toutes ses lignes nominatives.
     */
    public FicheAppel trouverParId(int id) throws SQLException {
        String sqlFiche = """
                SELECT id, date_heure, enseignant_id, nom_enseignant, nom_classe, libelle_matiere
                FROM fiche_appel
                WHERE id = ?
                """;
        String sqlLignes = """
                SELECT matricule, nom, prenom, statut
                FROM ligne_presence
                WHERE fiche_id = ?
                ORDER BY nom, prenom
                """;

        try (Connection conn = ConnexionBD.getConnexion()) {
            FicheAppel fiche;
            try (PreparedStatement ps = conn.prepareStatement(sqlFiche)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    fiche = new FicheAppel(
                            rs.getInt("id"),
                            LocalDateTime.parse(rs.getString("date_heure")),
                            rs.getInt("enseignant_id"),
                            rs.getString("nom_enseignant"),
                            rs.getString("nom_classe"),
                            rs.getString("libelle_matiere")
                    );
                }
            }

            List<LignePresence> lignes = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(sqlLignes)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lignes.add(new LignePresence(
                                rs.getString("matricule"),
                                rs.getString("nom"),
                                rs.getString("prenom"),
                                StatutPresence.valueOf(rs.getString("statut"))
                        ));
                    }
                }
            }
            fiche.setLignes(lignes);
            return fiche;
        }
    }
}
