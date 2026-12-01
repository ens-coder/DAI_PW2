# AMP - Auction Message Protocol

## Aperçu

Le protocole AMP (Auction Message Protocol) permet à des joueurs, chacun avec un nom unique, de participer à des enchères dirigées par un serveur.

Le serveur met en vente un objet par round - chaque joueur propose un montant sans voir les offres des autres - à la fin du round, le serveur annonce le plus offrant à tous les joueurs.

## Protocole de transport

Le protocole AMP utilise TCP, en effet:

- aucune offre n'est perdue (indispensable pour une enchère)
- les messages arrivent dans l'ordre où ils ont été envoyés (les offres d'un joueur sont traitées dans l'ordre où il les a envoyées)
- la connexion reste ouverte pendant toute la vente : le serveur peut ainsi envoyer `ROUND`, `RESULT` et `END` à chaque joueur au moment voulu, sans que le client les demande


Le serveur écoute par défaut sur le port 6436. Un autre port peut être choisi au démarrage, et le client doit alors utiliser le même.

Chaque message est une ligne de texte UTF-8 terminée par `\n`. Les paramètres sont séparés par un espace, et seul le dernier peut en contenir (le nom d'objet de `ROUND`). Montants et prix sont des entiers ≥ 0. Les mots-clés sont en majuscules, sensibles à la casse.

La liste des joueurs est fixée au démarrage du serveur. Les noms sont uniques et sans espace, et l'ordre de la liste départage les égalités. Le serveur accepte autant de connexions qu'il y a de joueurs. Une connexion supplémentaire est refusée, sans message du protocole.

Le client parle en premier, avec `JOIN`. Le serveur vérifie que le nom est dans la liste et libre. La vente commence quand tous les joueurs ont rejoint.

Les objets sont vendus un par round. Le serveur envoie `ROUND` à tous, et le round se termine quand chaque joueur a fait une offre, ou à la fin de sa durée (30 s par défaut, réglable au démarrage). Le serveur envoie alors `RESULT` à tous, puis passe au round suivant. Faire une offre n'est pas obligatoire. Après le dernier round, il envoie `END` puis ferme les connexions.

Un message inconnu, ou dont un paramètre manque ou est invalide, reçoit `ERROR -1`. Un message valide autre que `JOIN` envoyé avant d'avoir rejoint reçoit `ERROR -2`. Dans les deux cas, la connexion reste ouverte.

Si un client ferme sa connexion, le serveur ne lui envoie plus rien. Son nom reste réservé et son offre en cours est conservée.


| Code | Signification |
|---|---|
| `-1` | Message inconnu, ou paramètre manquant ou invalide |
| `-2` | Le client n'a pas encore rejoint |
| `1` | Le nom est déjà utilisé |
| `2` | Ce client a déjà rejoint |
| `3` | Le nom ne figure pas dans la liste des joueurs |
| `4` | Aucun round n'est en cours |
| `5` | L'offre est inférieure au prix de base |

## Messages

### Rejoindre la vente

Le client demande à rejoindre la vente sous un nom.

#### Requête

```text
JOIN <name>
```

- `name` : le nom du joueur, un mot sans espace, présent dans la liste des joueurs du serveur

#### Réponse

- `OK` : le client a rejoint la vente
- `ERROR <code>` : le client n'a pas rejoint. Codes : `1`, `2`, `3`

Le serveur vérifie les codes dans l'ordre `2`, `3`, `1`, et répond le premier qui s'applique.



### Message inconnu ou invalide

Le serveur répond à tout message qu'il ne peut pas traiter.

#### Réponse

- `ERROR -1` : le message est inconnu, ou un paramètre manque ou est invalide
- `ERROR -2` : le message est valide, mais le client n'a pas encore rejoint

La connexion reste ouverte dans les deux cas.

### Annoncer un round

Le serveur annonce un nouveau round à tous les joueurs connectés.

#### Requête

```text
ROUND <basePrice> <item>
```

- `basePrice` : le prix de base
- `item` : le nom de l'objet

#### Réponse

Aucune.

### Faire une offre

Le client propose un montant pour l'objet du round en cours.

#### Requête

```text
BID <amount>
```

- `amount` : le montant proposé

#### Réponse

- `OK` : l'offre est enregistrée. Si le joueur avait déjà fait une offre plus haute, celle-ci est conservée
- `ERROR <code>` : l'offre n'est pas enregistrée. Codes : `4`, `5`

Le serveur vérifie les codes dans l'ordre `4`, `5`.

### Annoncer le résultat

Le serveur annonce la fin du round à tous les joueurs connectés.

#### Requête

```text
RESULT <winner> <amount>
RESULT NONE
```

- `winner` : le nom du plus offrant
- `amount` : son offre
- `NONE` : aucune offre n'a été enregistrée ; l'objet n'est pas vendu

En cas d'égalité, le gagnant est celui qui figure en premier dans la liste des joueurs du serveur.
#### Réponse

Aucune.

### Fin de la vente

Le serveur annonce à tous les joueurs connectés que tous les objets ont été mis en vente.

#### Requête

```text
END
```

#### Réponse

Aucune.


## Exemples

### Exemple fonctionnel


```mermaid
sequenceDiagram
    title Enchère - cas fonctionnel
    autonumber
    participant C as Client (×N)
    participant S as Serveur

    C->>S: JOIN alice
    S-->>C: OK
    Note over S: attend que tous les joueurs<br/>de la liste aient rejoint

    loop pour chaque objet mis en vente
        S-->>C: ROUND #lt;basePrice#gt; #lt;item#gt;
        Note over C,S: envoyé à tous les clients
        loop jusqu'à ce que chaque joueur ait misé, au plus la durée d'un round
            C->>S: BID #lt;amount#gt;
            S-->>C: OK
        end
        Note over S: seule la plus haute offre<br/>de chaque client est conservée
        S-->>C: RESULT #lt;winner#gt; #lt;amount#gt;
        Note over C,S: envoyé à tous les clients
    end

    S-->>C: END
    Note over C,S: envoyé à tous les clients,<br/>puis connexion fermée par le serveur
```

### Round sans offre

```mermaid
sequenceDiagram
    title Enchère - personne ne fait d'offre
    autonumber
    participant C as Client (×N)
    participant S as Serveur

    S-->>C: ROUND 300 PS5
    Note over S: durée du round écoulée sans offre
    S-->>C: RESULT NONE
    Note over C,S: objet non vendu,<br/>le round suivant commence
    S-->>C: ROUND 20 chemise à carreaux
```

### Erreurs à la connexion

```mermaid
sequenceDiagram
    title Enchère - nom déjà utilisé ou non autorisé
    autonumber
    participant C as Client
    participant S as Serveur

    C->>S: JOIN alice
    S-->>C: ERROR 1
    Note over S: nom déjà utilisé
    C->>S: JOIN eve
    S-->>C: ERROR 3
    Note over S: nom absent de la liste des joueurs
    C->>S: JOIN bob
    S-->>C: OK
```

### Erreurs sur les offres

```mermaid
sequenceDiagram
    title Enchère - offre trop basse, puis hors round
    autonumber
    participant C as Client
    participant S as Serveur

    S-->>C: ROUND 100 vase ancien
    C->>S: BID 50
    S-->>C: ERROR 5
    Note over S: inférieure au prix de base,<br/>non enregistrée
    C->>S: BID 110
    S-->>C: OK

    S-->>C: RESULT alice 110
    C->>S: BID 200
    S-->>C: ERROR 4
    Note over S: aucun round en cours
```

### Client en trop

```mermaid
sequenceDiagram
    title Enchère - connexion en trop
    autonumber
    participant Z as Client en trop
    participant S as Serveur

    Note over S: autant de connexions acceptées<br/>que de joueurs dans la liste
    Z-xS: ouverture de la connexion TCP
    Note over Z,S: connexion refusée par le système,<br/>aucun message AMP échangé
```

### Message avant de rejoindre, et message inconnu

```mermaid
sequenceDiagram
    title Enchère - message au mauvais moment ou inconnu
    autonumber
    participant C as Client
    participant S as Serveur

    C->>S: BID 100
    S-->>C: ERROR -2
    Note over S: client pas encore rejoint
    C->>S: HELLO
    S-->>C: ERROR -1
    Note over S: message inconnu,<br/>la connexion reste ouverte
    C->>S: JOIN alice
    S-->>C: OK
```