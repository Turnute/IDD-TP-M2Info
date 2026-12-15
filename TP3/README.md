# TP3 - Couche d'accès aux données en JDBC (DAO)

## Organisation

- `src/Metier/` : classes métier (Livre, Exemplaire et Personne).
- `src/DAO/Interfaces/` : interfaces des DAO et de la factory.
- `src/DAO/` : implémentations Oracle des DAO et gestion de la connexion JDBC.
- `test/AllTests/` : tests unitaires des classes métier fournis avec le sujet.
- `test/DAOTests/` : tests des DAO et de la factory.
- `sql/` : script d'initialisation de la base de données fourni avec le sujet.
- `lib/` : bibliothèques JDBC et JUnit.

Les tests DAO nécessitent une connexion fonctionnelle à la base Oracle initialisée.

## Configuration

Le projet utilise Java 21, Oracle JDBC et JUnit 5.

1. Initialiser la base Oracle avec le script `sql/create_table_tp3.sql`.
2. Copier `db.properties.example` en `db.properties` et renseigner les paramètres de connexion.
3. Ajouter les bibliothèques du dossier `lib/` au projet Java.