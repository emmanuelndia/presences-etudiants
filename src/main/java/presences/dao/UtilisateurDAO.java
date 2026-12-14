package presences.dao;

import presences.modele.Administrateur;
import presences.modele.Enseignant;
import presences.modele.Utilisateur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Accès aux données de la table utilisateur.
 */
public class UtilisateurDAO {

    public Utilisateur trouverParLogin(String login) throws SQLException {
        String sql = "SELECT id, nom, prenom, login, mot_de_passe_hash, role, telephone FROM utilisateur WHERE login = ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapperUtilisateur(rs);
                }
            }
        }
        return null;
    }

    public Utilisateur trouverParId(int id) throws SQLException {
        String sql = "SELECT id, nom, prenom, login, mot_de_passe_hash, role, telephone FROM utilisateur WHERE id = ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapperUtilisateur(rs);
                }
            }
        }
        return null;
    }

    public boolean loginExiste(String login, Integer idExclu) throws SQLException {
        String sql = idExclu == null
                ? "SELECT 1 FROM utilisateur WHERE login = ?"
                : "SELECT 1 FROM utilisateur WHERE login = ? AND id <> ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            if (idExclu != null) {
                ps.setInt(2, idExclu);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int ajouter(Utilisateur utilisateur) throws SQLException {
        String sql = "INSERT INTO utilisateur (nom, prenom, login, mot_de_passe_hash, role, telephone) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, utilisateur.getNom());
            ps.setString(2, utilisateur.getPrenom());
            ps.setString(3, utilisateur.getLogin());
            ps.setString(4, utilisateur.getMotDePasseHash());
            ps.setString(5, utilisateur.getRole());
            ps.setString(6, utilisateur instanceof Enseignant e ? e.getTelephone() : null);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    utilisateur.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Impossible de récupérer l'identifiant de l'utilisateur ajouté.");
    }

    public void modifier(Utilisateur utilisateur) throws SQLException {
        String sql = "UPDATE utilisateur SET nom = ?, prenom = ?, login = ?, mot_de_passe_hash = ?, telephone = ? WHERE id = ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, utilisateur.getNom());
            ps.setString(2, utilisateur.getPrenom());
            ps.setString(3, utilisateur.getLogin());
            ps.setString(4, utilisateur.getMotDePasseHash());
            ps.setString(5, utilisateur instanceof Enseignant e ? e.getTelephone() : null);
            ps.setInt(6, utilisateur.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM utilisateur WHERE id = ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Enseignant> listerEnseignants() throws SQLException {
        List<Enseignant> liste = new ArrayList<>();
        String sql = "SELECT id, nom, prenom, login, mot_de_passe_hash, telephone FROM utilisateur WHERE role = 'ENSEIGNANT' ORDER BY nom, prenom";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Enseignant(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("login"),
                        rs.getString("mot_de_passe_hash"),
                        rs.getString("telephone")
                ));
            }
        }
        return liste;
    }

    public List<Utilisateur> listerTous() throws SQLException {
        List<Utilisateur> liste = new ArrayList<>();
        String sql = "SELECT id, nom, prenom, login, mot_de_passe_hash, role, telephone FROM utilisateur ORDER BY role, nom, prenom";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(mapperUtilisateur(rs));
            }
        }
        return liste;
    }

    public int compterAffectations(int enseignantId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM affectation WHERE enseignant_id = ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, enseignantId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int compterFiches(int enseignantId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM fiche_appel WHERE enseignant_id = ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, enseignantId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Utilisateur mapperUtilisateur(ResultSet rs) throws SQLException {
        String role = rs.getString("role");
        if ("ADMIN".equals(role)) {
            return new Administrateur(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("login"),
                    rs.getString("mot_de_passe_hash")
            );
        }
        return new Enseignant(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getString("login"),
                rs.getString("mot_de_passe_hash"),
                rs.getString("telephone")
        );
    }
}
