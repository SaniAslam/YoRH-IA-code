# YoRH-IA

<p align="center">
  <img src="src/main/resources/static/img/logo.png" alt="Logo YoRH-IA" width="130">
</p>

<h3 align="center">Votre espace de discussion avec l'intelligence artificielle</h3>

<p align="center">
  Application web inspirée de l'univers de <strong>NieR:Automata</strong>, développée dans le cadre du BTS SIO – SLAM.
</p>

---

## Présentation du projet

**YoRH-IA** est une application web de chatbot permettant de dialoguer avec plusieurs modèles d'intelligence artificielle depuis une interface unique.

Le projet propose une interface inspirée de l'esthétique YoRHa de *NieR:Automata*, ainsi qu'un système de gestion des utilisateurs, des conversations et des modèles IA.

## Fonctionnalités

- Authentification et gestion des utilisateurs.
- Création et suppression de conversations.
- Historique personnel des conversations.
- Intégration des intelligences artificielles **Google Gemini** et **Mistral**.
- Association des conversations à leur utilisateur.
- Espace administrateur sécurisé.
- Gestion des modèles IA : ajout, consultation, modification et suppression.
- Gestion des droits selon le rôle de l'utilisateur.

## Technologies utilisées

| Domaine | Technologies |
|---|---|
| Langage principal | Kotlin |
| Framework backend | Spring Boot |
| Interface web | HTML, CSS, Bootstrap |
| Moteur de templates | Thymeleaf |
| Base de données | MariaDB |
| Persistance | Spring Data JPA / Hibernate |
| Sécurité | Spring Security |
| Intelligence artificielle | Google Gemini API, Mistral API |
| Environnement de développement | IntelliJ IDEA |

## Installation

### 1. Cloner le dépôt

```bash
git clone https://github.com/SaniAslam/YoRH-IA-code.git
```

### 2. Ouvrir le projet

Ouvrir le dossier du projet dans **IntelliJ IDEA** et laisser Gradle télécharger les dépendances.

### 3. Configurer la base de données

Créer une base de données MariaDB, puis renseigner les informations de connexion dans :

`src/main/resources/application.properties`

### 4. Configurer les clés API

Renseigner les clés API nécessaires pour Google Gemini et Mistral dans la configuration de l'application.

### 5. Lancer l'application

Démarrer le projet depuis IntelliJ IDEA ou avec Gradle.

L'application sera accessible à l'adresse :

**http://localhost:8080**

## Comptes de démonstration

Deux comptes sont disponibles pour tester les fonctionnalités de l'application.

| Rôle | Adresse e-mail | Mot de passe |
|---|---|---|
| Administrateur | admin@email.com | `admin123` |
| Utilisateur | guest@email.com | `user123` |

Le compte administrateur permet notamment d'accéder à l'espace d'administration et à la gestion des modèles IA.

> Ces identifiants sont réservés à la démonstration et ne doivent pas être utilisés en production.

## Structure du projet

```text
src/
├── main/
│   ├── kotlin/org/ldv/chat/
│   │   ├── config/
│   │   │   ├── DataInitializer.kt
│   │   │   ├── RestClientConfig.kt
│   │   │   └── SecurityConfig.kt
│   │   ├── controller/
│   │   │   ├── admin/
│   │   │   │   └── ModeleIAController.kt
│   │   │   └── ChatController.kt
│   │   ├── dto/
│   │   ├── model/
│   │   │   ├── dao/
│   │   │   └── entity/
│   │   └── service/
│   │       ├── CustomUserDetailsService.kt
│   │       ├── GeminiService.kt
│   │       ├── IAService.kt
│   │       ├── IAServiceFactory.kt
│   │       └── Service.kt
│   └── resources/
│       ├── static/
│       │   ├── css/
│       │   ├── img/
│       │   └── js/
│       └── templates/
│           ├── admin/
│           ├── auth/
│           ├── fragments/
│           └── utilisateur/
└── test/
```

## Aperçu de l'application

*Des captures d'écran de l'application pourront être ajoutées ici.*

## Contexte de réalisation

- **Projet :** YoRH-IA
- **Formation :** BTS Services Informatiques aux Organisations
- **Option :** Solutions Logicielles et Applications Métiers (SLAM)
- **Date de réalisation :** 7 décembre 2026

## Auteur

**Sani Aslam**

- GitHub : [SaniAslam](https://github.com/SaniAslam)
- Dépôt du projet : [YoRH-IA](https://github.com/SaniAslam/YoRH-IA-code)

---

<p align="center">
  <strong>YoRH-IA — Glory to Mankind.</strong>
</p>
