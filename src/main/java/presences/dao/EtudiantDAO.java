package presences.dao;

import presences.modele.Classe;
import presences.modele.Etudiant;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Accès aux données de la table etudiant.
 */
public class EtudiantDAO {

    public int ajouter(Etudiant etudiant) throws SQLException {
        String sql = "INSERT INTO etudiant (matricule, nom, prenom, classe_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, etudiant.getMatricule());
            ps.setString(2, etudiant.getNom());
            ps.setString(3, etudiant.getPrenom());
            ps.setInt(4, etudiant.getClasse().getId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    etudiant.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Impossible de récupérer l'identifiant de l'étudiant ajouté.");
    }

    public void modifier(Etudiant etudiant) throws SQLException {
        String sql = "UPDATE etudiant SET matricule = ?, nom = ?, prenom = ?, classe_id = ? WHERE id = ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, etudiant.getMatricule());
            ps.setString(2, etudiant.getNom());
            ps.setString(3, etudiant.getPrenom());
            ps.setInt(4, etudiant.getClasse().getId());
            ps.setInt(5, etudiant.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM etudiant WHERE id = ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Etudiant> lister() throws SQLException {
        List<Etudiant> liste = new ArrayList<>();
        String sql = """
                SELECT e.id, e.matricule, e.nom, e.prenom, c.id AS classe_id, c.nom AS classe_nom
                FROM etudiant e
                JOIN classe c ON c.id = e.classe_id
                ORDER BY c.nom, e.nom, e.prenom
                """;
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(mapperEtudiant(rs));
            }
        }
        return liste;
    }

    public List<Etudiant> trouverParClasse(Classe classe) throws SQLException {
        List<Etudiant> liste = new ArrayList<>();
        String sql = """
                SELECT e.id, e.matricule, e.nom, e.prenom, c.id AS classe_id, c.nom AS classe_nom
                FROM etudiant e
                JOIN classe c ON c.id = e.classe_id
                WHERE e.classe_id = ?
                ORDER BY e.nom, e.prenom
                """;
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classe.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapperEtudiant(rs));
                }
            }
        }
        return liste;
    }

    public boolean matriculeExiste(String matricule) throws SQLException {
        return matriculeExiste(matricule, null);
    }

    public boolean matriculeExiste(String matricule, Integer idExclu) throws SQLException {
        String sql = idExclu == null
                ? "SELECT 1 FROM etudiant WHERE LOWER(matricule) = LOWER(?)"
                : "SELECT 1 FROM etudiant WHERE LOWER(matricule) = LOWER(?) AND id <> ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, matricule);
            if (idExclu != null) {
                ps.setInt(2, idExclu);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Etudiant mapperEtudiant(ResultSet rs) throws SQLException {
        Classe classe = new Classe(rs.getInt("classe_id"), rs.getString("classe_nom"));
        return new Etudiant(
                rs.getInt("id"),
                rs.getString("matricule"),
                rs.getString("nom"),
                rs.getString("prenom"),
                classe
        );
    }
}
