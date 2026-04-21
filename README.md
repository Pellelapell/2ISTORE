# iStore - Inventory Management System

iStore Ltd est une entreprise dont l’objectif est d’offrir la meilleure expérience possible à toutes les entreprises qui stockent des marchandises avec interface graphique (Swing) et base de données MySQL. Elle permet aux administrateurs et employés de gérer les magasins, les inventaires et les articles avec contrôle d'accès basé sur les rôles.

---

## 📋 Table des matières

- [Prérequis](#prérequis)
- [Installation](#installation)
- [Configuration](#configuration)
- [Utilisation](#utilisation)
- [Architecture](#architecture)
- [Fonctionnalités](#fonctionnalités)



##  Prérequis

- **Java 19 ou 21** (JDK)
- **Docker** (pour la base de données MySQL)
- **DBeaver** ou tout autre outil d'administration MySQL (optionnel)
- **IDE** : IntelliJ IDEA 

---

##  Installation

### 1. Cloner ou télécharger le projet

```bash
Suivre les étaps 

# Créer et démarrer un conteneur MySQL
docker run --name istore-mysql -e MYSQL_ROOT_PASSWORD=root1234 -e MYSQL_DATABASE=iStore -p 3306:3306 -d mysql:latest

# Vérifier que le conteneur est en cours d'exécution
docker ps

# Connectez-vous à la base de données

#Exécutez le fichier d'initialisation :
SOURCE "chemin/vers/init_database.sql";


# Ajouter le connecteur MySQL au projet
Le fichier mysql-connector-j-8.0.31.jar doit être présent dans le répertoire racine du projet.

IntelliJ IDEA : File → Project Structure → Libraries → Add JAR

# Configuration
#Modifier les identifiants de connexion
#Ouvrez le fichier Projet Java/src/com/iStore/repositories/MainRepository.java et remplacez les identifiants par les vôtres :

public final static String URL = "jdbc:mysql://localhost:3306/iStore";
public final static String DB_USER = "root";          // ← À remplacer
public final static String DB_PASSWD = "root1234";    // ← À remplacer

# Utilisation
#Compiler et lancer l'application
Depuis IntelliJ IDEA
Ouvrir le projet
Build → Rebuild Project
Run → Run 'Main'



Fonctionnalités
Authentification
Login : Email et mot de passe avec hachage SHA-256
Inscription : Création de compte avec validation d'email
Whitelist : Restriction de l'enregistrement aux emails autorisés
 
 
Gestion des rôles
ADMIN : Accès complet (Magasins, Inventaires, Articles, Utilisateurs, Employés)
EMPLOYEE : Gestion du stock et des articles de ses magasins assignés
USER : Consultation en lecture seule




 Gestion des inventaires
Magasins (Stores) : Créer, modifier, supprimer
Inventaires : Lier à un magasin, gérer les noms
Articles (Items) : CRUD complet avec gestion du stock
Ajouter/Éditer/Supprimer
Augmenter/Diminuer le stock
Afficher prix et quantité en euros (€)
 Gestion des utilisateurs
Créer/Consulter/Modifier/Supprimer des utilisateurs
Assigner des employés à des magasins
Gérer la whitelist des emails
 Interface graphique (Swing)
LoginFrame : Écran de connexion
RegisterFrame : Inscription
AdminDashboard : Tableau de bord administrateur
UserDashboard : Tableau de bord utilisateur
StockManagementFrame : Gestion complète du stock
StoreManagementFrame, InventoryManagementFrame, etc.



Architecture
Structure du projet
ProjetJava-grp/
├── Projet Java/src/com/iStore/
│   ├── Main.java                          # Point d'entrée
│   ├── controllers/
│   │   └── UserController.java
│   ├── database/
│   │   ├── init_database.sql             # Schéma de la BD
│   │   └── dtb_test.java
│   ├── models/                            # Classes métier
│   │   ├── User.java
│   │   ├── Store.java
│   │   ├── Inventory.java
│   │   ├── Item.java
│   │   ├── Employee.java
│   │   ├── Whitelist.java
│   │   └── SessionManager.java
│   ├── repositories/                      # Accès aux données (JDBC)
│   │   ├── MainRepository.java
│   │   ├── UserRepository.java
│   │   ├── StoreRepository.java
│   │   ├── InventoryRepository.java
│   │   ├── ItemRepository.java
│   │   ├── EmployeeRepository.java
│   │   └── WhitelistRepository.java
│   ├── services/                          # Logique métier
│   │   ├── UserService.java
│   │   ├── StoreService.java
│   │   ├── InventoryService.java
│   │   └── MenuService.java
│   ├── ui/                                # Interfaces Swing
│   │   ├── LoginFrame.java
│   │   ├── RegisterFrame.java
│   │   ├── AdminDashboard.java
│   │   ├── StockManagementFrame.java
│   │   └── ...
│   ├── utils/
│   │   ├── EmailValidator.java
│   │   └── PasswordUtils.java
│   └── exceptions/
│       └── expt_test.java
└── mysql-connector-j-8.0.31.jar          # Connecteur JDBC

Modèle de données (MVC)
Models : Entités (User, Store, Item, etc.)
Repositories : Couche d'accès aux données (SQL)
Services : Logique métier
UI (Controllers/Views) : Interfaces Swing

