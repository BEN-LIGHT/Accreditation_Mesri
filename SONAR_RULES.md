# Registre des corrections SonarQube

Ce document trace les anomalies SonarQube corrigées sur ce dépôt et les conventions à respecter
pour ne pas les réintroduire. Toute IA ou dev qui reprend ce code doit consulter ce fichier avant
de toucher aux fichiers listés ci-dessous.

> **Portée connue** : ce registre couvre les hash **H022 à H038** (session du 2026-07-13) et une
> deuxième vague sans hash, basée sur un export brut de règles Sonar (session du 2026-07-14).
> Les hash **H001 à H021** référencés dans un rapport `sonar.txt` externe n'ont **pas transité par
> cet assistant** — le H001 (`.collect(Collectors.toList())` → `.toList()`) et le H021 (generics
> bruts) ont été traités séparément dans l'historique de conversation, mais aucune trace de leur
> contenu ni de leur statut n'existe dans ce fichier.
>
> **⚠️ Correction (2026-07-14, après coup)** : un rapport de ~114 anomalies collé depuis l'UI
> SonarQube a été vérifié fichier par fichier avant application. Beaucoup de findings (imports
> inutilisés, `equals()`/`hashCode()` manquants, visibilité de champ, wrapper `@ApiResponses`,
> refactor `AuditLog*` vers `AuditLogFilterCriteria`) ne correspondaient à AUCUNE ligne du code lu
> à ce moment-là — **conclusion initiale erronée : "rapport obsolète/fantôme".** Correction : ces
> fichiers avaient déjà été corrigés, mais dans des **modifications non committées** présentes dans
> l'arbre de travail depuis avant cette session (44 fichiers + 2 nouveaux : `AuditLogFilterCriteria.java`,
> `backend/docs/SWAGGER_DOC.md`). Le rapport Sonar était donc globalement exact — c'est la lecture du
> disque (qui inclut le non-committé) qui a été mal interprétée comme "le code n'a jamais eu ce
> problème" au lieu de "le code a déjà été corrigé, juste pas encore commité". Ce travail non commité
> compile et passe les 38 tests (inclus dans tous les `mvn clean package` de cette session) : voir
> avec l'utilisateur avant de le committer (pas fait par cet assistant, auteur/contexte inconnu).
>
> **Leçon retenue** : `git status`/`git diff` AVANT de conclure qu'un finding Sonar est obsolète —
> une lecture de fichier seule ne dit pas si l'état vient d'un commit ou d'un non-committé en attente.
>
> **Blocage CI distinct (non résolu)** : le job GitLab `build-sonar` (stage propre à `main`, ajouté
> hors de ce dépôt de travail via un `.gitlab-ci.yml` différent sur `main`) exécute
> `mvn verify sonar:sonar -Dsonar.qualitygate.wait=true` avec un Quality Gate serveur exigeant
> (selon le commentaire du pipeline) ≥ 80 % de couverture sur le nouveau code. Le `pom.xml` de ce
> dépôt **ne contient aucun plugin `jacoco-maven-plugin`** : aucun rapport de couverture n'est donc
> jamais généré, et `sonar.coverage.jacoco.xmlReportPaths` pointe vers un fichier inexistant. C'est
> la cause la plus probable d'échec du job `build-sonar`, indépendamment du nombre d'anomalies de
> code corrigées. Non traité dans cette session (nécessite une décision produit : ajouter jacoco +
> écrire des tests pour atteindre 80 %, ou ajuster le Quality Gate côté serveur SonarQube).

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
| H037 | `@Transactional(rollbackFor=...)` incompatible avec l'usage réel de la méthode | `DocumentServiceImpl.java` | `rollbackFor` doit lister uniquement des exceptions **réellement levées dans le corps de la méthode annotée** ; sinon retirer l'attribut. Ne pas invoquer une méthode `@Transactional` du même bean via `this` — toujours via un champ `self` (pattern `self.xxx(...)`) pour que le proxy AOP s'applique. **Mise à jour 2026-07-14 (ter)** : `self` est passé par **paramètre de constructeur annoté `@Lazy`** depuis cette date (plus par field injection, voir section dédiée plus bas) |
| H038 | Paramètre de test `@TempDir` inutilisé | `FileManagerServiceTest.java` | Supprimer tout paramètre de test (`@TempDir`, mock, etc.) non référencé dans le corps — et son import associé |

## Session 2026-07-14 — vague sans hash (export brut Sonar, ~40 findings vérifiés un par un)

| Règle Sonar (résumé) | Fichier(s) | Convention à respecter désormais |
|-----------------------|------------|-----------------------------------|
| Constructeur privé manquant (classe utilitaire) | `EndpointConfig.java`, `EStatut.java`, `LoggerUtil.java`, `MapperUtil.java` | Toute classe avec uniquement des membres `static` doit être `final` + constructeur privé vide |
| Champ non `private` sur une entité `@OneToMany` | `SessionAccreditation.java` (`demandeAccreditations`) | Tout champ d'entité JPA doit être `private`, jamais package-private, même si `@Getter`/`@Setter` Lombok sont déjà présents |
| `.collect(Collectors.toList())` → `.toList()` (occurrences ratées lors de la passe H001) | `DemandeWorkflowController.java`, `PaiementController.java` | Rechercher `Collectors.toList` en **fully-qualified** (`java.util.stream.Collectors.toList()`) en plus de la forme importée — les deux formes existent dans ce dépôt |
| `Statut` référencé par une entité `Serializable` sans l'être elle-même (S1948) | `Statut.java` | Toute classe référencée en `@ManyToOne`/`@OneToOne` par `AbstractAuditingEntity` (qui implémente `Serializable`) doit elle-même `implements Serializable` — ne jamais marquer le champ `transient` à la place (perte silencieuse de données à la désérialisation) |
| Littéral dupliqué ≥ 3 fois (S1192) | 24 fichiers (`ArreteController`, `CommissaireExpertController`, `CritereEligibiliteController`, `PaiementController`, `PaiementService`, et 19 `*ServiceImpl` — voir git log du commit de cette session) | Extraire en `private static final String` nommé `CLE_xxx` (clé de `Map`/JSON) ou `ENTITE_xxx`/`MSG_xxx` (préfixe de message d'erreur `ErrorMessages.getResourceNotFoundMessage`). **Exception** : une valeur d'attribut d'annotation (`@RequestParam(value = "...")`) n'est pas comptée par Sonar dans ce rule — ne pas la remplacer par la constante, elle reste un littéral inline |

### Findings du même rapport trouvés "déjà corrigés" à la lecture — deux causes distinctes

**Cause A — déjà corrigés dans du non-committé** (voir l'alerte en tête de fichier). Concerne :
imports « inutilisés » sur `DocumentController`, `DossierSuiviController`, `SessionController`,
`TypeDocumentController`, `TypeNotificationController`, `TypeRechercheController`,
`DossierSuiviDTO`, `EtablissementDTO`, `TypeEtablissementDTO`, `TypeRechercheDTO`, `UserDTO`,
`Annee`, `Document`, `DossierSuivi`, `Etablissement`, `Promoteur`, `ResponsableEtablissement`,
`User`, `CommissaireExpertRepository`, `TypeDocumentRepository`, `NumeroAccreditationService`,
`SessionAccreditationService`, `TypeEtablissementService` ; `equals()`/`hashCode()` manquant sur
`Annee`, `Equipe`, `Etablissement`, `ResponsableEtablissement`, et d'autres entités ; champs
`@OneToMany` non privés sur `Annee` ; wrapper `@ApiResponses` sur `PromoteurController` ; refactor
`AuditLogController`/`AuditLogRepository`/`AuditLogService`/`AuditLogServiceImpl` pour regrouper 7
paramètres dans le nouveau record `AuditLogFilterCriteria` (S107 "trop de paramètres"). **Ces
findings sont réels et l'action attendue (visible dans le diff non committé) est correcte** — il
reste juste à committer ce travail (décision utilisateur, pas prise dans cette session).

**Cause B — réellement inapplicables**, y compris après prise en compte du non-committé :
renommage `IdTypeNotification`/`IdTypeRecherche` (déjà `idTypeNotification`/`idTypeRecherche` même
dans le dernier commit) ; wildcards génériques sur `CommissaireExpertController` (aucun présent,
committé ou non) ; champ `workflowService` inutilisé sur `PaiementController` (n'existe pas) ; code
commenté dans `DemandeWorkflow.java` (aucun, reconfirmé le 2026-07-14 ter — voir section dédiée) ;
renommage de variable locale sur `DemandeAccreditationService`, `DossierSuiviService`, `EtablissementService`,
`PromoteurService`, `TypeDemandeService` (ce sont des **interfaces**, aucun corps de méthode) ;
complexité cognitive 25→15 sur `DemandeWorkflowService` (déjà décomposée en méthodes privées).

## Conventions transverses (déjà en place, à ne pas casser)

- **Java 21 / Spring Boot 3.3** : `switch` avec flèche, `record`, Text Blocks sont la norme sur ce
  dépôt — ne pas revenir à la syntaxe pré-Java 14/16 lors de futures modifications.
- **Transactions** : tout appel à une méthode `@Transactional` du même bean passe par un champ
  `self`, jamais par `this.methode()`. Depuis le 2026-07-14 (ter), `self` est injecté via un
  **paramètre de constructeur annoté `@Lazy`** (`@Autowired public XxxServiceImpl(..., @Lazy
  XxxService self) { ... }`), plus par field injection (voir `AffectationDossierServiceImpl`,
  `DocumentServiceImpl`) — `@Lazy` fonctionne aussi bien sur un paramètre de constructeur que sur
  un champ pour casser le cycle de création du bean proxy, donc plus besoin de field injection.
- **Config externalisée** : toute valeur métier « en dur » (URI publique, taille max, origine CORS,
  etc.) doit être un champ `@ConfigurationProperties`/`@Value` avec une entrée correspondante dans
  `application.yml` (convention `${VAR_ENV:valeur-par-defaut}`), jamais une constante statique.
- **Exceptions** : ne jamais lever `RuntimeException`/`Exception` nus — utiliser une exception du
  package `univ.gov.campusfaso.dgri_accreditation.exceptions` ou, à défaut, `IllegalStateException`
  / `IllegalArgumentException` de la JDK.

## Session 2026-07-14 (bis) — nouvel export collé (14 findings, tous vérifiés fichier par fichier)

| Règle Sonar (résumé) | Fichier(s) | Statut | Convention / correction appliquée |
|-----------------------|------------|--------|-----------------------------------|
| Littéral dupliqué → utiliser la constante déjà définie | `CommissaireExpertController.java` (`countBySpecialite`) | **Corrigé** | `response.put("specialite", ...)` / `.put("count", ...)` → `KEY_SPECIALITE` / `KEY_COUNT` (constantes déjà déclarées mais pas utilisées à cet endroit précis) |
| Littéral dupliqué ≥ 3 fois (S1192) : `"message"` (5×), `"dateEnvoi"` (3×), `"idDemande"` (3×), `"typeLibelle"` (3×) | `NotificationController.java` | **Corrigé** | Constantes `CLE_MESSAGE`, `CLE_DATE_ENVOI`, `CLE_ID_DEMANDE`, `CLE_TYPE_LIBELLE` ajoutées en tête de classe, réutilisées dans les 3 builders de liste (mes-notifications / -commissaire / -agent) ET dans `testEmail` (même literal `"message"`, contexte différent mais valeur identique) |
| Champ non-static référencé par une entité `Serializable` doit lui-même être `Serializable` (S1948) | `DonneeDynamiqueValeur.java` → champ `template` de type `DonneeDynamiqueTemplate` | **Corrigé** | `DonneeDynamiqueTemplate implements Serializable` ajouté (même cause que `Statut.java` déjà traité : `DonneeDynamiqueValeur extends AbstractAuditingEntity implements Serializable`). **Ne jamais** marquer `transient` à la place (cf. règle transverse déjà établie) |
| Littéral dupliqué 5× `"Demande "` | `DemandeAccreditationServiceImpl.java` | **Corrigé** | Constante `ENTITE_DEMANDE = "Demande "` ajoutée, remplace les 5 appels `ErrorMessages.getResourceNotFoundMessage("Demande ", ...)` (mêmes conventions que `ENTITE_DOCUMENT` sur `DocumentServiceImpl`, etc.) |
| Renommer variable locale pour respecter `^[a-z][a-zA-Z0-9]*$` | `DemandeAccreditationService.java`, `DossierSuiviService.java`, `EtablissementService.java`, `PromoteurService.java`, `TypeDemandeService.java` | **Corrigé — correction d'une conclusion erronée de la session précédente** | ⚠️ Le registre indiquait précédemment "ce sont des interfaces, aucun corps de méthode" → **faux** : la règle S117 s'applique aussi aux **noms de paramètres** de méthodes d'interface (pas seulement aux variables locales dans un corps). Chaque interface avait un paramètre `create(XxxDTO XxxDTO)` nommé comme son type (PascalCase). Renommé en camelCase (`demandeAccreditationDTO`, `dossierSuiviDTO`, `etablissementDTO`, `promoteurDTO`, `typeDemandeDTO`). Les classes `*ServiceImpl` correspondantes utilisaient déjà des noms de paramètres corrects (Java n'exige pas la cohérence de nom entre interface et implémentation) |
| Cognitive Complexity 25 → 15 max | `DemandeWorkflowService.java` — méthode `mettreAJourBrouillon` | **Corrigé** | La méthode empilait ~20 `if (champ != null)` séquentiels (promoteur + établissement) + 2 `&&`, dépassant le seuil. Extraite en deux méthodes privées `appliquerChampsPromoteur(...)` et `appliquerChampsEtablissement(...)` (même pattern que H035 : sortir le bloc conditionnel dense dans une méthode dédiée). Complexité de la méthode appelante ramenée à ~4 |
| Field injection → constructeur | `AffectationDossierServiceImpl.java`, `DocumentServiceImpl.java` | **Confirmé inapplicable à l'époque (déjà documenté)** | Toujours le pattern intentionnel `self` `@Lazy` (voir H037 et section Cause B ci-dessus) — vérifié à nouveau, aucune régression, ne pas toucher. **Depuis remplacé par une vraie correction, voir section 2026-07-14 (ter) ci-dessous** |
| Bloc de code commenté à supprimer | `DemandeWorkflow.java` | **Confirmé inapplicable (déjà documenté)** | Aucune ligne commentée dans le fichier actuel — finding fantôme, cf. Cause B |

## Session 2026-07-14 (ter) — même 3 findings re-soumis par l'utilisateur, un a une vraie correction

| Règle Sonar (résumé) | Fichier(s) | Statut | Détail |
|-----------------------|------------|--------|--------|
| Remove this field injection and use constructor injection instead | `AffectationDossierServiceImpl.java`, `DocumentServiceImpl.java` | **Corrigé cette fois** | Les deux sessions précédentes avaient classé ce finding "inapplicable" car le champ `self` doit rester `@Lazy` pour casser le cycle de création du bean proxy, et la field injection semblait être le seul moyen. **Correction** : Spring accepte `@Lazy` sur un **paramètre de constructeur**, pas seulement sur un champ. Retiré `@RequiredArgsConstructor` (Lombok) des deux classes, ajouté un constructeur explicite `@Autowired` listant tous les champs + `@Lazy XxxService self` en dernier paramètre. Comportement runtime identique (mêmes 38 tests verts, y compris `DgriAccreditationApplicationTests` qui charge tout le contexte Spring et aurait échoué en cas de cycle non résolu). **Nouvelle convention** : ne plus utiliser `@Autowired @Lazy private XxxService self;` (field injection) sur un futur bean auto-référent — toujours passer `@Lazy` en paramètre de constructeur à la place |
| This block of commented-out lines of code should be removed | `DemandeWorkflow.java` | **Reconfirmé inapplicable** | Re-relu ligne par ligne + `git diff`/`git log` sur le fichier : aucune ligne commentée n'existe dans le fichier committé actuel (75 lignes, uniquement des commentaires explicatifs Javadoc/inline normaux). Finding fantôme persistant dans l'export Sonar de l'utilisateur — probablement un résidu d'une version antérieure scannée. Rien à corriger tant qu'aucune ligne de code réelle n'apparaît commentée |

## Session 2026-07-15 — S2699 "Add at least one assertion" + S5976 (tests dupliqués → paramétrer)

Nouveau type de finding : cette fois sur les fichiers de **test** (ajoutés lors de la campagne de
couverture JaCoCo des sessions précédentes), pas sur le code de production. Règle S2699 déclenchée
par des tests écrits pour vérifier « aucune exception n'est levée » sans jamais poser d'assertion
formelle (juste un commentaire du type `// Pas d'exception : simple no-op.`).

| Règle Sonar | Fichier(s) | Statut | Correction appliquée |
|---|---|---|---|
| S2699 — Add at least one assertion to this test case | `FileManagerServiceImplTest.java` (`delete_referenceNulle_neFaitRien`, `delete_fichierAbsent_neLanceRien`) | **Corrigé** | `assertThatCode(() -> ...).doesNotThrowAnyException()` remplace l'appel nu |
| S2699 | `NotificationSseServiceTest.java` (`pousser_canalInconnu_neFaitRien`) | **Corrigé** | Idem + assertion complémentaire `assertThat(emitters()).doesNotContainKey(...)` pour vérifier réellement le comportement "silencieux" plutôt que la seule absence d'exception |
| S2699 | `EmailServiceImplTest.java` (`init_sansMailSender_neLancePasException`, `init_avecMailSender_neLancePasException`, `sendEmail_mailSenderNull_neSendPas`, `sendHtmlEmail_mailSenderNull_neSendPas`) | **Corrigé** | `assertThatCode(...).doesNotThrowAnyException()` — `init()` ne fait qu'un `log.warn`, aucun état observable autre que l'absence d'exception |
| S5976 — Test cases dupliqués à paramétrer | `ArreteControllerTest.java` (`telechargerPdf_numeroInconnu_retourne404` + `telechargerPdf_fichierIntrouvableSurDisque_retourne404`) | **Corrigé** | Fusionnés en un seul `@ParameterizedTest` + `@MethodSource("casPdfIntrouvable")` (`telechargerPdf_pdfIntrouvable_retourne404`). `unArrete(...)` rendu `static` pour être utilisable depuis la `@MethodSource` (obligatoirement statique en lifecycle `PER_METHOD` par défaut) |

**Convention à respecter désormais** : pour un test qui vérifie explicitement « aucune exception
n'est levée » sur un appel `void`, ne jamais se contenter d'appeler la méthode nue avec un
commentaire — toujours envelopper dans `assertThatCode(() -> ...).doesNotThrowAnyException()`
(AssertJ), qui est reconnu comme une assertion formelle par Sonar (S2699) contrairement à un simple
commentaire. Quand c'est possible, ajouter une assertion complémentaire sur un effet observable
(état d'une collection, absence d'appel `verify(mock, never())`, etc.) plutôt que de s'arrêter à
l'absence d'exception.

Vérifié par compilation + exécution ciblée (`mvn -o test -Dtest=FileManagerServiceImplTest,
NotificationSseServiceTest,EmailServiceImplTest,ArreteControllerTest`) : les 4 classes passent
(exit 0), aucune régression.

## Session 2026-07-15 (bis) — S5852 (ReDoS) + S4502 (CSRF hotspot) sur le code de production

Export Sonar (Quality Gate en échec) collé par l'utilisateur, 3 hotspots pointés :

| Règle Sonar | Fichier(s) | Statut | Détail / correction |
|---|---|---|---|
| S5852 — regex vulnérable au backtracking polynomial (ReDoS) | `FileManagerServiceImpl.java` — `toPublicUrl` (`replaceAll("/+$", "")`) + `sanitizeSubdirectory` (`replaceAll("^/+", "")` **et** `replaceAll("/+$", "")`) | **Corrigé** | Les 3 regex à quantificateur `+` remplacées par deux helpers sans regex, `stripLeadingSlashes` / `stripTrailingSlashes` (simple scan de caractères). Comportement strictement identique (42 tests `FileManagerServiceImplTest` verts, dont le cas qui vérifie le retrait tête/fin ET la conservation des `//` internes). Avantage annexe : plus de compilation d'un `Pattern` à chaque appel. ⚠️ L'utilisateur n'avait collé que 2 des 3 occurrences ; la 3ᵉ (`^/+`) aurait aussi été signalée — toujours grep l'ensemble du fichier avant de conclure. **Le 3ᵉ `replaceAll("[^a-zA-Z0-9/_-]", "_")` est laissé tel quel** : une classe de caractères négée sans quantificateur ambigu est linéaire, S5852 ne la signale pas. |
| S4502 — désactivation de la protection CSRF (**Security Hotspot**) | `SecurityConfig.java` (`.csrf(AbstractHttpConfigurer::disable)`) | **Volontairement conservé + justifié** | ⚠️ **Ne PAS activer CSRF** : l'API est 100 % stateless (`SessionCreationPolicy.STATELESS`) et s'authentifie uniquement par JWT Bearer dans l'en-tête `Authorization`, jamais par cookie de session. La CSRF exploite l'envoi auto de cookies par le navigateur → sans objet ici, et l'activer casserait le frontend (token CSRF requis sur chaque POST/PUT). Ajout d'un commentaire de justification au-dessus de la ligne. **Un hotspot Sonar ne se « corrige » pas par le code** : il doit être marqué « Safe / Reviewed » dans l'UI SonarQube (Security Hotspots → ce hotspot → Review → Safe). Les hotspots sont comptés séparément des *issues* : ils n'entrent pas dans la condition « New issues > 0 » du Quality Gate. |

**Note sur le Quality Gate (capture du 2026-07-15)** : la condition en échec est « **New issues (93) is greater than 0** ». Ces 93 sont des *issues* (code smells/bugs), **distinctes** des Security Hotspots ci-dessus. Corriger les 3 hotspots ne fait pas passer la gate à lui seul ; il faut traiter les 93 issues (export complet nécessaire) et/ou la couverture. À demander à l'utilisateur : coller l'export complet des 93 issues, ou ajuster le seuil côté serveur SonarQube.

**Convention** : ne jamais utiliser de regex à quantificateur (`+`, `*`, `{n,}`) pour un simple
strip de caractères en tête/fin — préférer un scan `charAt` (helpers `stripLeadingSlashes`/
`stripTrailingSlashes` déjà disponibles sur `FileManagerServiceImpl`). Ne jamais « corriger » un
hotspot CSRF en activant CSRF sur une API stateless JWT : le marquer Safe dans l'UI.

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
5. **Toujours relire le fichier cible avant d'appliquer un finding collé, ET vérifier `git status`/
   `git diff` sur ce fichier.** Un finding qui ne correspond à aucune ligne du fichier sur disque peut
   avoir deux causes très différentes : (a) le rapport est réellement obsolète, ou (b) le fichier a
   déjà été corrigé mais dans une modification **non committée** (`git diff <fichier>` le révèle tout
   de suite). Ne conclure "finding obsolète" qu'après avoir vérifié qu'aucune modification non
   committée ne l'explique déjà — sinon le signaler à l'utilisateur comme "déjà corrigé, à committer"
   plutôt que de l'écarter silencieusement (cf. section 2026-07-14 : erreur commise une première fois
   dans cette session même).
