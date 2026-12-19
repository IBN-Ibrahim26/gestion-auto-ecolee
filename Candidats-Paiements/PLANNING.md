# Module planning

Le module `autoecole.planning` ajoute la gestion des moniteurs, du parc automobile, des entretiens et des séances de code ou de conduite. Il utilise les classes candidat et la base SQLite déjà présentes dans le projet. Ses classes métier, services, accès aux données et écrans Swing restent dans un package séparé.

## Intégration à la fenêtre principale

Le module fournit `autoecole.planning.ui.PanneauPlanning`. Pour l'afficher dans la fenêtre existante, ajoutez l'import suivant dans `Main.java` puis un onglet après les onglets actuels :

```java
import autoecole.planning.ui.PanneauPlanning;

onglets.addTab("Planning", new PanneauPlanning());
```

`PanneauPlanning` prépare ses tables au premier lancement. Les tables du module ont le préfixe `planning_` et sont créées dans le même fichier `autoecole.db`.

## Fonctions

- Ajouter, modifier, désactiver ou supprimer un moniteur.
- Ajouter, modifier et supprimer un véhicule, avec catégorie de permis, kilométrage, état et date du prochain entretien.
- Enregistrer les interventions d'entretien et consulter leur historique.
- Planifier, modifier, terminer ou annuler une séance.
- Vérifier les chevauchements d'horaire pour le candidat, le moniteur et, en conduite, le véhicule.
- Refuser une séance de conduite si le véhicule est indisponible, si sa catégorie ne correspond pas au permis du candidat ou si son entretien est dû à cette date.

Les créneaux sont saisis au format `jj/MM/aaaa HH:mm` et les dates d'entretien au format `jj/MM/aaaa`. Une séance de code ne réserve pas de véhicule.
