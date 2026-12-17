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
 
Izbrani dimenziji: **Interpretable (I)** in **Compartmentalized (C)**
 
Lestvica: 1 = sploh se ne strinjam, 2 = ne strinjam se, 3 = niti se strinjam niti se ne strinjam, 4 = strinjam se, 5 = popolnoma se strinjam.
  
### Interpretable (I)
 
| Kriterij | Jakob | Ana | Kaja | Končna ocena | Utemeljitev |
|---|---|---|---|---|---|

| I1.1 Standardized Document Structure |4 |5 |5| | |
| I1.2 Stable, Unique Requirement Identifiers |4 | 4|3| | |
| I1.3 Explicit Template Declaration & Enforcement |3 |4 |4| | |
| I2.1 Standardized Terminology & Concept Definitions |3 | 3|2| | |
| I2.2 Uniform Identifiers & Notation | 4| 4|4| | |
| I2.3 Cross-Artifact Alignment & Traceability | 4|4 |4| | |
| I2.4 Consistent Organizational Structure |5 | 5|5| | |
| I3.1 Structured Document Organization | 4| 5|5| | |
| I3.2 Cross-Document Context & Navigation | 3| 3|2| | |
| I3.3 Comprehension Support | 3| 4|5| | |

 
### Compartmentalized (C)
 
| Kriterij | Jakob | Ana | Kaja | Končna ocena | Utemeljitev |
|---|---|---|---|---|---|

| C1.1 Behavioral Product Specification |4 |5 |5| | |
| C1.2 Separation of Product & Project Concerns |4 | 4| 4| | |
| C1.3 Traceable Transition to Implementation | 4|5 |5| | |
| C2.1 Technical Context & Implementation Foundations |3 |4 |4| | |
| C2.2 Implementation Planning & Task Organization |5 | 5|5| | |
| C2.3 Requirements-to-Implementation Traceability | 4| 4|4| | |
| C2.4 Implementation Data Models & Evolution Planning | 2| 3|3| | |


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
| 4 | UI: razčlenitev porabe po kategorijah (tabela in graf) | [#31](https://github.com/Ana314159/Stroski/issues/31) | Kaja | 3 | Done |
| 5 | Zaledni API za primerjavo mesecev in kategorij | [#32](https://github.com/Ana314159/Stroski/issues/32) | Kaja | 5 | Done |
| 6 | UI: primerjava mesecev in kategorij | [#33](https://github.com/Ana314159/Stroski/issues/33) | Kaja | 2 | Done |
| 7 | Obravnava praznih stanj in robnih primerov | [#34](https://github.com/Ana314159/Stroski/issues/34) | Ana Dušak | _ | Done |
| 8 | Testiranje in preverjanje sprejemnih kriterijev | [#35](https://github.com/Ana314159/Stroski/issues/35) | Ana Dušak | _ | Done |

Pull Requesti: [#36](https://github.com/Ana314159/Stroski/pull/36) (naloga 1), [#37](https://github.com/Ana314159/Stroski/pull/37) (naloga 2), [#38](https://github.com/Ana314159/Stroski/pull/38) (naloga 1)

---

## 5. Podrobnosti implementacije

### Naloga 1: Podatkovni model in poizvedbe za agregacijo porabe (#28)

V `StrosekRepository` so dodane tri JPQL poizvedbe, ki filtrirajo po uporabniku in obdobju (začetni in končni datum sta vključena): povzetek obdobja, vsote po kategorijah in vsote po mesecih. `StatistikaService` iz njih izračuna skupno in povprečno dnevno porabo (skupna poraba / število dni v obdobju), odstotne deleže kategorij in mesece brez stroškov zapolni z zneskom 0. Stroški brez kategorije so združeni v skupino »Brez kategorije«, da se vsote ujemajo s skupno porabo. Rezultati poizvedb so predstavljeni z DTO zapisi (`dto/`). Preverjeno z 12 testi: 5 testov poizvedb na bazi H2 in 7 enotnih testov servisa.

### Naloga 2: Zaledni API za statistiko porabe (#29)

Dodana je končna točka `GET /api/statistika` s parametri `uporabnikId`, `od` in `do` (format LLLL-MM-DD). Odgovor (`StatistikaOdgovor`) vsebuje povzetek (skupna poraba, povprečna dnevna poraba, število transakcij, število dni) in razčlenitev po kategorijah (znesek, delež, število transakcij). Neveljavno obdobje (začetni datum po končnem) vrne 400 s sporočilom, enako manjkajoči ali napačno zapisani parametri. Obdobje brez stroškov vrne 200 z ničlami in praznim seznamom. Preverjeno s 4 testi (`@WebMvcTest`).

### Naloga 3: UI, izbirnik obdobja in skupne številke (#30)

Dodana je stran `statistika.html` z izbirnikom obdobja (tekoči mesec, zadnji 3 meseci, tekoče leto, poljubno obdobje). Stran pokliče `GET /api/statistika` in prikaže skupno porabo, povprečno dnevno porabo in število transakcij brez ponovnega nalaganja strani. ID uporabnika se prebere iz `localStorage` (shrani ga prijava). Vnaprej določena obdobja segajo do današnjega dne, da povprečje ni znižano z dnevi, ki se še niso zgodili. Obravnavani so prazno obdobje, neveljavni datumi, neprijavljen uporabnik in nedosegljiv strežnik. V `index.html` je dodana povezava na stran.

### Naloga 4: UI: razčlenitev porabe po kategorijah (tabela in graf) (#31)

Na strani `statistika.html` je dodan prikaz porabe po kategorijah v tabeli in krožnem grafu. Tabela za vsako kategorijo prikaže znesek in odstotni delež, barve v grafu pa ustrezajo oznakam kategorij v tabeli. Podatki se naložijo glede na izbrano obdobje, zato se prikaz ob njegovi spremembi osveži. Ob praznem obdobju se prikaže ustrezno sporočilo.

### Naloga 5: Zaledni API za primerjavo mesecev in kategorij (#32)

V `StatistikaController.java` je dodana končna točka `GET/api/statistika/primerjava`. Sprejme ID uporabnika ter sezname mesecev in kategorij. V `StatistikaService.java` se meseci uredijo kronološko, za vsako kategorijo pa se izračuna poraba in razlika glede na izbrani mesec. Odgovor vsebuje znesek, primerjani mesec in porabo, absolutno razliko ter odstotno razliko. Mesec brez stroškov se upošteva z zneskom 0; prvi mesec nima primerjalne vrednosti, pri ničelni primerjalni porabi pa je odstotna razlika 0%.

### Naloga 6: UI: primerjava mesecev in kategorij (#33)

Na strani `statistika.html` je dodan primerjalnik z izbito načina `Meseci` ali `Kategorije`. Pri primerjavi mesecev lahko uporabnik mesece doda in odstrani, izbere pa lahko tudi kategorije. Pri primerjavi kategorij izbere mesec in osnovno kategorijo, s katero primerja ostale izbrane kategorije. Rezultati so prikazani v drsni tabeli z zneski ter razlikami. Pozitivna razlika pomeni povečanje porabe, negativna pa zmanjšanje.

### Naloga 7: Obravnava praznih stanj in robnih primerov (#34)

Preverjeno je delovanje statistike porabe v robnih primerih in praznih stanjih v uporabniškem vmesniku (`statistika.html`) ter zaledni logiki (`StatistikaService`): neprijavljen uporabnik dobi poziv k prijavi in začetne vrednosti, neveljaven razpon datumov (začetni datum po končnem) izpiše opozorilo, obdobje brez stroškov prikaže ustrezno obvestilo z ničelnimi vrednostmi, pri primerjavi brez izbranih elementov pa se prikaže poziv k izbiri brez napak.

### Naloga 8: Testiranje in preverjanje sprejemnih kriterijev (#35)

Izvedeno je ročno testiranje vseh 8 sprejemnih kriterijev uporabniške zgodbe #27 v brskalniku ob zagnanem zaledju: izbira obdobij, prikaz skupne in povprečne dnevne porabe ter števila transakcij, razčlenitev po kategorijah v tabeli in grafu, primerjava po mesecih in kategorijah, prikaz ob praznem obdobju, ujemanje zneskov ter sprotna posodobitev brez ponovnega nalaganja celotne strani.