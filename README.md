# Simulation Enchère de Vickrey

## 1. Présentation de l'exercice

Cet exercice consiste à développer un programme permettant de simuler une **enchère sous pli fermé au second prix**, également appelée **enchère de Vickrey**.

Chaque participant soumet une ou plusieurs offres.

Le participant ayant proposé l'offre la plus élevée remporte l'enchère. Cependant, le prix qu'il doit payer n'est pas celui de sa propre offre : il correspond à la meilleure offre valide soumise par un enchérisseur perdant, sous réserve du prix minimum défini.

## 2. Définition du besoin

Le programme respecte les règles suivantes :

- Un seul objet est mis aux enchères.
- Un prix de réserve est défini. Il représente le prix minimum acceptable pour la vente.
- Plusieurs enchérisseurs peuvent participer à l'enchère.
- Chaque enchérisseur peut soumettre une ou plusieurs offres.
- Un enchérisseur peut également ne soumettre aucune offre.

### 2.1. Détermination du gagnant

Le gagnant est l'enchérisseur ayant soumis l'offre la plus élevée, à condition que cette offre soit supérieure ou égale au prix de réserve.

Si aucune offre n'atteint le prix de réserve, aucun gagnant n'est désigné.

### 2.2. Détermination du prix final

Le prix final à payer par le gagnant est déterminé à partir des offres des enchérisseurs qui n'ont pas remporté l'enchère.


## 3. Exemple de fonctionnement

### 3.1. Données d'entrée

Prix de réserve : **100 €**

| Enchérisseur | Offres soumises |
|---|---|
| A | 110 €, 130 € |
| B | Aucune offre |
| C | 125 € |
| D | 105 €, 115 €, 90 € |
| E | 132 €, 135 €, 140 € |

### 3.2. Résultat attendu

**Gagnant : E**

**Prix final à payer : 130 €**


## 4. Fonctionnalités attendues

Le programme doit lire en entrée le fichier "entrees.csv" contenant les informations suivantes :
première ligne : le prix de réserve, 
puis chaque ligne suivante contient le nom d'un enchérisseur et ses offres séparées par des points virgules.

Le programme doit retourner :

1. Le nom de l'enchérisseur gagnant.
2. Le prix final à payer par le gagnant.

Si aucune offre n'atteint le prix de réserve, le programme doit indiquer qu'aucun gagnant n'a été désigné.

## 5. Algorithme de détermination du gagnant et du prix final

L'algorithme est implémenté par :

```java
GagnantEtPrixFinal determinerGagnantEtPrixFinal(
        Map<String, List<BigDecimal>> offresEncherisseur,
        BigDecimal prixReserve)
```

1. Parcourir la map `offresEncherisseur` afin d'obtenir chaque couple `(nomEncherisseur, offre)`.
2. Conserver uniquement les offres dont le montant est supérieur ou égal à `prixReserve`.
3. Déterminer l'offre maximale parmi les offres admissibles.
4. Si aucune offre admissible n'existe :
   - désigner `aucun gagnant` ;
   - retenir `prixReserve` comme prix final.
5. Sinon, désigner comme gagnant l'enchérisseur ayant soumis cette offre maximale.
6. Rechercher ensuite, parmi les offres admissibles, l'offre maximale appartenant à un enchérisseur différent du gagnant.
7. Retourner :
   - cette deuxième offre comme prix final si elle existe ;
   - sinon, `prixReserve` comme prix final.


## 6. Mode d'emploi

Le projet est développé avec Java 21 et peut être construit avec Maven.
### Prérequis : 
docker ou podman installé et configuré sur votre machine.

### Exécution des tests unitaires

À la racine du projet :

```bash
podman build --target tests -t enchere-vickrey-tests .
```

### Construction du projet

À la racine du projet :

```bash
podman build -t enchere-vickrey .
```


### Exécution du programme

à la racine du projet :
poser le fichier `entrees.csv` dans le répertoire courant, puis exécuter la commande ci-dessous qui permet de lancer le programme avec l'image docker créée 'enchere-vickrey' :

```bash
podman run --rm enchere-vickrey
```

## 7. Résultat attendu

Pour l'exemple présenté dans ce document, le programme doit afficher :

```text
========== RESULTAT DE L'ENCHERE ==========

Prix de réserve : 100.00 €
Le gagnant de l'enchère est : E
Le prix final à payer : 130.00 €

===========================================
```
