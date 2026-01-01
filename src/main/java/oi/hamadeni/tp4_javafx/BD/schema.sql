-- Création de la base de données
CREATE DATABASE IF NOT EXISTS gestion_academique CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gestion_academique;

-- Table Filiere
CREATE TABLE IF NOT EXISTS filiere (
                                       id INT AUTO_INCREMENT PRIMARY KEY,
                                       code VARCHAR(50) NOT NULL UNIQUE,
    nom VARCHAR(100) NOT NULL,
    description TEXT,
    INDEX idx_code (code)
    ) ENGINE=InnoDB;

-- Table Cours
CREATE TABLE IF NOT EXISTS cours (
                                     id INT AUTO_INCREMENT PRIMARY KEY,
                                     code VARCHAR(50) NOT NULL UNIQUE,
    intitule VARCHAR(200) NOT NULL,
    INDEX idx_code (code)
    ) ENGINE=InnoDB;

-- Table Eleve
CREATE TABLE IF NOT EXISTS eleve (
                                     id INT AUTO_INCREMENT PRIMARY KEY,
                                     matricule VARCHAR(50) NOT NULL UNIQUE,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    filiere_id INT NOT NULL,
    FOREIGN KEY (filiere_id) REFERENCES filiere(id) ON DELETE RESTRICT,
    INDEX idx_matricule (matricule),
    INDEX idx_filiere (filiere_id)
    ) ENGINE=InnoDB;

-- Table DossierAdministratif
CREATE TABLE IF NOT EXISTS dossieradministratif (
                                                    id INT AUTO_INCREMENT PRIMARY KEY,
                                                    numero_inscription VARCHAR(50) NOT NULL UNIQUE,
    date_creation DATE NOT NULL,
    eleve_id INT NOT NULL UNIQUE,
    FOREIGN KEY (eleve_id) REFERENCES eleve(id) ON DELETE CASCADE,
    INDEX idx_numero (numero_inscription),
    INDEX idx_eleve (eleve_id)
    ) ENGINE=InnoDB;

-- Table d'association eleve_cours (N-N)
CREATE TABLE IF NOT EXISTS eleve_cours (
                                           eleve_id INT NOT NULL,
                                           cours_id INT NOT NULL,
                                           PRIMARY KEY (eleve_id, cours_id),
    FOREIGN KEY (eleve_id) REFERENCES eleve(id) ON DELETE CASCADE,
    FOREIGN KEY (cours_id) REFERENCES cours(id) ON DELETE CASCADE,
    INDEX idx_eleve (eleve_id),
    INDEX idx_cours (cours_id)
    ) ENGINE=InnoDB;

-- Table d'association filiere_cours (N-N)
CREATE TABLE IF NOT EXISTS filiere_cours (
                                             filiere_id INT NOT NULL,
                                             cours_id INT NOT NULL,
                                             PRIMARY KEY (filiere_id, cours_id),
    FOREIGN KEY (filiere_id) REFERENCES filiere(id) ON DELETE CASCADE,
    FOREIGN KEY (cours_id) REFERENCES cours(id) ON DELETE CASCADE,
    INDEX idx_filiere (filiere_id),
    INDEX idx_cours (cours_id)
    ) ENGINE=InnoDB;

-- Insertion de données de test
INSERT INTO filiere (code, nom, description) VALUES
                                                 ('INFO', 'Informatique', 'Filière des sciences informatiques et développement'),
                                                 ('MATH', 'Mathématiques', 'Filière des mathématiques appliquées'),
                                                 ('PHY', 'Physique', 'Filière de physique et sciences physiques');

INSERT INTO cours (code, intitule) VALUES
                                       ('ALG101', 'Algorithmique et structures de données'),
                                       ('BDD201', 'Bases de données relationnelles'),
                                       ('WEB301', 'Développement Web avancé'),
                                       ('MATH101', 'Analyse mathématique'),
                                       ('MATH201', 'Algèbre linéaire'),
                                       ('PHY101', 'Mécanique classique'),
                                       ('PHY201', 'Électromagnétisme');

-- Association cours-filières
INSERT INTO filiere_cours (filiere_id, cours_id) VALUES
                                                     (1, 1), (1, 2), (1, 3), -- Informatique
                                                     (2, 4), (2, 5), -- Mathématiques
                                                     (3, 6), (3, 7); -- Physique

-- Insertion d'étudiants de test
INSERT INTO eleve (matricule, nom, prenom, email, filiere_id) VALUES
                                                                  ('2024001', 'ALAMI', 'Mohammed', 'mohammed.alami@example.com', 1),
                                                                  ('2024002', 'BENALI', 'Fatima', 'fatima.benali@example.com', 1),
                                                                  ('2024003', 'IDRISSI', 'Ahmed', 'ahmed.idrissi@example.com', 2);

-- Inscription de cours pour les étudiants
INSERT INTO eleve_cours (eleve_id, cours_id) VALUES
                                                 (1, 1), (1, 2), -- Mohammed suit ALG101 et BDD201
                                                 (2, 1), (2, 3), -- Fatima suit ALG101 et WEB301
                                                 (3, 4), (3, 5); -- Ahmed suit MATH101 et MATH201

-- Création de dossiers administratifs
INSERT INTO dossieradministratif (numero_inscription, date_creation, eleve_id) VALUES
                                                                                   ('INS2024001', '2024-09-01', 1),
                                                                                   ('INS2024002', '2024-09-01', 2);