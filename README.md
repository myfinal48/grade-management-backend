# Grade Management Backend

## 👥 Membres du groupe

- Hassan Mahamat DOGO
- Belvinard POUADJEU
- Loïc Luc KENMOE MBEUKEM
- Jean Vincent YOUMSSI TOGUEM
- Jake Melvin TIOKOU

## 🚀 Lancement du projet

### Prérequis
- Java 17 ou supérieur
- Maven 3.8 ou supérieur
- Base de données PostgreSQL
- Compte SMTP pour les envois d'emails (optionnel)

### Installation

1. **Cloner le dépôt**
   ```bash
   git clone https://github.com/votre-utilisateur/grade-management-backend.git
   cd grade-management-backend
   ```

2. **Configurer l'application**
   - Copier le fichier `env.template` vers `.env`
   - Remplir les variables d'environnement selon votre configuration


3. **Construire et démarrer l'application**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

4. **Accéder à l'API**
   - L'API sera disponible sur `http://localhost:8888`
   - Documentation Swagger: `http://localhost:8888/swagger-ui.html`

### Démarrage rapide avec Docker

```bash
docker-compose -f docker-compose.yml -f docker-compose.dev.yml up --build
```

---

# Documentation Fonctionnelle - Grade Management Backend

## 🎯 Objectif
Le système Grade Management Backend est une plateforme de gestion académique destinée aux établissements d'enseignement supérieur. Il permet la gestion complète du parcours étudiant : inscription, gestion des cours, attribution des notes, génération de relevés de notes et communication automatisée avec les étudiants.

## 🏗️ Principes fonctionnels clés

### Workflow de gestion académique
Le système suit un flux logique de gestion académique :
1. **Configuration institutionnelle** : Création des filières, niveaux et semestres
2. **Gestion des utilisateurs** : Inscription des étudiants, enseignants et administrateurs
3. **Organisation pédagogique** : Création des cours et affectation aux enseignants
4. **Évaluation** : Saisie des notes par les enseignants
5. **Communication** : Notification automatique des étudiants
6. **Reporting** : Génération de relevés de notes et exports

### Validation flow (Flux de validation)
- **Validation hiérarchique** : Les administrateurs supervisent les enseignants qui évaluent les étudiants
- **Validation des données** : Contrôle de cohérence des informations saisies
- **Validation temporelle** : Respect des périodes académiques (semestres, années)

### Validation step (Étapes de validation)
1. **Authentification** : Vérification de l'identité utilisateur
2. **Autorisation** : Contrôle des permissions selon le rôle
3. **Validation métier** : Vérification des règles académiques
4. **Notification** : Information automatique des parties prenantes

### Validator group (Groupes de validateurs)
- **Administrateurs** : Validation complète de toutes les opérations
- **Enseignants** : Validation des notes et gestion de leurs cours
- **Étudiants** : Consultation de leurs données personnelles

### Hiérarchie des permissions
- **ADMIN** > **TEACHER** > **STUDENT**
- Un niveau supérieur peut effectuer les actions des niveaux inférieurs
- Séparation des responsabilités selon le principe du moindre privilège

### Restrictions fonctionnelles
- Un enseignant ne peut pas modifier les notes d'un autre enseignant
- Un étudiant ne peut consulter que ses propres données
- Les notes ne peuvent être supprimées que par les administrateurs
- Une seule note par étudiant par cours

## 📊 Modèle fonctionnel

### Entités métier principales

#### 🏫 Gestion institutionnelle
**Filières (Major)**
- Définition des programmes d'études (Informatique, Mathématiques, etc.)
- Description détaillée du programme
- Gestion des niveaux associés

**Niveaux (Level)**
- Organisation par années d'études (L1, L2, L3, M1, M2)
- Rattachement à une filière
- Structuration des parcours académiques

**Semestres (Semester)**
- Périodes académiques avec dates de début/fin
- Année universitaire au format YYYY/YYYY
- Rattachement à un niveau d'études

#### 👥 Gestion des utilisateurs
**Administrateurs**
- Gestion complète du système
- Création et modification des utilisateurs
- Supervision des activités académiques

**Enseignants**
- Gestion de leurs cours assignés
- Saisie et modification des notes
- Consultation des statistiques de leurs étudiants

**Étudiants**
- Consultation de leurs notes et relevés
- Réception de notifications automatiques
- Accès à leur historique académique

#### 📚 Gestion pédagogique
**Cours (Course)**
- Définition des matières enseignées
- Code unique d'identification
- Nombre de crédits ECTS
- Affectation à un enseignant et un semestre

**Notes (Grade)**
- Évaluation numérique des étudiants
- Traçabilité des créations/modifications
- Unicité par couple étudiant/cours
- Notification automatique

#### 📋 Gestion documentaire
**Relevés de notes (Transcript)**
- Génération automatique par semestre
- Calcul de moyenne générale pondérée
- Export PDF avec logo institutionnel
- Envoi automatique par email

**Historique des emails**
- Traçabilité de toutes les communications
- Statut de livraison des messages
- Gestion des erreurs d'envoi

## 💻 Interfaces utilisateur fonctionnelles

### 🔐 Module d'authentification
**Inscription**
- Création de compte avec validation email
- Affectation automatique du rôle
- Génération de mot de passe sécurisé

**Connexion**
- Authentification par email/mot de passe
- Génération de token JWT
- Session sécurisée avec expiration

### 👨‍💼 Interface Administrateur
**Tableau de bord**
- Vue d'ensemble des statistiques institutionnelles
- Indicateurs de performance académique
- Alertes et notifications système

**Gestion des utilisateurs**
- Liste complète avec filtrage par rôle
- Création/modification/suppression d'utilisateurs
- Réinitialisation de mots de passe
- Envoi d'emails de bienvenue automatique

**Configuration institutionnelle**
- Gestion des filières et programmes
- Organisation des niveaux d'études
- Planification des semestres académiques
- Configuration des informations universitaires

### 👨‍🏫 Interface Enseignant
**Gestion des cours**
- Vue de leurs cours assignés
- Modification des informations de cours
- Consultation de la liste des étudiants inscrits

**Saisie des notes**
- Interface de saisie par cours
- Validation des notes (format numérique)
- Modification des notes existantes
- Historique des modifications

**Suivi pédagogique**
- Statistiques de réussite par cours
- Identification des étudiants en difficulté
- Export des listes d'étudiants

### 👨‍🎓 Interface Étudiant
**Consultation des notes**
- Vue de toutes leurs notes par semestre
- Calcul automatique des moyennes
- Évolution des performances

**Relevés de notes**
- Génération de relevés officiels
- Téléchargement en format PDF
- Demande d'envoi par email

**Profil personnel**
- Consultation des informations personnelles
- Historique académique complet

## 🧾 Règles de décision métier

### Règles de notation
- **Échelle de notation** : 0 à 20 (configurable)
- **Note minimale de validation** : 10/20
- **Calcul de moyenne** : Pondération par les crédits ECTS
- **Arrondi** : Au centième près

### Règles de validation académique
- **Unicité des notes** : Une seule note par étudiant par cours
- **Période de saisie** : Respect des calendriers académiques
- **Modification des notes** : Traçabilité obligatoire
- **Validation hiérarchique** : Contrôle par les administrateurs

### Règles de communication
- **Notification automatique** : Email lors de création/modification de note
- **Langue de communication** : Français (configurable)
- **Délai de notification** : Immédiat
- **Historique** : Conservation de tous les emails envoyés

### Règles de génération de documents
- **Format PDF** : Standard pour les relevés officiels
- **Logo institutionnel** : Intégration automatique
- **Signature numérique** : Horodatage des documents
- **Archivage** : Stockage sécurisé dans MinIO

## 🔑 Permissions et droits d'accès

### Matrice des permissions

| Fonctionnalité | ADMIN | TEACHER | STUDENT |
|----------------|-------|---------|---------|
| Gestion utilisateurs | ✅ | ❌ | ❌ |
| Configuration système | ✅ | ❌ | ❌ |
| Création cours | ✅ | ✅* | ❌ |
| Saisie notes | ✅ | ✅* | ❌ |
| Consultation notes | ✅ | ✅* | ✅* |
| Export données | ✅ | ✅* | ✅* |
| Envoi emails | ✅ | ✅ | ❌ |

*Restrictions : 
- TEACHER : Uniquement leurs cours/étudiants
- STUDENT : Uniquement leurs propres données

### Contrôles d'accès spécifiques
- **Séparation des données** : Isolation par utilisateur/rôle
- **Audit trail** : Traçabilité de toutes les actions
- **Session management** : Expiration automatique des sessions
- **Rate limiting** : Protection contre les abus

## 📌 User Stories (Cas d'usage)

### 👨‍💼 En tant qu'Administrateur

**US001 - Gestion des filières**
```
En tant qu'administrateur,
Je veux créer et gérer les filières d'études,
Afin d'organiser l'offre pédagogique de l'établissement.

Critères d'acceptation :
- Créer une filière avec nom et description
- Modifier les informations d'une filière
- Supprimer une filière (si aucun niveau associé)
- Lister toutes les filières avec leurs niveaux
```

**US002 - Gestion des utilisateurs**
```
En tant qu'administrateur,
Je veux gérer les comptes utilisateurs,
Afin de contrôler l'accès au système.

Critères d'acceptation :
- Créer un utilisateur avec rôle spécifique
- Modifier les informations utilisateur
- Désactiver/supprimer un compte
- Réinitialiser un mot de passe
- Envoyer email de bienvenue automatique
```

### 👨‍🏫 En tant qu'Enseignant

**US003 - Saisie des notes**
```
En tant qu'enseignant,
Je veux saisir les notes de mes étudiants,
Afin d'évaluer leurs performances académiques.

Critères d'acceptation :
- Saisir une note pour un étudiant dans mon cours
- Modifier une note existante
- Voir l'historique des modifications
- Notification automatique de l'étudiant
- Validation du format de note (0-20)
```

**US004 - Suivi pédagogique**
```
En tant qu'enseignant,
Je veux consulter les statistiques de mes cours,
Afin d'adapter ma pédagogie.

Critères d'acceptation :
- Voir la moyenne de classe par cours
- Identifier les étudiants en difficulté
- Exporter la liste des notes en Excel
- Consulter l'évolution des performances
```

### 👨‍🎓 En tant qu'Étudiant

**US005 - Consultation des notes**
```
En tant qu'étudiant,
Je veux consulter mes notes,
Afin de suivre ma progression académique.

Critères d'acceptation :
- Voir toutes mes notes par semestre
- Calculer ma moyenne générale
- Consulter l'historique de mes notes
- Recevoir des notifications de nouvelles notes
```

**US006 - Génération de relevé**
```
En tant qu'étudiant,
Je veux générer mon relevé de notes,
Afin d'obtenir un document officiel.

Critères d'acceptation :
- Générer un relevé PDF par semestre
- Télécharger le document
- Recevoir le relevé par email
- Document avec logo et informations officielles
```

### 🔄 Cas d'usage transversaux

**US007 - Notification automatique**
```
En tant qu'utilisateur du système,
Je veux être notifié des événements importants,
Afin de rester informé en temps réel.

Critères d'acceptation :
- Email automatique lors de création/modification de note
- Notification de génération de relevé
- Historique des notifications envoyées
- Gestion des erreurs d'envoi
```

**US008 - Export de données**
```
En tant qu'utilisateur autorisé,
Je veux exporter les données en différents formats,
Afin de les utiliser dans d'autres outils.

Critères d'acceptation :
- Export Excel des notes par cours/semestre
- Export PDF des relevés de notes
- Respect des permissions d'accès
- Qualité et formatage des documents
```

## 🚀 Fonctionnalités avancées

### 📊 Tableau de bord et analytics
- **Indicateurs de performance** : Taux de réussite, moyennes par filière
- **Graphiques d'évolution** : Progression des étudiants dans le temps
- **Alertes automatiques** : Détection d'étudiants en difficulté
- **Rapports personnalisés** : Export de statistiques sur mesure

### 📧 Système de communication
- **Templates d'emails** : Messages personnalisés par type d'événement
- **Notifications push** : Intégration WebSocket pour temps réel
- **Historique complet** : Traçabilité de toutes les communications
- **Gestion des erreurs** : Retry automatique et alertes d'échec

### 🔒 Sécurité et audit
- **Audit trail** : Journalisation de toutes les actions utilisateur
- **Chiffrement des données** : Protection des informations sensibles
- **Sauvegarde automatique** : Protection contre la perte de données
- **Conformité RGPD** : Respect de la réglementation sur les données

### 🌐 Intégration et extensibilité
- **API REST complète** : Intégration avec d'autres systèmes
- **Webhooks** : Notifications vers systèmes externes
- **Import/Export** : Compatibilité avec formats standards
- **Multilingue** : Support de plusieurs langues (préparé)

## 📈 Évolutions futures

### Version 0.2.0 (Q2 2025)
- Interface web responsive
- Application mobile étudiante
- Système de messagerie interne
- Gestion des absences

### Version 0.3.0 (Q3 2025)
- Module de planification des cours
- Système d'évaluation par compétences
- Intégration avec systèmes externes (ENT)
- Analytics avancées avec IA

### Version 1.0.0 (Q4 2025)
- Certification et conformité
- Déploiement multi-tenant
- API publique documentée
- Support technique complet

## 🎯 Indicateurs de succès

### Métriques fonctionnelles
- **Taux d'adoption** : 95% des enseignants utilisent le système
- **Satisfaction utilisateur** : Score NPS > 8/10
- **Réduction du temps de saisie** : -50% vs processus manuel
- **Fiabilité des données** : 99.9% de cohérence

### Métriques techniques
- **Disponibilité** : 99.5% uptime
- **Performance** : Temps de réponse < 2s
- **Sécurité** : 0 incident de sécurité majeur
- **Évolutivité** : Support de 10,000+ utilisateurs



# Documentation Technique - Grade Management Backend

## 🎯 Objectif
Le système Grade Management Backend est une API REST destinée à la gestion des notes académiques dans un environnement universitaire. Il permet la gestion des utilisateurs (étudiants, enseignants, administrateurs), des cours, des semestres, des niveaux, des filières et des notes avec un système de validation et de notification automatique.

## 🏗️ Architecture et Principes clés

### Architecture générale
- **Architecture**: Spring Boot REST API avec architecture en couches
- **Base de données**: PostgreSQL avec JPA/Hibernate
- **Sécurité**: JWT (JSON Web Tokens) avec Spring Security
- **Stockage de fichiers**: MinIO pour les documents PDF et Excel
- **Communication**: WebSocket pour les notifications temps réel
- **Documentation**: OpenAPI/Swagger

### Couches applicatives
1. **Controller Layer**: Gestion des requêtes HTTP et validation des entrées
2. **Service Layer**: Logique métier et orchestration des opérations
3. **Repository Layer**: Accès aux données avec Spring Data JPA
4. **Model Layer**: Entités JPA et DTOs
5. **Configuration Layer**: Configuration sécurité, CORS, JWT, MinIO

### Flux de validation
- **Authentification JWT**: Validation des tokens sur chaque requête
- **Autorisation basée sur les rôles**: ADMIN, TEACHER, STUDENT
- **Validation des données**: Bean Validation avec annotations
- **Gestion d'erreurs**: Exception handlers globaux

## 📊 Modèle de données

### Entités principales

#### User (Utilisateur)
```java
- id: Long (PK)
- username: String (unique)
- email: String (unique)
- password: String (encodé)
- firstName: String
- lastName: String
- registrationNumber: String
- role: Role (ADMIN, TEACHER, STUDENT)
```

#### Course (Cours)
```java
- id: Long (PK)
- code: String
- name: String
- description: String
- credit: Integer
- semester: Semester (FK)
- teacher: User (FK)
```

#### Grade (Note)
```java
- id: Long (PK)
- value: Double
- student: User (FK)
- course: Course (FK)
- createdAt: LocalDateTime
- updatedAt: LocalDateTime
```

#### Semester (Semestre)
```java
- id: Long (PK)
- name: String
- startDate: LocalDate
- endDate: LocalDate
- universityYear: String (format YYYY/YYYY)
- level: Level (FK)
- createdAt: LocalDate
```

#### Level (Niveau)
```java
- id: Long (PK)
- name: String
- major: Major (FK)
```

#### Major (Filière)
```java
- id: Long (PK)
- name: String
- description: String
- levels: List<Level>
```

#### Transcript (Relevé de notes)
```java
- id: Long (PK)
- student: User (FK)
- semester: Semester (FK)
- generationDate: LocalDate
- generaleAverage: Double
- grades: List<Grade>
```

### Relations
- User ↔ Grade (1:N) - Un étudiant a plusieurs notes
- Course ↔ Grade (1:N) - Un cours a plusieurs notes
- User ↔ Course (1:N) - Un enseignant enseigne plusieurs cours
- Semester ↔ Course (1:N) - Un semestre contient plusieurs cours
- Level ↔ Semester (1:N) - Un niveau a plusieurs semestres
- Major ↔ Level (1:N) - Une filière a plusieurs niveaux

## 💻 Interfaces et APIs

### Endpoints principaux

#### Authentification (`/api/v1/auth`)
- `POST /register` - Inscription d'un nouvel utilisateur
- `POST /login` - Connexion utilisateur

#### Gestion des utilisateurs (`/api/v1/admin/users`) - ADMIN uniquement
- `GET /` - Liste tous les utilisateurs (filtrable par rôle)
- `GET /{id}` - Détails d'un utilisateur
- `POST /` - Créer un utilisateur
- `PUT /{id}` - Modifier un utilisateur
- `DELETE /{id}` - Supprimer un utilisateur

#### Gestion des notes (`/api/v1/grades`)
- `GET /` - Liste toutes les notes
- `GET /{id}` - Détails d'une note
- `POST /` - Créer une note (TEACHER uniquement)
- `PUT /{id}` - Modifier une note (TEACHER uniquement)
- `DELETE /{id}` - Supprimer une note (ADMIN/TEACHER)
- `GET /student/{id}` - Notes d'un étudiant
- `GET /teacher/{id}` - Notes créées par un enseignant

#### Gestion des cours (`/api/v1/courses`)
- `GET /` - Liste tous les cours
- `GET /{id}` - Détails d'un cours
- `POST /` - Créer un cours (ADMIN/TEACHER)
- `PUT /{id}` - Modifier un cours (ADMIN/TEACHER)
- `DELETE /{id}` - Supprimer un cours (ADMIN)

#### Autres endpoints
- `/api/v1/semesters` - Gestion des semestres
- `/api/v1/levels` - Gestion des niveaux
- `/api/v1/majors` - Gestion des filières
- `/api/v1/transcripts` - Gestion des relevés de notes
- `/api/v1/export` - Export Excel/PDF
- `/api/v1/email` - Envoi d'emails

## 🔧 Configuration technique

### Technologies utilisées
- **Framework**: Spring Boot 3.3.11
- **Java**: Version 21
- **Base de données**: PostgreSQL
- **ORM**: Hibernate/JPA
- **Sécurité**: Spring Security + JWT
- **Documentation**: SpringDoc OpenAPI
- **Build**: Maven
- **Conteneurisation**: Docker + Docker Compose

### Configuration de sécurité
```java
- JWT Secret Key: Configurable via environnement
- Token Expiration: 24h (86400000ms)
- Refresh Token: 7 jours (604800000ms)
- CORS: Configurable par environnement
- Endpoints publics: /auth/**, /swagger-ui/**, /v3/api-docs/**
```

### Configuration base de données
```properties
- URL: Configurable via DATABASE_URL
- Driver: PostgreSQL
- JPA DDL: update (configurable)
- Pool de connexions: HikariCP (par défaut)
```

### Configuration MinIO
```properties
- URL API: MINIO_API_URL
- Credentials: MINIO_USERNAME/MINIO_PASSWORD
- Bucket: MINIO_PROJECT_NAME
```

## 🧾 Règles de validation et logique métier

### Validation des données
- **Utilisateurs**: Email unique, username unique, validation format email
- **Notes**: Valeur numérique, étudiant valide, cours valide, unicité par étudiant/cours
- **Semestres**: Dates cohérentes, format année universitaire YYYY/YYYY
- **Cours**: Code unique, crédits positifs

### Règles métier
1. **Création de notes**:
   - Seuls les enseignants peuvent créer des notes
   - Une seule note par étudiant par cours
   - Notification automatique par email à l'étudiant

2. **Gestion des utilisateurs**:
   - Seuls les admins peuvent gérer les utilisateurs
   - Mots de passe automatiquement encodés (BCrypt)
   - Création d'utilisateurs par défaut au démarrage

3. **Calcul de moyennes**:
   - Moyenne pondérée par les crédits des cours
   - Calcul automatique pour les relevés de notes

4. **Notifications**:
   - Email automatique lors de création/modification de notes
   - Historique des emails envoyés
   - Gestion des erreurs d'envoi

## 🔑 Sécurité et permissions

### Rôles et permissions
- **ADMIN**: Accès complet à toutes les fonctionnalités
- **TEACHER**: Gestion des notes, consultation des données
- **STUDENT**: Consultation de ses propres données uniquement

### Sécurité technique
- **Authentification**: JWT avec signature HMAC
- **Autorisation**: Annotations @PreAuthorize sur les méthodes
- **CORS**: Configuration restrictive par environnement
- **Validation**: Sanitisation des entrées utilisateur
- **Chiffrement**: Mots de passe avec BCrypt

### Points de sécurité identifiés
⚠️ **Vulnérabilités détectées**:
- Version Spring Framework potentiellement vulnérable (CVE Spring4Shell)
- Configuration CORS trop permissive dans WebSocket
- Exposition de mots de passe en clair dans les emails
- Injection de logs potentielle

## 📈 Performance et monitoring

### Optimisations
- **Cache**: Pas de cache implémenté (à considérer)
- **Pagination**: Non implémentée sur les listes
- **Lazy Loading**: Utilisé pour les relations JPA
- **Pool de connexions**: HikariCP par défaut

### Monitoring
- **Logs**: SLF4J avec Logback
- **Métriques**: Actuator Spring Boot (non configuré)
- **Health checks**: Endpoint /actuator/health

## 🚀 Déploiement

### Environnements
- **Développement**: Docker Compose local
- **Production**: Configuration via variables d'environnement

### Variables d'environnement requises
```bash
# Base de données
DATABASE_URL=jdbc:postgresql://...
DATABASE_USERNAME=...
DATABASE_PASSWORD=...

# Application
BACKEND_PORT=8888
JWT_SECRET_KEY=...
CORS_ALLOWED_ORIGINS=...

# MinIO
MINIO_API_URL=...
MINIO_USERNAME=...
MINIO_PASSWORD=...

# Email
MAIL_HOST=smtp.gmail.com
MAIL_USERNAME=...
MAIL_PASSWORD=...
```

### Docker
```yaml
# docker-compose.yml fourni
- Service grade-app: Application Spring Boot
- Service minio: Stockage de fichiers
- Network: grade-network
- Volumes: minio_data
```

## 📋 Recommandations techniques

### Améliorations prioritaires
1. **Sécurité**: Mettre à jour Spring Boot vers version non vulnérable
2. **Validation**: Améliorer la validation des données d'entrée
3. **Performance**: Implémenter la pagination et le cache
4. **Monitoring**: Ajouter métriques et monitoring applicatif
5. **Tests**: Augmenter la couverture de tests (actuellement minimale)

### Bonnes pratiques à implémenter
- Gestion centralisée des exceptions
- Logging structuré avec corrélation IDs
- Circuit breakers pour les services externes
- Rate limiting sur les APIs
- Audit trail des modifications

## 🔗 Intégrations externes

### Services intégrés
- **PostgreSQL**: Base de données principale
- **MinIO**: Stockage de fichiers S3-compatible
- **SMTP Gmail**: Envoi d'emails
- **WebSocket**: Notifications temps réel

### APIs externes potentielles
- Service d'authentification SSO
- Service de notification push
- Service d'analytics
- Service de backup automatique