# Software Requirements Specification for Card-playing Dungeon Crawler

**Version 1.0 approved**  
**Prepared by:** Advik Reddy Sanampudi  
**Course:** CS491 Section 1 Software Engineering  
**Date:** 3/7/2026  

---

## Table of Contents

- [Revision History](#revision-history)
- [1. Introduction](#1-introduction)
  - [1.1 Purpose](#11-purpose)
  - [1.2 Document Conventions](#12-document-conventions)
  - [1.3 Intended Audience and Reading Suggestions](#13-intended-audience-and-reading-suggestions)
  - [1.4 Project Scope](#14-project-scope)
  - [1.5 References](#15-references)
- [2. Overall Description](#2-overall-description)
  - [2.1 Product Perspective](#21-product-perspective)
  - [2.2 Product Features](#22-product-features)
  - [2.3 User Classes and Characteristics](#23-user-classes-and-characteristics)
  - [2.4 Operating Environment](#24-operating-environment)
  - [2.5 Design and Implementation Constraints](#25-design-and-implementation-constraints)
  - [2.6 User Documentation](#26-user-documentation)
  - [2.7 Assumptions and Dependencies](#27-assumptions-and-dependencies)
- [3. System Features](#3-system-features)
  - [3.1 Menu](#31-menu)
  - [3.2 Tile-based Map](#32-tile-based-map)
  - [3.3 Cards](#33-cards)
  - [3.4 Enemies](#34-enemies)
  - [3.5 Damage, Victory, and Death](#35-damage-victory-and-death)
- [4. External Interface Requirements](#4-external-interface-requirements)
  - [4.1 User Interfaces](#41-user-interfaces)
  - [4.2 Hardware Interfaces](#42-hardware-interfaces)
  - [4.3 Software Interfaces](#43-software-interfaces)
  - [4.4 Communications Interfaces](#44-communications-interfaces)
- [5. Other Nonfunctional Requirements](#5-other-nonfunctional-requirements)
  - [5.1 Performance Requirements](#51-performance-requirements)
  - [5.2 Software Quality Attributes](#52-software-quality-attributes)
- [Appendix A: Glossary](#appendix-a-glossary)
- [Appendix B: Analysis Models](#appendix-b-analysis-models)
- [Appendix C: Issues List](#appendix-c-issues-list)

---

## Revision History

| Name | Date | Reason For Changes | Version |
| :--- | :--- | :--- | :--- |
| Advik | 3/7/2026 | Initial Creation | 1.0 |

---

## 1. Introduction

### 1.1 Purpose
This product aims to deliver an enjoyable experience to the player that involves using a game character to explore a generated dungeon, engage in combat with enemies, and collect upgrades to character power. The main method of movement and combat is playing cards that have various functions.

### 1.2 Document Conventions
The SRS will include both high-level requirements and detailed requirements, but the current version will focus on higher-level requirements. High-level requirements will be explained first for this purpose. Bolded words will be defined in **Appendix A: Glossary**. In addition, a use-case diagram and activity diagram will be referenced and found in **Appendix B: Analysis Models**.

### 1.3 Intended Audience and Reading Suggestions
This document is intended for project managers to read over and analyze inconsistencies in the document. They will need to read every section of the SRS to best accomplish this goal.

In addition, this document is intended for testers of the product. The best way to utilize this document for them is to read the system features of the SRS, compare it to the features in the build they are testing, and return feedback about the differences.

### 1.4 Project Scope
This product will contain one level. This level will include 3 unique enemies, a randomly generated tile map layout, and a boss. Tiles will vary between damaging the player character, doing nothing, rewarding the player character, or initiating combat with enemies. During combat, the user's and enemy's hand will be displayed. The user and the AI-controlled enemy will take turns playing cards until combat is over. The product will be designed in a way that will make it simple to create new levels, cards, and enemies to ensure scalability.

### 1.5 References
Java Documentation: [https://docs.oracle.com/en/java/javase/22/index.html](https://docs.oracle.com/en/java/javase/22/index.html)

---

## 2. Overall Description

### 2.1 Product Perspective
This product is self-contained but inspired by other products. It originated from the idea of combining 2 genres: the card-battler and the dungeon crawler. I believe that combining these two separate genres will result in a playing experience that is both unique and enjoyable.

### 2.2 Product Features
The product contains a main menu GUI that lets the user change settings and start the game. Once the game starts, a tile-based map is generated and the user plays cards to move around it, with each tile having different effects. Enemies will be placed on the map, which can be interacted with to start combat. In combat, the user and the enemy take turns playing cards for movement, damage, and block. If damage for either character is higher than their block for the turn, their health is lowered. If the enemy reaches 0 health in combat, the combat is ended and the user is returned to the map screen. If the user character loses all their health at any point, the defeat screen is shown and the game is restarted. If all enemies on the map are cleared, the victory screen is shown and the game is closed.

### 2.3 User Classes and Characteristics
Users of the product can be differentiated into new and repeat users. New users will not have experience with the product and will be experiencing all the content for the first time. The UI and descriptions must be intuitive in order to make for a learning experience. Returning players will have experience with movement and combat and will be playing in order to complete the game. Patterns must be incorporated into the design of enemies and map layouts in order for returning players to learn and complete the game.

### 2.4 Operating Environment
The product will operate entirely on Java Version 22.0.2 and extensions of Java. It will need to include a Java GUI library in order to smoothly integrate clickables into the product.

### 2.5 Design and Implementation Constraints
The team lacks competent artists and story writers. This will result in the product having a rudimentary simple art style and no story. Due to this, the art will focus on readability over graphical fidelity. The team will also be limited to only using the Java programming language. This will prevent some easier solutions to problems explored using a different language in conjunction with Java.

### 2.6 User Documentation
Before accessing the product, users will view a store page containing a base-level description of the product and what to expect from its various systems. The store page will also have pictures of the game in various scenarios.

### 2.7 Assumptions and Dependencies
This product relies on Java being a robust enough programming language to handle playable games at reasonable speeds. It also requires a serviceable GUI creation library that is attached to Java in order to make a usable GUI for the game.

---

## 3. System Features

> *\<This template illustrates organizing the functional requirements for the product by system features, the major services provided by the product. You may prefer to organize this section by use case, mode of operation, user class, object class, functional hierarchy, or combinations of these, whatever makes the most logical sense for your product.\>*

### 3.1 Menu

#### 3.1.1 Description and Priority
The program must launch with a main menu GUI that the player can use to navigate through the product. **High Priority**.

#### 3.1.2 Stimulus/Response Sequences
- The user can click on the options menu. The system will bring up game options, volume options, and visual options.
- The user can change the game options, volume options, and visual options and confirm their choices. The system will change the variables associated with the corresponding choices and display the main menu GUI once again.

#### 3.1.3 Functional Requirements
- **REQ-1:** The system shall display a title, the play button, and the options button in the GUI when the program launches.
- **REQ-2:** The system shall display the volume options button, visual options button, and game options button when the user clicks on the options button.
- **REQ-3:** The system shall change the volume of sound effects and music of the game when the user changes the volume settings in the GUI.
- **REQ-4:** Game settings TBD.
- **REQ-5:** Visual settings TBD.

### 3.2 Tile-based Map

#### 3.2.1 Description and Priority
After the play button is pressed, the system generates a map grid with various tiles and places the user-controlled character on one tile. The user can use movement to change the location of the character on these tiles. Each tile has a different effect. **High Priority**.

#### 3.2.2 Stimulus/Response Sequences
- The user clicks play on the main menu. The system generates the map grid, populates it with randomly-picked tiles based on the probability of them appearing, and places the user-controlled character on a tile with no special properties.
- The user uses movement. The system calculates the amount and direction of movement and places the user-controlled character on a new tile based on its movement.
- The user-controlled character ends the turn on a tile. The system evaluates the tile the character is on and applies effects to the character based on the type of tile.

#### 3.2.3 Functional Requirements
- **REQ-1:** The system shall create a grid of all possible playable spaces in a $50 \times 50$ grid array. The playable spaces must be continuous.
- **REQ-2:** The system shall have a tile Java class that allows for multiple tile types to be created and used by the same system, while allowing for various different effects.
- **REQ-3:** On start, the system shall populate the playable space grid with tiles based on the percentage chance of appearance defined in the tile's variables.
- **REQ-4:** The system shall include the tile type LAND, which has no unique effect. It shall have a 90% pick rate.
- **REQ-5:** The system shall include the tile type TREASURE, which shall give the character that lands on it a beneficial effect. It shall have a 5% pick rate.
- **REQ-6:** The system shall include the tile type TRAP, which shall give the character that lands on it a beneficial effect. It shall have a 5% pick rate.
- **REQ-7:** The system shall read the input of the user and calculate the movement of the user-controlled character, placing it on a new tile and calculating that tile's effects as defined in the tile's variables.
- **REQ-8:** TREASURE and TRAP tile effects TBD.
- **REQ-9:** Other tile types TBD.

### 3.3 Cards

#### 3.3.1 Description and Priority
The program will have a GUI element in the bottom $1/3$ of the screen that displays clickables of Card Java objects that have various effects depending on if the player is in combat or on the map. Card objects will be sorted into Movement, Damage, or Block cards. The user can mouse over a card object to display what it does and click it to use it for the turn. **High Priority**.

#### 3.3.2 Stimulus/Response Sequences
- The user can mouse over a card. The system will create a GUI textbox explaining what the card does.
- The user plays a movement card. The user-controlled character will change locations.
- The user plays a damage card. The enemy currently in combat will lose health equal to the damage card's damage.
- The user plays a block card. When the enemy currently in combat deals damage on its turn, the damage will be reduced by the amount of block on the card before the user-controlled character loses health.

#### 3.3.3 Functional Requirements
- **REQ-1:** The system shall contain a Card Java class, with subclasses `MovementCard`, `DamageCard`, and `BlockCard`. These classes must have amount variables so that at least 10 unique cards of each type can be initialized.
- **REQ-2:** The system shall initialize 2 random cards from each category and assign them to the user-controlled character on game start.
- **REQ-3:** The system shall display all the cards the user currently owns at the bottom $1/3$rd of the screen, with the cards having custom GUI elements based on their type. This will allow the user to differentiate them.
- **REQ-4:** The system should create a textbox describing the effects of the card when a card is moused over in the user's hand.
- **REQ-5:** The system shall move the player character when the user plays a movement card.
- **REQ-6:** The system shall deal damage to an enemy when the user plays a damage card.
- **REQ-7:** The system shall prevent damage done when the user plays a block card.
- **REQ-8:** Other card types TBD.

### 3.4 Enemies

#### 3.4.1 Description and Priority
The program populates the map with 3 AI-controlled enemies with the goal of reducing the player's health to zero. To accomplish this, they play movement and damage cards in combat and movement cards on the map.

#### 3.4.2 Stimulus/Response Sequences
- The user can move into the same tile as an enemy on the map screen. The system will initiate combat with the player character and the enemy.
- The user can play damage cards to reduce the enemy's health to zero. The system will return the player character to the map and remove the enemy from the map.

#### 3.4.3 Functional Requirements
- **REQ-1:** The system shall contain an Enemy Java Class, ensuring that new enemies can be developed as necessary.
- **REQ-2:** The system shall create 3 enemies on game start and add them to the map in random locations at least 4 tiles away from the player starting location.
- **REQ-3:** The system shall assign enemies 2 random cards from each card class.
- **REQ-4:** The system shall have logic for what card the enemies play during combat.
- **REQ-5:** Boss enemies TBD.

### 3.5 Damage, Victory, and Death

#### 3.6.1 Description and Priority
The program must contain a GUI element clearly communicating the current value of the user character health variable to the user. This value must be set to 20 at the start of the game. If the value reaches 0, the defeat screen is shown and the program ends. If the user kills all enemies on the map, the victory screen is shown and the program ends. **Medium Priority**.

#### 3.6.2 Stimulus/Response Sequences
- The user can start the game. The system will set the value of the health variable to 20 and display the GUI element corresponding to the health variable to the user.
- The user defeats all of the enemies in the level. The system displays the victory screen and after 10 seconds, exits the program.
- The value of the health variable reaches 0. The system displays the defeat screen and after 10 seconds, exits the program.

#### 3.6.3 Functional Requirements
- **REQ-1:** The system shall display a GUI element of the current status of the health variable after the start game button is pressed.
- **REQ-2:** The system shall check if the value of the health variable is zero or below every time a change occurs in it. If the check succeeds, the system shall display a defeat screen and exit the program.
- **REQ-3:** The system shall check if the number of enemies on the map is zero or below every time an enemy is removed from the map. If the check succeeds, the system shall display a victory screen and exit the program.
- **REQ-4:** Boss enemy victory TBD.

---

## 4. External Interface Requirements

### 4.1 User Interfaces
The GUI will be designed using either the Java Swing or JavaFX libraries. Each library will be individually tested for ease of use, design, and impact on performance of the product.

![Mockup Menu GUI](images/mockup_menu_gui.png)  
*Figure 1: Mockup Menu GUI*  
Figure 1 is an example of what the launch menu of the game will look like. The buttons will work as described in 3.1.

![Mockup Map GUI](images/mockup_map_gui.png)  
*Figure 1: Mockup Map GUI*  
Figure 2 is an example of what the playable screen of the game will look like. The grid-based map is displayed, as well as your player character, enemy characters, trap tile, walls, and treasure tiles. The cards will be displayed at the bottom of the screen as shown.

### 4.2 Hardware Interfaces
The display monitor of the computer that is running the program is the main visual hardware component. Any mouse is the only input hardware component that will be accepted to play the game.

### 4.3 Software Interfaces
This game will be programmed using the Java 22 programming language. It will be programmed using VisualStudioCode as an IDE. The product is planned to be run directly out of VisualStudioCode.

### 4.4 Communications Interfaces
No communication through networks will occur.

---

## 5. Other Nonfunctional Requirements

### 5.1 Performance Requirements
The game should initialize within 1.0 seconds. The transition from the main menu to the playable map must occur within 2.0 seconds. All clickables must have an action associated with moving the mouse cursor over them within 0.5 seconds and clicking them within 1.0 seconds.

### 5.2 Software Quality Attributes
- **Adaptability:** The product must be built in such a way that all the components can be expanded at a later date. Cards, enemies, and tiles should be developed as a class structure so that it is simple to add more of them as the product develops.
- **Usability:** As the mechanics are complex, the product must make the options for the player as clear as possible by communicating all status changes through competent UI design.

---

## Appendix A: Glossary

- **Level:** A space in a game that has area for the player to traverse and goals for the player to overcome. In this game, the level is the playable tile-based map grid.
- **Enemy:** An AI-controlled character that attempts to prevent the player from progressing in the level and potentially causes a defeat for the user.
- **Hand:** A collection of cards currently available for the user to play. They will be displayed at the bottom $1/3$ of the screen.
- **Card-Battler:** A genre of game that involves using a deck of cards that have various effects to defeat enemies and progress through a level.
- **Dungeon-Crawler:** A genre of game that involves traversing a labyrinth, battling enemies, and collecting treasure.
- **Clickable:** Any object in the GUI that the user can mouse over for an effect and mouse press for a different effect.

---

## Appendix B: Analysis Models

### Use-case Diagram
![Use-case diagram](images/use_case_diagram.png)

### Activity Diagram
![Activity Diagram](images/activity_diagram.png)

---

## Appendix C: Issues List

Current next steps of the project:
1. Create game settings that modify the level when changed
2. Create graphical settings that modify the GUI when changed
3. Define the positive and negative effects of treasure and trap tiles respectively
4. Add tiles with other effects for more variety
5. Add other card types for more variety
6. Add Boss enemy with stronger cards and more health
7. Add alternate victory condition of defeating the boss enemy