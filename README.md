# Epimon


Epimon est un jeu d'aventure et de combat au tour par tour inspiré de la licence Pokémon. Le joueur commence son aventure en choisissant un starter parmi trois Epimons uniques (Brice, Ugo, Simon), puis explore différentes zones, combat des adversaires sauvages et des dresseurs, et progresse vers un combat final contre le boss Jonathan.


## Installation

### Prérequis

- Java JDK 17
- Gradle

### Lancement du jeu

#### Via Gradle :

```bash
./gradlew lwjgl3:run
```

## Fonctionnalités

### Gameplay Principal

- **Sélection de Starter** : Choix entre 3 Epimons uniques avec types et capacités différents
  - Brice (Plante)
  - Ugo (Eau)
  - Simon (Feu)

- **Système de Combat** au tour par tour
  - 4 combats progressifs avec difficulté croissante
  - IA intelligente pour les adversaires
  - Système de types avec efficacités (efficace, peu efficace)
  - Évolution automatique des Epimons après victoires
  - Récompenses en argent après chaque victoire

- **Exploration**
  - Multiple zones : Chambre, Maison, Village, Forêt, Boutique, Zone Finale
  - NPCs interactifs avec dialogues
  - Zones de transition fluides entre les maps
  - Système de collisions avec l'environnement

- **Système d'Inventaire et Shop**
  - Argent gagné via les combats
  - Boutique avec objets consommables :
    - Potion (50 PV)
    - Super Potion (100 PV)
    - Revive (réanime avec 50% PV)
    - Max Revive (réanime avec 100% PV)
  - Soins gratuits des Epimons au Shop


## Contrôles

### Déplacements

- **Flèches directionnelles** (↑↓←→) ou **ZQSD** : Déplacer le personnage
- **E** : Interagir avec les NPCs / Ouvrir la boutique

### Menus

- **ENTER** : Confirmer une sélection
- **ESC** : Retour / Annuler / Ouvrir le menu pause
- **↑↓←→** : Naviguer dans les menus

### Combat

- **↑↓←→** : Sélectionner une attaque / option
- **ENTER** : Valider l'action
- **Options disponibles** :
  - Combat : Choisir une attaque
  - Sac : Utiliser un objet
  - Fuite : Abandonner le combat


## Technologies Utilisées

- **libGDX 1.12.1** : Framework de développement de jeux 2D/3D
- **Java 17** : Langage de programmation
- **Gradle** : Gestion des dépendances et build
- **Tiled Map Editor** : Création des maps (.tmx)
- **LWJGL3** : Backend pour le rendu desktop
- **JUnit 5** : Framework de tests unitaires
- **plantuml** : Outil de génération de diagrammes UML


### Bibliothèques libGDX

- `gdx-freetype` : Génération de polices
- `gdx-backend-lwjgl3` : Backend desktop
- Gestion de l'audio
- Gestion des textures et sprites
- Système de rendu 2D (SpriteBatch, ShapeRenderer)


## Tests

Le projet utilise **JUnit 5** pour les tests unitaires.

### Exécution des tests

```bash
./gradlew test
```


### Tests implémentés

#### Test 1 : Gestion de l'argent du joueur

Vérifie que le système de gestion de l'argent fonctionne correctement :

#### Test 2 : Système de soin avec objets

Vérifie que les objets de soin fonctionnent correctement :

#### Test 3 : Système d'évolution

Vérifie le système d'évolution des Pokémons :


## Documentation Javadoc

Le projet contient une documentation Javadoc complète pour toutes les classes principales.

### Génération de la documentation

```bash
./gradlew javadoc
```

La documentation sera générée dans `core/build/docs/javadoc/`

### Consultation

Ouvrez le fichier `core/build/docs/javadoc/index.html` dans votre navigateur pour consulter la documentation.


## Architecture du Projet

```text
T-JAV-501-STG_19/
├── core/src/main/java/com/epimon/game/
│   ├── EpimonGame.java             
│   ├── battle/                     
│   │   ├── Battle.java
│   │   ├── Combatant.java
│   │   ├── TypeEffectiveness.java
│   │   └── ai/                      
│   │       ├── BattleAI.java
│   │       ├── RandomAI.java
│   │       └── SmartAi.java
│   ├── states/              
│   │   ├── GameState.java
│   │   ├── MapState.java
│   │   ├── MainMenuState.java
│   │   ├── IntroState.java
│   │   ├── StarterSelectionState.java
│   │   ├── BattleState.java
│   │   ├── VillageState.java
│   │   ├── ForestState.java
│   │   ├── FinalState.java
│   │   └── ShopState.java
│   ├── model/                       
│   │   ├── Pokemon.java
│   │   ├── PokemonSpecies.java
│   │   ├── Move.java
│   │   └── Stats.java
│   ├── factory/                  
│   │   ├── PokemonFactory.java
│   │   └── EnemyFactory.java
│   ├── player/                   
│   │   ├── Player.java
│   │   └── Inventory.java
│   ├── items/          
│   │   └── Consumable.java
│   ├── NPCs/                     
│   │   ├── NPC.java
│   │   └── NPCManager.java
│   ├── map/                        
│   │   ├── CollisionLayer.java
│   │   ├── BattleZone.java
│   │   └── TransitionZone.java
│   ├── progression/                 
│   │   └── ProgressionManager.java
│   ├── ui/                          
│   │   └── Fonts.java
│   └── enums/                       
│       ├── PokemonType.java
│       ├── EvolutionStage.java
│       ├── BattleNumber.java
│       └── Direction.java
├── assets/                          
│   ├── images/                      
│   ├── maps/                        
│   ├── music/                       
│   ├── Pokemon/                     
│   └── Sprite_NPCs/                 
└── lwjgl3/                          
```
