package presences.dao;

import presences.modele.Affectation;
import presences.modele.Classe;
import presences.modele.Enseignant;
import presences.modele.Matiere;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Accès aux données de la table affectation.
 */
public class AffectationDAO {

    private static final String SELECT_BASE = """
            SELECT a.id,
                   c.id AS classe_id, c.nom AS classe_nom,
                   m.id AS matiere_id, m.libelle AS matiere_libelle,
                   u.id AS ens_id, u.nom AS ens_nom, u.prenom AS ens_prenom,
                   u.login AS ens_login, u.mot_de_passe_hash AS ens_hash, u.telephone AS ens_tel
            FROM affectation a
            JOIN classe c ON c.id = a.classe_id
            JOIN matiere m ON m.id = a.matiere_id
            LEFT JOIN utilisateur u ON u.id = a.enseignant_id
            """;

    public int ajouterMatiereAClasse(Classe classe, Matiere matiere) throws SQLException {
        String sql = "INSERT INTO affectation (classe_id, matiere_id, enseignant_id) VALUES (?, ?, NULL)";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, classe.getId());
            ps.setInt(2, matiere.getId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Impossible de récupérer l'identifiant de l'affectation créée.");
    }

    public Affectation trouver(Classe classe, Matiere matiere) throws SQLException {
        String sql = SELECT_BASE + " WHERE a.classe_id = ? AND a.matiere_id = ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classe.getId());
            ps.setInt(2, matiere.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapperAffectation(rs);
                }
            }
        }
        return null;
    }

    public void designerEnseignant(Affectation affectation, Enseignant enseignant) throws SQLException {
        String sql = "UPDATE affectation SET enseignant_id = ? WHERE id = ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, enseignant.getId());
            ps.setInt(2, affectation.getId());
            ps.executeUpdate();
        }
    }

    public List<Affectation> listerToutes() throws SQLException {
        List<Affectation> liste = new ArrayList<>();
        String sql = SELECT_BASE + " ORDER BY c.nom, m.libelle";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(mapperAffectation(rs));
            }
        }
        return liste;
    }

    public List<Affectation> listerParClasse(Classe classe) throws SQLException {
        List<Affectation> liste = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE a.classe_id = ? ORDER BY m.libelle";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classe.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapperAffectation(rs));
                }
            }
        }
        return liste;
    }

    public List<Affectation> trouverParEnseignant(Enseignant enseignant) throws SQLException {
        List<Affectation> liste = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE a.enseignant_id = ? ORDER BY c.nom, m.libelle";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, enseignant.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapperAffectation(rs));
                }
            }
        }
        return liste;
    }

    public boolean verifierAcces(Enseignant enseignant, Classe classe, Matiere matiere) throws SQLException {
        String sql = "SELECT 1 FROM affectation WHERE enseignant_id = ? AND classe_id = ? AND matiere_id = ?";
        try (Connection conn = ConnexionBD.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, enseignant.getId());
            ps.setInt(2, classe.getId());
            ps.setInt(3, matiere.getId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Affectation mapperAffectation(ResultSet rs) throws SQLException {
        Classe classe = new Classe(rs.getInt("classe_id"), rs.getString("classe_nom"));
        Matiere matiere = new Matiere(rs.getInt("matiere_id"), rs.getString("matiere_libelle"));
        Enseignant enseignant = null;
        int ensId = rs.getInt("ens_id");
        if (!rs.wasNull()) {
            enseignant = new Enseignant(
                    ensId,
                    rs.getString("ens_nom"),
                    rs.getString("ens_prenom"),
                    rs.getString("ens_login"),
                    rs.getString("ens_hash"),
                    rs.getString("ens_tel")
            );
        }
        return new Affectation(rs.getInt("id"), classe, matiere, enseignant);
    }
}
