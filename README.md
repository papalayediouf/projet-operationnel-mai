# Projet opérationnel – MAI – P9M1S1

API REST de gestion de commandes en **Spring Boot**. Elle reprend et termine le projet `demo` commencé en TD le 17/11/2026 : les entités **Client**, **Order** et **Product**, plus la table **order_details** dessinée au tableau.

**Étudiant :** Papa Abdoulaye Diouf

## Technologies

- Java 21, Spring Boot 3.5 (Web, Data JPA, Validation)
- MySQL (base `demo_db`, créée automatiquement au démarrage)
- Lombok
- H2 en mémoire, uniquement pour les tests

## Modèle de données

```
Client (1) ──── (*) Order (1) ──── (*) OrderDetail (*) ──── (1) Product
id                  id                  id                       id
firstname           dateCommande        prix                     name
lastname            quantity            quantite                 description
email (unique)      totalPrice                                   price
                                                                 stock
```

- Un **client** peut passer plusieurs **commandes**.
- Une **commande** contient plusieurs lignes (**order_details**). Chaque ligne relie la commande à un **produit**.
- Une ligne garde le **prix au moment de l'achat**. Si le prix du produit change plus tard, l'historique de la commande reste juste.
- `Order.quantity` et `Order.totalPrice` sont **calculés** à partir des lignes.
- La table s'appelle `orders` et non `order`, parce que `ORDER` est un mot réservé en SQL.

## Architecture (en couches)

```
Controller  →  reçoit la requête HTTP, valide le DTO (@Valid), appelle le service
Services    →  logique métier (email unique, stock, calcul du total, transactions)
Repository  →  accès à la base (JpaRepository)
Entity      →  tables de la base (JPA)
DTO         →  ce qui entre et sort de l'API (records Java)
Exception   →  gestion centralisée des erreurs (@RestControllerAdvice)
```

## Règles métier

1. **Email unique** : créer un client avec un email déjà utilisé renvoie une **409** avec un message clair, au lieu de l'erreur SQL « Duplicate entry » obtenue en cours.
2. **Validation** : prénom, nom et email obligatoires, email au bon format, prix > 0, stock ≥ 0, quantité > 0. Une donnée invalide renvoie une **400** qui précise le champ en erreur.
3. **Stock** : une commande retire la quantité commandée du stock. Si le stock est insuffisant, la commande est refusée (**409**) et rien n'est enregistré, grâce à `@Transactional`.
4. **Annulation** : supprimer une commande remet les produits en stock.
5. Un produit déjà présent dans une commande ne peut pas être supprimé.
6. Une ressource inexistante renvoie une **404**.

## Endpoints

### Clients – `/api/v1/clients`
| Méthode | URL | Rôle |
|---|---|---|
| POST | `/api/v1/clients` | Créer un client |
| GET | `/api/v1/clients` | Lister les clients |
| GET | `/api/v1/clients/{id}` | Voir un client |
| PUT | `/api/v1/clients/{id}` | Modifier un client |
| DELETE | `/api/v1/clients/{id}` | Supprimer un client |
| GET | `/api/v1/clients/{id}/orders` | Commandes d'un client |

### Produits – `/api/v1/products`
| Méthode | URL | Rôle |
|---|---|---|
| POST | `/api/v1/products` | Créer un produit |
| GET | `/api/v1/products` | Lister les produits |
| GET | `/api/v1/products/{id}` | Voir un produit |
| PUT | `/api/v1/products/{id}` | Modifier un produit |
| DELETE | `/api/v1/products/{id}` | Supprimer un produit |

### Commandes – `/api/v1/orders`
| Méthode | URL | Rôle |
|---|---|---|
| POST | `/api/v1/orders` | Passer une commande |
| GET | `/api/v1/orders` | Lister les commandes |
| GET | `/api/v1/orders/{id}` | Voir une commande et ses lignes |
| DELETE | `/api/v1/orders/{id}` | Annuler une commande (remise en stock) |

## Exemples de requêtes

Créer un client :
```json
POST /api/v1/clients
{ "firstname": "Awa", "lastname": "Diop", "email": "awa@test.sn" }
```

Créer un produit :
```json
POST /api/v1/products
{ "name": "Clavier", "description": "Clavier USB", "price": 5000, "stock": 10 }
```

Passer une commande :
```json
POST /api/v1/orders
{
  "clientId": 1,
  "items": [
    { "productId": 1, "quantite": 2 },
    { "productId": 2, "quantite": 3 }
  ]
}
```

Réponse :
```json
{
  "id": 1,
  "dateCommande": "2026-12-07T21:45:00",
  "quantity": 5,
  "totalPrice": 17500.0,
  "client": { "id": 1, "firstname": "Awa", "lastname": "Diop", "email": "awa@test.sn" },
  "details": [
    { "id": 1, "productId": 1, "productName": "Clavier", "prix": 5000.0, "quantite": 2, "sousTotal": 10000.0 },
    { "id": 2, "productId": 2, "productName": "Souris",  "prix": 2500.0, "quantite": 3, "sousTotal": 7500.0 }
  ]
}
```

Le fichier `requests.http` contient toutes les requêtes, prêtes à lancer depuis IntelliJ.

## Lancer le projet

1. Démarrer MySQL (XAMPP, WAMP ou MySQL Server).
2. Si besoin, adapter `spring.datasource.username` et `spring.datasource.password` dans `src/main/resources/application.properties`.
3. Ouvrir le projet dans IntelliJ, puis lancer `DemoApplication`. Sinon, en ligne de commande : `mvn spring-boot:run`.
4. L'API est disponible sur `http://localhost:8080`.

## Tests

```bash
mvn test
```

Le test `DemoApplicationTests` déroule tout le parcours sur une base H2 en mémoire : création d'un client, refus d'un email en double et d'un email invalide, création de produits, commande avec calcul du total, baisse du stock, refus si le stock est insuffisant, annulation avec remise en stock, et réponse 404.
