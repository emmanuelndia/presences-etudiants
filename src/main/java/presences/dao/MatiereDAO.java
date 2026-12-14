package presences.dao;

import presences.modele.Matiere;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Accès aux données de la table matiere.
 */
public class MatiereDAO {

    public int ajouter(Matiere matiere) throws SQLException {
        String sql = "INSERT INTO matiere (libelle) VALUES (?)";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, matiere.getLibelle());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    matiere.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Impossible de récupérer l'identifiant de la matière ajoutée.");
    }

    public void modifier(Matiere matiere) throws SQLException {
        String sql = "UPDATE matiere SET libelle = ? WHERE id = ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, matiere.getLibelle());
            ps.setInt(2, matiere.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM matiere WHERE id = ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Matiere> lister() throws SQLException {
        List<Matiere> liste = new ArrayList<>();
        String sql = "SELECT id, libelle FROM matiere ORDER BY libelle";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Matiere(rs.getInt("id"), rs.getString("libelle")));
            }
        }
        return liste;
    }

    public boolean libelleExiste(String libelle, Integer idExclu) throws SQLException {
        String sql = idExclu == null
                ? "SELECT 1 FROM matiere WHERE LOWER(libelle) = LOWER(?)"
                : "SELECT 1 FROM matiere WHERE LOWER(libelle) = LOWER(?) AND id <> ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, libelle);
            if (idExclu != null) {
                ps.setInt(2, idExclu);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int compterAffectations(int matiereId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM affectation WHERE matiere_id = ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, matiereId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
