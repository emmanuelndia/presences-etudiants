# Application de gestion des présences des étudiants

Projet final **UML et Java** — Licence 3 DASI (Année académique 2026-2027).

Application de bureau monoposte développée en **Java (Swing)** avec persistance locale **SQLite**, hachage des mots de passe **BCrypt**, export **PDF (OpenPDF)** et **Excel `.xlsx` (Apache POI)**.

---

## Prérequis

- **Java 21+** (JDK)
- **Apache Maven 3.9+** (pour recompiler et générer le JAR)

---

## Compilation et tests

```powershell
# Exécuter les tests unitaires JUnit 5
mvn test

# Compiler et générer le JAR exécutable
mvn clean package
```

Le JAR exécutable est produit dans `target/presences-etudiants-1.0.0.jar`.

---

## Lancement

```powershell
java -jar target/presences-etudiants-1.0.0.jar
```

Au premier lancement, le dossier `data/` et la base SQLite `data/presences.db` sont créés et pré-remplis automatiquement avec le jeu de données de test.

---

## Comptes de test

| Profil | Login | Mot de passe |
|---|---|---|
| Administrateur | `admin` | `admin123` |
| Enseignant | `ens1` | `1234` |
| Enseignant | `ens2` | `1234` |
| Enseignant | `ens3` | `1234` |

---

## Architecture du projet

```text
presences-etudiants/
├── pom.xml
├── data/                        # Base SQLite locale (presences.db)
├── src/main/java/presences/
│   ├── Main.java                # Point d'entrée
│   ├── modele/                  # Classes métier
│   ├── dao/                     # Accès SQLite (JDBC + PreparedStatement)
│   ├── service/                 # Règles de gestion
│   ├── export/                  # Export PDF (OpenPDF) et Excel (Apache POI)
│   └── ui/                      # Écrans Swing (FlatLaf)
└── src/test/java/presences/
    └── service/                 # Tests JUnit 5
```

---

## Règles métier clés

- Les fiches d'appel validées et leurs lignes **recopient** le nom de l'enseignant, de la classe, de la matière ainsi que le matricule, nom et prénom de chaque étudiant : toute modification ultérieure des référentiels n'altère jamais une ancienne fiche.
- Une fiche validée est consultable en **lecture seule** (aucune modification ni suppression).
- Un couple `(classe, matière)` possède un **unique** enseignant.
- Un enseignant n'accède qu'aux classes/matières qui lui sont attribuées et ne voit que son propre historique.
