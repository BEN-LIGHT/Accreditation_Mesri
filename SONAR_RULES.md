# Registre des corrections SonarQube

Ce document trace les anomalies SonarQube corrigées sur ce dépôt et les conventions à respecter
pour ne pas les réintroduire. Toute IA ou dev qui reprend ce code doit consulter ce fichier avant
de toucher aux fichiers listés ci-dessous.

> **Portée connue** : ce registre couvre les hash **H022 à H038**, traités et vérifiés dans le
> code actuel (session du 2026-07-13). Les hash **H001 à H021** référencés dans un rapport
> `sonar.txt` externe n'ont **pas transité par cet assistant** — aucune trace de leur contenu ni
> de leur statut n'existe dans cet historique. Avant de les déclarer corrigés, relancer une analyse
> Sonar fraîche (SonarQube/SonarCloud n'est pas connecté à cet environnement : pas de
> `sonar-project.properties`, pas de plugin `sonar-maven-plugin` dans le `pom.xml`).

## Règles corrigées et convention à respecter

| Hash | Règle Sonar (résumé) | Fichier(s) | Convention à respecter désormais |
|------|----------------------|------------|-----------------------------------|
| H022 | Fusionner les labels `switch` dupliqués | `FasoArzekaHttpClient.java` | Utiliser `switch` moderne (`case A, B ->`) plutôt que labels empilés avec `:` |
| H023 | `StringBuilder.length() > 0` → `isEmpty()` | `ArreteService.java` | Toujours `!sb.isEmpty()` / `sb.isEmpty()`, jamais `length() > 0` |
| H024 | `eq(...)` Mockito superflu | `PromoteurControllerTest.java` | Ne pas wrapper un argument unique dans `eq()` si aucun autre matcher n'est utilisé dans le même appel |
| H025 | `try` imbriqué à extraire | `AuditAspect.java` | Un `try` imbriqué dans un autre `try` doit être extrait en méthode privée dédiée |
| H026 | URI hardcodée à externaliser | `FileStorageProperties.java`, `FileStorageConfig.java`, `FileManagerServiceImpl.java` | Toute constante d'URI/chemin public doit être un champ `@ConfigurationProperties`, jamais un `public static final String` |
| H027 | Overflow potentiel sur multiplication `int`→`long` | `FileStorageProperties.java` | Toujours caster explicitement un opérande en `L` si le résultat est affecté à un `long` |
| H028 | Caractère BOM `﻿` littéral non échappé | `DemandeAccredidationController.java` | Toujours écrire `'﻿'` en échappement Unicode, jamais coller le caractère invisible réel dans le source |
| H029 | Champs privés inutilisés | *(déjà absents du code au moment du contrôle — finding obsolète)* | — |
| H030 | Concaténation de String → Text Block | `NotificationController.java` | Corps de texte multi-ligne en Java 21 : Text Block `"""..."""`, pas de `+` |
| H031 | `Function<T, Boolean>` → `Predicate<T>` | `CritereEligibiliteService.java` | Ne jamais utiliser `Function<T, Boolean>` : utiliser `Predicate<T>` et `.test(x)` |
| H032 | Classe DTO immuable → `record` | `CritereEligibiliteService.java` (`RapportEligibilite`) | Toute classe finale avec champs `final` + accesseurs simples doit être un `record` (attention : les accesseurs deviennent `champ()`, pas `getChamp()` — vérifier les appelants avant conversion) |
| H033 | `throw new RuntimeException(...)` générique | `EmailServiceImpl.java` | Ne jamais lever `RuntimeException`/`Exception` bruts : utiliser `IllegalStateException` (échec technique/infra) ou une exception métier dédiée du package `exceptions/` |
| H034 | Ternaire imbriqué | `GlobalExceptionHandler.java` | Un ternaire dans une branche d'un autre ternaire doit être extrait dans une variable intermédiaire nommée |
| H035 | Plus d'un `break`/`continue` par boucle | `DemandeWorkflowService.java` | Si une boucle a besoin de plusieurs points de sortie anticipée, extraire le corps de boucle en méthode privée et utiliser `return` |
| H036 | CORS `allowedOrigins("*")` non sécurisé | `SecurityConfig.java`, `application.yml` | Ne jamais mettre `*` en origine CORS : externaliser via `app.cors.allowed-origins` (property + `@Value`), liste explicite de domaines |
| H037 | `@Transactional(rollbackFor=...)` incompatible avec l'usage réel de la méthode | `DocumentServiceImpl.java` | `rollbackFor` doit lister uniquement des exceptions **réellement levées dans le corps de la méthode annotée** ; sinon retirer l'attribut. Ne pas invoquer une méthode `@Transactional` du même bean via `this` — toujours via un champ auto-injecté `@Lazy` (pattern `self.xxx(...)`) pour que le proxy AOP s'applique |
| H038 | Paramètre de test `@TempDir` inutilisé | `FileManagerServiceTest.java` | Supprimer tout paramètre de test (`@TempDir`, mock, etc.) non référencé dans le corps — et son import associé |

## Conventions transverses (déjà en place, à ne pas casser)

- **Java 21 / Spring Boot 3.3** : `switch` avec flèche, `record`, Text Blocks sont la norme sur ce
  dépôt — ne pas revenir à la syntaxe pré-Java 14/16 lors de futures modifications.
- **Transactions** : tout appel à une méthode `@Transactional` du même bean passe par un champ
  injecté en `@Lazy` (voir `DocumentServiceImpl.self`), jamais par `this.methode()`.
- **Config externalisée** : toute valeur métier « en dur » (URI publique, taille max, origine CORS,
  etc.) doit être un champ `@ConfigurationProperties`/`@Value` avec une entrée correspondante dans
  `application.yml` (convention `${VAR_ENV:valeur-par-defaut}`), jamais une constante statique.
- **Exceptions** : ne jamais lever `RuntimeException`/`Exception` nus — utiliser une exception du
  package `univ.gov.campusfaso.dgri_accreditation.exceptions` ou, à défaut, `IllegalStateException`
  / `IllegalArgumentException` de la JDK.

## Procédure avant toute nouvelle correction Sonar

1. Vérifier dans le tableau ci-dessus si le fichier concerné a déjà une convention documentée.
2. Ne jamais réintroduire un pattern listé comme corrigé (ex. `Function<T, Boolean>`, CORS `"*"`,
   `RuntimeException` générique, ternaire imbriqué, `try` imbriqué, `switch` à labels empilés).
3. Si une correction touche un fichier déjà listé ici, mettre à jour la ligne correspondante après
   modification (ne pas dupliquer l'entrée).
4. Ce dépôt n'a pas de scanner Sonar connecté (`pom.xml` sans `sonar-maven-plugin`, pas de
   `sonar-project.properties`) : la seule source de vérité pour un nouveau rapport est un export
   manuel `sonar.txt` fourni explicitement — ne jamais prétendre avoir « relancé Sonar » sans un
   accès réel à un serveur SonarQube/SonarCloud.
