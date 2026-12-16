# Scrum v1

**Projekt:** Stroski (spremljanje stroškov)
**Repozitorij:** https://github.com/Ana314159/Stroski
**GitHub projekt / agilna tabla:** https://github.com/users/Ana314159/projects/1
**Člani skupine:** Jakob Strmčnik, Ana Dušak, Kaja Bohorč

---

## 1. Izbrana uporabniška zgodba

> Kot uporabnik želim pregledovati statistične analize svoje porabe za različna časovna obdobja ter primerjati porabo med kategorijami in meseci, da lahko prepoznam svoje finančne navade.

Glavni Issue: [#27 Pregled statističnih analiz porabe](https://github.com/Ana314159/Stroski/issues/27)

### Sprejemni kriteriji

| # | Kriterij |
|---|---|
| 1 | Uporabnik lahko izbere časovno obdobje analize (tekoči mesec, zadnji 3 meseci, tekoče leto, poljuben razpon datumov). |
| 2 | Za izbrano obdobje aplikacija prikaže skupno porabo, povprečno dnevno porabo in število transakcij. |
| 3 | Aplikacija prikaže razčlenitev porabe po kategorijah (znesek in odstotni delež) v tabeli in grafu. |
| 4 | Uporabnik lahko primerja porabo dveh ali več mesecev; prikaz vključuje absolutno in odstotno razliko. |
| 5 | Uporabnik lahko primerja porabo med izbranimi kategorijami v izbranem obdobju. |
| 6 | Če za izbrano obdobje ni podatkov, aplikacija prikaže razumljivo sporočilo namesto praznega ali napačnega prikaza. |
| 7 | Prikazani zneski se ujemajo z vsoto vnesenih transakcij. |
| 8 | Sprememba obdobja ali primerjave se upošteva brez ponovnega nalaganja celotne strani; odziv je do 2 sekundi pri običajni količini podatkov. |

---

## 2. Ocena specifikacije po okvirju EPIC

Izbrani dimenziji: **Expressive (E)** in **Precise (P)**

Lestvica: 1 = sploh se ne strinjam, 2 = ne strinjam se, 3 = niti se strinjam niti se ne strinjam, 4 = strinjam se, 5 = popolnoma se strinjam.

> Ocene vpišite ročno. Vsak član oceni samostojno, nato skupaj določite končno oceno in jo kratko utemeljite.

### Expressive (E)

| Kriterij | Jakob | Član 2 | Član 3 | Končna ocena | Utemeljitev |
|---|---|---|---|---|---|
| E1.1 Explicit Clarification-Seeking | | | | | |
| E1.2 Quantified / Measurable Requirements | | | | | |
| E1.3 Bounded Vocabulary & Enumerated Definitions | | | | | |
| E1.4 Normative & Structural Consistency | | | | | |
| E1.5 Explicit Scope & Verification Boundaries | | | | | |
| E2.1 Atomic Functional & Behavioral Statements | | | | | |
| E2.2 Singular Architecture & Design Facts | | | | | |
| E2.3 Isolated Risk, Assumption, Edge-Case & Constraint Entries | | | | | |
| E2.4 Singular Definitional, Scenario & Relational Statements | | | | | |
| E2.5 Singular Security & Privacy Properties | | | | | |
| E3.1 Verification Criteria & Measurable Outcomes | | | | | |
| E3.2 Verification Scenarios & Validation Methods | | | | | |
| E3.3 Comprehensive Verification Coverage | | | | | |
| E3.4 Verification Completion & Readiness | | | | | |

### Precise (P)

| Kriterij | Jakob | Član 2 | Član 3 | Končna ocena | Utemeljitev |
|---|---|---|---|---|---|
| P1.1 Declared Assumptions & Dependencies | | | | | |
| P1.2 Explicit Constraint & Scope Boundaries | | | | | |
| P1.3 Requirement/Task-Level Dependency & Risk Traceability | | | | | |
| P1.4 Dependency Verification & Failure-Mode Handling | | | | | |
| P2.1 Functional and User Requirement Coverage | | | | | |
| P2.2 Exceptional Behavior & Scope Definition | | | | | |
| P2.3 Technical, Operational & Quality Constraints | | | | | |
| P2.4 Dependency & Delivery Planning | | | | | |
| P2.5 Specification Completeness Management | | | | | |

### Povzetek ocene

_<2–4 stavki: kje je specifikacija močna, kje šibka in kaj ste zaradi tega popravili ali dopolnili.>_

---

## 3. Planning poker

Zahtevnost je izražena v **story points** (zaporedje 1, 2, 3, 5, 8, 13). Vsak član je skrito izbral oceno, nato smo jih primerjali. Pri večjih razlikah smo ocene utemeljili in glasovali znova.

Ocene so zapisane v tabeli nalog (poglavje 4) in v polju **Story points** v GitHub projektu.

---

## 4. Naloge (GitHub Issues)

| # | Naloga | Issue | Odgovorni | Zahtevnost (SP) | Stanje |
|---|---|---|---|---|---|
| 1 | Podatkovni model in poizvedbe za agregacijo porabe | [#28](https://github.com/Ana314159/Stroski/issues/28) | Jakob | 3 | Done |
| 2 | Zaledni API za statistiko porabe v izbranem obdobju | [#29](https://github.com/Ana314159/Stroski/issues/29) | Jakob | 2 | Done |
| 3 | UI: izbirnik časovnega obdobja in prikaz skupnih številk | [#30](https://github.com/Ana314159/Stroski/issues/30) | Jakob | 5 | Done |
| 4 | UI: razčlenitev porabe po kategorijah (tabela in graf) | [#31](https://github.com/Ana314159/Stroski/issues/31) | _<član>_ | _ | ToDo |
| 5 | Zaledni API za primerjavo mesecev in kategorij | [#32](https://github.com/Ana314159/Stroski/issues/32) | _<član>_ | _ | ToDo |
| 6 | UI: primerjava mesecev in kategorij | [#33](https://github.com/Ana314159/Stroski/issues/33) | _<član>_ | _ | ToDo |
| 7 | Obravnava praznih stanj in robnih primerov | [#34](https://github.com/Ana314159/Stroski/issues/34) | _<član>_ | _ | ToDo |
| 8 | Testiranje in preverjanje sprejemnih kriterijev | [#35](https://github.com/Ana314159/Stroski/issues/35) | _<član>_ | _ | ToDo |

Pull Requesti: [#36](https://github.com/Ana314159/Stroski/pull/36) (naloga 1), [#37](https://github.com/Ana314159/Stroski/pull/37) (naloga 2), [#38](https://github.com/Ana314159/Stroski/pull/38) (naloga 1)

---

## 5. Podrobnosti implementacije

### Naloga 1: Podatkovni model in poizvedbe za agregacijo porabe (#28)

V `StrosekRepository` so dodane tri JPQL poizvedbe, ki filtrirajo po uporabniku in obdobju (začetni in končni datum sta vključena): povzetek obdobja, vsote po kategorijah in vsote po mesecih. `StatistikaService` iz njih izračuna skupno in povprečno dnevno porabo (skupna poraba / število dni v obdobju), odstotne deleže kategorij in mesece brez stroškov zapolni z zneskom 0. Stroški brez kategorije so združeni v skupino »Brez kategorije«, da se vsote ujemajo s skupno porabo. Rezultati poizvedb so predstavljeni z DTO zapisi (`dto/`). Preverjeno z 12 testi: 5 testov poizvedb na bazi H2 in 7 enotnih testov servisa.

### Naloga 2: Zaledni API za statistiko porabe (#29)

Dodana je končna točka `GET /api/statistika` s parametri `uporabnikId`, `od` in `do` (format LLLL-MM-DD). Odgovor (`StatistikaOdgovor`) vsebuje povzetek (skupna poraba, povprečna dnevna poraba, število transakcij, število dni) in razčlenitev po kategorijah (znesek, delež, število transakcij). Neveljavno obdobje (začetni datum po končnem) vrne 400 s sporočilom, enako manjkajoči ali napačno zapisani parametri. Obdobje brez stroškov vrne 200 z ničlami in praznim seznamom. Preverjeno s 4 testi (`@WebMvcTest`).

### Naloga 3: UI, izbirnik obdobja in skupne številke (#30)

Dodana je stran `statistika.html` z izbirnikom obdobja (tekoči mesec, zadnji 3 meseci, tekoče leto, poljubno obdobje). Stran pokliče `GET /api/statistika` in prikaže skupno porabo, povprečno dnevno porabo in število transakcij brez ponovnega nalaganja strani. ID uporabnika se prebere iz `localStorage` (shrani ga prijava). Vnaprej določena obdobja segajo do današnjega dne, da povprečje ni znižano z dnevi, ki se še niso zgodili. Obravnavani so prazno obdobje, neveljavni datumi, neprijavljen uporabnik in nedosegljiv strežnik. V `index.html` je dodana povezava na stran.

### Naloge 4 do 8

