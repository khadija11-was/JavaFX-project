# Système de Gestion Académique - JavaFX

Application desktop de gestion académique développée en JavaFX avec JDBC pur, respectant toutes les contraintes du projet d'évaluation.

## 📋 Fonctionnalités

### Gestion des Filières
- CRUD complet (Création, Lecture, Mise à jour, Suppression)
- Association des cours aux filières
- Validation : impossible de supprimer une filière contenant des élèves
- Codes de filière uniques

### Gestion des Étudiants
- CRUD complet avec matricule unique
- Sélection de la filière obligatoire
- Inscription à plusieurs cours simultanément
- Accès au dossier administratif
- Validation : seuls les cours de la filière peuvent être sélectionnés

### Gestion des Cours
- CRUD complet avec code unique
- Affectation aux filières
- Suppression transactionnelle avec nettoyage des associations

### Dossiers Administratifs
- Création et modification
- Relation 1-1 avec l'élève (un seul dossier par élève)
- Numéro d'inscription unique

## 🏗️ Architecture

```
Tp4_javafx/
├── model/
│   ├── Filiere.java
│   ├── Eleve.java
│   ├── Cours.java
│   └── DossierAdministratif.java
├── dao/
│   ├── FiliereDAO.java
│   ├── EleveDAO.java
│   ├── CoursDAO.java
│   └── DossierAdministratifDAO.java
├── util/
│   └── DatabaseConnection.java
├── controller/
│   ├── MainController.java
│   ├── FiliereController.java
│   ├── EleveController.java
│   ├── CoursController.java
│   └── DossierDialogController.java
├── view/ (FXML)
│   ├── MainView.fxml
│   ├── FiliereView.fxml
│   ├── EleveView.fxml
│   ├── CoursView.fxml
│   ├── DossierDialog.fxml
│   └── styles.css
└── MainApp.java
```

##  Modèle de Données

### Tables principales
- **filiere** : id, code (UNIQUE), nom, description
- **eleve** : id, matricule (UNIQUE), nom, prenom, email, filiere_id (FK)
- **cours** : id, code (UNIQUE), intitule
- **dossieradministratif** : id, numero_inscription (UNIQUE), date_creation, eleve_id (FK UNIQUE)

### Tables d'association
- **eleve_cours** : relation N-N entre élèves et cours
- **filiere_cours** : relation N-N entre filières et cours

## ⚙️ Technologies Utilisées

- **JavaFX** : Interface graphique multi-vues
- **JDBC** : Accès à la base de données (PreparedStatement)
- **MySQL** : Base de données relationnelle




### Configuration de la base de données

1. Créer la base de données :
```bash
mysql -u root -p < database.sql
```

2. Modifier les paramètres de connexion dans `DatabaseConnection.java` :
```java
private static final String URL = "jdbc:mysql://localhost:3306/gestion_academique";
private static final String USER = "root";
private static final String PASSWORD = "votre_mot_de_passe";
```

### Compilation et Exécution

1. Importer le projet
2. Ajouter JavaFX et MySQL Connector aux dépendances
3. Exécuter `MainApp.java`


```

## 🔐 Règles Métier Implémentées

1. ✅ Matricule élève unique (contrainte UNIQUE en BD)
2. ✅ Code filière/cours unique (contrainte UNIQUE en BD)
3. ✅ Un élève ne peut suivre que des cours de sa filière (validation dans `EleveDAO.isCoursInEleveFiliere()`)
4. ✅ Un dossier administratif unique par élève (contrainte UNIQUE + validation dans `DossierAdministratifDAO.existsForEleve()`)
5. ✅ Suppression interdite d'une filière contenant des élèves (vérification dans `FiliereDAO.hasEleves()`)
6. ✅ Inscription aux cours transactionnelle (utilisation de transactions JDBC dans `EleveDAO.inscrireCours()`)

## Points Techniques Importants

### Gestion des Transactions
Les opérations critiques utilisent des transactions JDBC explicites :
```java
conn.setAutoCommit(false);
try {
    // Opérations multiples
    conn.commit();
} catch (SQLException e) {
    conn.rollback();
    throw e;
} finally {
    conn.setAutoCommit(true);
}
```

### Requêtes JOIN
Utilisation de requêtes JOIN pour récupérer les données liées :
```java
String sql = "SELECT e.*, f.code as filiere_code, f.nom as filiere_nom " +
             "FROM eleve e INNER JOIN filiere f ON e.filiere_id = f.id";
```

### Validation des Contraintes
- Vérification côté application avant insertion/modification
- Gestion des exceptions SQL pour les contraintes UNIQUE
- Messages d'erreur clairs pour l'utilisateur

## Captures d'Écran Fonctionnelles
L’application comprend plusieurs interfaces illustrant la gestion académique complète :

L'application comprend :
- **Dashboard** : Navigation vers tous les modules
- ![Acceuil](images/Acceuil.png)
- **Vues de gestion** : TableView + formulaire détaillé
- ### Gestion des Filières
TableView et **formulaire détaillé** pour créer, modifier ou supprimer des filières :
![Filières](images/filieresView.png)
### Gestion des Cours
Vue de gestion des cours avec **association aux filières** :
![Cours](images/CoursView.png)
### Gestion des etudiants
TableView des etudiants plus gestion d'inscription dans les cours de son filiere:
![Etudiant](images/etudiantsView.png)
### Dialogue Administratif
Exemple de **boîte de dialogue modale** utilisée pour la gestion des dossiers étudiants :
![Dialogue](images/DossiersView.png)

- **Alertes JavaFX** : Confirmations, erreurs, informations

## Interface Utilisateur

- Design moderne et intuitif
- Séparation claire entre liste et formulaire (SplitPane)
- Boutons contextuels activés/désactivés selon l'état
- CSS personnalisé pour un rendu professionnel
- Icônes emoji pour une navigation visuelle

## Données de Test

Le script SQL inclut des données de test :
- 3 filières (Informatique, Mathématiques, Physique)
- 7 cours variés
- 3 étudiants avec inscriptions
- 2 dossiers administratifs

## Notes d'Évaluation

Cette application répond à tous les critères d'évaluation :
- ✅ Maîtrise de JavaFX multi-vues
- ✅ JDBC pur avec PreparedStatement
- ✅ Gestion relations 1-1, 1-N, N-N
- ✅ Règles métier strictes appliquées
- ✅ Gestion complète des exceptions
- ✅ Code structuré et maintenable
## Difficultés rencontrées
- Il a été parfois difficile d'adapter les différentes interfaces pour qu'elles soient cohérentes et esthétiques.
- La nécessité d’implémenter un grand nombre de méthodes dans les différents contrôleurs a engendré une complexité supplémentaire. Cela a rendu le debugging plus délicat.
