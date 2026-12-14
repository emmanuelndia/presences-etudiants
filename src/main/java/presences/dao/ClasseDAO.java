package presences.dao;

import presences.modele.Classe;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Accès aux données de la table classe.
 */
public class ClasseDAO {

    public int ajouter(Classe classe) throws SQLException {
        String sql = "INSERT INTO classe (nom) VALUES (?)";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, classe.getNom());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    classe.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Impossible de récupérer l'identifiant de la classe ajoutée.");
    }

    public void modifier(Classe classe) throws SQLException {
        String sql = "UPDATE classe SET nom = ? WHERE id = ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, classe.getNom());
            ps.setInt(2, classe.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM classe WHERE id = ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Classe> lister() throws SQLException {
        List<Classe> liste = new ArrayList<>();
        String sql = "SELECT id, nom FROM classe ORDER BY nom";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Classe(rs.getInt("id"), rs.getString("nom")));
            }
        }
        return liste;
    }

    public Classe trouverParId(int id) throws SQLException {
        String sql = "SELECT id, nom FROM classe WHERE id = ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Classe(rs.getInt("id"), rs.getString("nom"));
                }
            }
        }
        return null;
    }

    public boolean nomExiste(String nom, Integer idExclu) throws SQLException {
        String sql = idExclu == null
                ? "SELECT 1 FROM classe WHERE LOWER(nom) = LOWER(?)"
                : "SELECT 1 FROM classe WHERE LOWER(nom) = LOWER(?) AND id <> ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nom);
            if (idExclu != null) {
                ps.setInt(2, idExclu);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int compterEtudiants(int classeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM etudiant WHERE classe_id = ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int compterAffectations(int classeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM affectation WHERE classe_id = ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
