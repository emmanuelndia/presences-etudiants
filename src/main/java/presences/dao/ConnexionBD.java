package presences.dao;

import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestion de la connexion SQLite, de la création des tables et du jeu de données de test.
 */
public final class ConnexionBD {

    public static final String CHEMIN_DEFAUT = "data/presences.db";
    private static String cheminBD = CHEMIN_DEFAUT;

    private ConnexionBD() {
    }

    /**
     * Permet de configurer un autre fichier SQLite (utile pour les tests JUnit isolés).
     */
    public static void setCheminBD(String chemin) {
        if (chemin == null || chemin.isBlank()) {
            throw new IllegalArgumentException("Le chemin de la base de données ne peut pas être vide.");
        }
        cheminBD = chemin;
    }

    public static String getCheminBD() {
        return cheminBD;
    }

    public static void reinitialiserCheminParDefaut() {
        cheminBD = CHEMIN_DEFAUT;
    }

    /**
     * Ouvre une nouvelle connexion SQLite avec les clés étrangères activées.
     */
    public static Connection getConnexion() throws SQLException {
        preparerDossierParent();
        Connection conn = DriverManager.getConnection("jdbc:sqlite:" + cheminBD);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    private static void preparerDossierParent() throws SQLException {
        Path parent = Path.of(cheminBD).toAbsolutePath().getParent();
        if (parent != null && !Files.exists(parent)) {
            try {
                Files.createDirectories(parent);
            } catch (IOException e) {
                throw new SQLException("Impossible de créer le dossier de données : " + parent, e);
            }
        }
    }

    /**
     * Initialise la base au démarrage : crée les tables et insère les données de test si elle est vide.
     */
    public static void initialiser() {
        creerTables();
        insererDonneesDeTest();
    }

    /**
     * Crée les sept tables de la spécification si elles n'existent pas encore.
     */
    public static void creerTables() {
        String[] requetes = {
            """
            CREATE TABLE IF NOT EXISTS utilisateur (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT NOT NULL,
                prenom TEXT NOT NULL,
                login TEXT NOT NULL UNIQUE,
                mot_de_passe_hash TEXT NOT NULL,
                role TEXT NOT NULL CHECK (role IN ('ADMIN', 'ENSEIGNANT')),
                telephone TEXT
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS classe (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT NOT NULL UNIQUE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS etudiant (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                matricule TEXT NOT NULL UNIQUE,
                nom TEXT NOT NULL,
                prenom TEXT NOT NULL,
                classe_id INTEGER NOT NULL REFERENCES classe(id)
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS matiere (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                libelle TEXT NOT NULL UNIQUE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS affectation (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                classe_id INTEGER NOT NULL REFERENCES classe(id),
                matiere_id INTEGER NOT NULL REFERENCES matiere(id),
                enseignant_id INTEGER REFERENCES utilisateur(id),
                UNIQUE (classe_id, matiere_id)
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS fiche_appel (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                date_heure TEXT NOT NULL,
                enseignant_id INTEGER NOT NULL,
                nom_enseignant TEXT NOT NULL,
                nom_classe TEXT NOT NULL,
                libelle_matiere TEXT NOT NULL
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS ligne_presence (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                fiche_id INTEGER NOT NULL REFERENCES fiche_appel(id),
                matricule TEXT NOT NULL,
                nom TEXT NOT NULL,
                prenom TEXT NOT NULL,
                statut TEXT NOT NULL CHECK (statut IN ('PRESENT', 'ABSENT'))
            )
            """
        };

        try (Connection conn = getConnexion();
             Statement stmt = conn.createStatement()) {
            for (String sql : requetes) {
                stmt.execute(sql);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur lors de la création des tables SQLite.", e);
        }
    }

    /**
     * Insère le jeu de données de test uniquement si la table utilisateur est vide.
     */
    public static void insererDonneesDeTest() {
        try (Connection conn = getConnexion()) {
            if (!tableEstVide(conn, "utilisateur")) {
                return;
            }

            conn.setAutoCommit(false);
            try {
                // 1. Utilisateurs (1 administrateur + 3 enseignants)
                insererUtilisateur(conn, "KOUAME", "Emmanuel", "admin", "admin123", "ADMIN", null);
                int ens1Id = insererUtilisateur(conn, "KONAN", "Jean", "ens1", "1234", "ENSEIGNANT", "0701020304");
                int ens2Id = insererUtilisateur(conn, "DIALLO", "Aminata", "ens2", "1234", "ENSEIGNANT", "0705060708");
                int ens3Id = insererUtilisateur(conn, "YAO", "Franck", "ens3", "1234", "ENSEIGNANT", "0709101112");

                // 2. Classes
                int l3Id = insererClasse(conn, "L3 DASI");
                int l2Id = insererClasse(conn, "L2 DASI");

                // 3. Matières (6 matières)
                int javaId = insererMatiere(conn, "Java");
                int umlId = insererMatiere(conn, "UML");
                int bdId = insererMatiere(conn, "Base de données");
                int reseauxId = insererMatiere(conn, "Réseaux");
                int algoId = insererMatiere(conn, "Algorithmique");
                int anglaisId = insererMatiere(conn, "Anglais");

                // 4. Étudiants (10 dans chaque classe)
                String[][] etudiantsL3 = {
                    {"L3-2026-001", "N'DIA", "Emmanuel"},
                    {"L3-2026-002", "KOFFI", "Mariam"},
                    {"L3-2026-003", "TRAORE", "Ibrahim"},
                    {"L3-2026-004", "OUATTARA", "Chantal"},
                    {"L3-2026-005", "BAMBA", "Salif"},
                    {"L3-2026-006", "GUEI", "Sandrine"},
                    {"L3-2026-007", "COULIBALY", "Moussa"},
                    {"L3-2026-008", "AKE", "Josiane"},
                    {"L3-2026-009", "SANGARE", "Yacouba"},
                    {"L3-2026-010", "TANO", "Nadège"}
                };
                for (String[] e : etudiantsL3) {
                    insererEtudiant(conn, e[0], e[1], e[2], l3Id);
                }

                String[][] etudiantsL2 = {
                    {"L2-2026-001", "KOUADIO", "Arnaud"},
                    {"L2-2026-002", "DOUMBIA", "Fatoumata"},
                    {"L2-2026-003", "ZADI", "Patrice"},
                    {"L2-2026-004", "SORO", "Aïcha"},
                    {"L2-2026-005", "M'BA", "Christian"},
                    {"L2-2026-006", "FOFANA", "Rokia"},
                    {"L2-2026-007", "ASSI", "Landry"},
                    {"L2-2026-008", "DIABATE", "Kady"},
                    {"L2-2026-009", "KACOU", "Benoît"},
                    {"L2-2026-010", "TOURE", "Mireille"}
                };
                for (String[] e : etudiantsL2) {
                    insererEtudiant(conn, e[0], e[1], e[2], l2Id);
                }

                // 5. Affectations (4 matières par classe, chaque enseignant a au moins 2 couples)
                insererAffectation(conn, l3Id, javaId, ens1Id);
                insererAffectation(conn, l3Id, umlId, ens2Id);
                insererAffectation(conn, l3Id, bdId, ens2Id);
                insererAffectation(conn, l3Id, reseauxId, ens3Id);

                insererAffectation(conn, l2Id, algoId, ens1Id);
                insererAffectation(conn, l2Id, javaId, ens1Id);
                insererAffectation(conn, l2Id, bdId, ens2Id);
                insererAffectation(conn, l2Id, anglaisId, ens3Id);

                // 6. Fiches d'exemple (3 fiches avec lignes recopiées)
                insererFicheExemple(
                        conn,
                        "2026-12-10T08:30:00",
                        ens1Id,
                        "KONAN Jean",
                        "L3 DASI",
                        "Java",
                        etudiantsL3,
                        List.of(0, 1, 2, 3, 4, 6, 7, 9)
                );
                insererFicheExemple(
                        conn,
                        "2026-12-11T10:15:00",
                        ens2Id,
                        "DIALLO Aminata",
                        "L3 DASI",
                        "UML",
                        etudiantsL3,
                        List.of(0, 1, 3, 4, 5, 6, 7, 8, 9)
                );
                insererFicheExemple(
                        conn,
                        "2026-12-12T14:00:00",
                        ens1Id,
                        "KONAN Jean",
                        "L2 DASI",
                        "Algorithmique",
                        etudiantsL2,
                        List.of(0, 2, 3, 5, 6, 8, 9)
                );

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur lors de l'insertion des données de test.", e);
        }
    }

    private static boolean tableEstVide(Connection conn, String table) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    private static int insererUtilisateur(Connection conn, String nom, String prenom, String login,
                                          String motDePasse, String role, String telephone) throws SQLException {
        String sql = "INSERT INTO utilisateur (nom, prenom, login, mot_de_passe_hash, role, telephone) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nom);
            ps.setString(2, prenom);
            ps.setString(3, login);
            ps.setString(4, BCrypt.hashpw(motDePasse, BCrypt.gensalt()));
            ps.setString(5, role);
            ps.setString(6, telephone);
            ps.executeUpdate();
            return lireIdGenere(ps);
        }
    }

    private static int insererClasse(Connection conn, String nom) throws SQLException {
        String sql = "INSERT INTO classe (nom) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nom);
            ps.executeUpdate();
            return lireIdGenere(ps);
        }
    }

    private static int insererMatiere(Connection conn, String libelle) throws SQLException {
        String sql = "INSERT INTO matiere (libelle) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, libelle);
            ps.executeUpdate();
            return lireIdGenere(ps);
        }
    }

    private static void insererEtudiant(Connection conn, String matricule, String nom, String prenom,
                                        int classeId) throws SQLException {
        String sql = "INSERT INTO etudiant (matricule, nom, prenom, classe_id) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, matricule);
            ps.setString(2, nom);
            ps.setString(3, prenom);
            ps.setInt(4, classeId);
            ps.executeUpdate();
        }
    }

    private static void insererAffectation(Connection conn, int classeId, int matiereId,
                                           int enseignantId) throws SQLException {
        String sql = "INSERT INTO affectation (classe_id, matiere_id, enseignant_id) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classeId);
            ps.setInt(2, matiereId);
            ps.setInt(3, enseignantId);
            ps.executeUpdate();
        }
    }

    private static void insererFicheExemple(Connection conn, String dateHeure, int enseignantId,
                                            String nomEnseignant, String nomClasse, String libelleMatiere,
                                            String[][] etudiants, List<Integer> indicesPresents) throws SQLException {
        String sqlFiche = "INSERT INTO fiche_appel (date_heure, enseignant_id, nom_enseignant, nom_classe, libelle_matiere) VALUES (?, ?, ?, ?, ?)";
        int ficheId;
        try (PreparedStatement ps = conn.prepareStatement(sqlFiche, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, dateHeure);
            ps.setInt(2, enseignantId);
            ps.setString(3, nomEnseignant);
            ps.setString(4, nomClasse);
            ps.setString(5, libelleMatiere);
            ps.executeUpdate();
            ficheId = lireIdGenere(ps);
        }

        List<Integer> presents = new ArrayList<>(indicesPresents);
        String sqlLigne = "INSERT INTO ligne_presence (fiche_id, matricule, nom, prenom, statut) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlLigne)) {
            for (int i = 0; i < etudiants.length; i++) {
                ps.setInt(1, ficheId);
                ps.setString(2, etudiants[i][0]);
                ps.setString(3, etudiants[i][1]);
                ps.setString(4, etudiants[i][2]);
                ps.setString(5, presents.contains(i) ? "PRESENT" : "ABSENT");
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static int lireIdGenere(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        throw new SQLException("Aucun identifiant généré lors de l'insertion.");
    }
}
