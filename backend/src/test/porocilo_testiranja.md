# Poročilo o unit testiranju 

## 1. Opis testov

Za testiranje zaledja aplikacije za spremljanje stroškov smo uporabili JUnit 5 in Mockito, s čimer preverjamo poslovno logiko brez potrebe po zagonu celotnega strežnika ali prave podatkovne baze.

### Funkcionalnost: Mesečni limit (`LimitServiceTest`)
* **Izračun preostanka in stanja prekoračitve (`pridobi_razlicnaPorabaGledeNaLimit_vrnePravilenIzracun`)**
  * *Kaj preizkuša:* Parameteriziran test (`@ParameterizedTest`, `@CsvSource`) za različne vrednosti porabe glede na nastavljeni limit – ko je poraba pod limitom, ko je poraba točno enaka limitu in ko je limit presežen.
  * *Zakaj je pomemben:* Zagotavlja, da se preostanek pravilno izračuna in da zastavica `prekoracen` ostane `false` ob natančnem doseganju limita ter postane `true` šele ob prekoračitvi.
* **Pridobivanje stanja brez nastavljenega limita (`pridobi_brezNastavljenegaLimita_vrneNullLimitInPreostanek`)**
  * *Kaj preizkuša:* Pozitiven scenarij, ko za izbrani mesec v bazi še ni shranjenega limita, obstajajo pa že neki stroški.
  * *Zakaj je pomemben:* Preprečuje `NullPointerException` in zagotavlja, da aplikacija ob nenastavljenem limitu vrne `limit = null`, `preostanek = null` ter `prekoracen = false`.
* **Shranjevanje novega mesečnega limita (`shrani_novMesecniLimit_shraniZnesekInVrnePosodobljenoStanje`)**
  * *Kaj preizkuša:* Pozitiven scenarij shranjevanja novega limita (npr. `600.5`), preverjanje zaokrožitve na dve decimalni mesti (`scale == 2`), klic `save` nad repozitorijem in izračun posodobljenega stanja.
  * *Zakaj je pomemben:* Zagotavlja skladnost z decimalno natančnostjo zneskov v bazi in pravilno osvežitev preostanka po shranjevanju.
* **Zavrnitev neveljavnega formata meseca (`shrani_neveljavenFormatMeseca_vrzeIzjemoBrezaShranjevanja`)**
  * *Kaj preizkuša:* Negativen scenarij, ko je format meseca napačen (npr. `2026-13`), pri čemer se pričakuje `DateTimeParseException` in noben klic `save` na repozitoriju.
  * *Zakaj je pomemben:* Varuje integriteto podatkov in preprečuje zapisovanje neveljavnih obdobij v podatkovno bazo.

---

## 2. Člani skupine in odgovornosti

| Kaja Bohorč | Razvoj in zvedba testov za mesečni limit / pridobi_razlicnaPorabaGledeNaLimit_vrnePravilenIzracun, pridobi_brezNastavljenegaLimita_vrneNullLimitInPreostanek, shrani_novMesecniLimit_shraniZnesekInVrnePosodobljenoStanje, shrani_neveljavenFormatMeseca_vrzeIzjemoBrezaShranjevanja |

| **[Ime in priimek 1]** | Unit testi za mesečni limit (`LimitServiceTest` – 4 testi: izračun preostanka in prekoračitve, stanje brez limita, shranjevanje limita, neveljaven format meseca) |
---

## 3. Analiza uspešnosti testov

* **Rezultat izvajanja:** Testi se zaženejo z ukazom `mvn test`. Vsi končni unit testi uspešno zagnani.
* **Opomba :**
  * *[Pri zagonu na Java 25 je bilo potrebno za Mockito/Byte Buddy uporabiti zastavico `-Dnet.bytebuddy.experimental=true`.]*


  ### Funkcionalnost: Prijava uporabnika (`UporabnikServiceTest`)
- **Uspešna prijava z uporabniškim imenom (`prijavi_veljavnoUporabniskoIme_vrneUporabnika`)**
  - *Kaj preizkuša:* Pozitiven scenarij prijave z veljavnim uporabniškim imenom (vključno z odvečnimi presledki na začetku in koncu) ter pravilnim geslom.
  - *Zakaj je pomemben:* Zagotavlja, da sistem pravilno obreže odvečne presledke, poišče uporabnika ne glede na velikost črk in vrne ustreznega prijavljenega uporabnika.
- **Uspešna prijava z e-poštnim naslovom (`prijavi_veljavenEmail_vrneUporabnika`)**
  - *Kaj preizkuša:* Pozitiven scenarij prijave z e-poštnim naslovom (vključno z velikimi črkami in presledki) ter ujemajočim se geslom.
  - *Zakaj je pomemben:* Preverja, da vnos z znakom `@` pravilno preusmeri iskanje na e-poštni naslov (`findByEmailIgnoreCase`) in normalizira zapis na male črke.
- **Zavrnitev prijave ob neobstoječem uporabniškem imenu (`prijavi_neobstojecUporabnik_vrze401Unauthorized`)**
  - *Kaj preizkuša:* Negativen scenarij poskusa prijave z uporabniškim imenom, ki ne obstaja v bazi, pri čemer se pričakuje izjema `ResponseStatusException` s statusom `401 UNAUTHORIZED` brez preverjanja gesla.
  - *Zakaj je pomemben:* Preprečuje nepooblaščen dostop in zagotavlja enotno obravnavo neveljavnih prijavnih podatkov.
- **Zavrnitev prijave ob neobstoječem e-poštnem naslovu (`prijavi_neobstojecEmail_vrze401Unauthorized`)**
  - *Kaj preizkuša:* Negativen scenarij prijave z e-naslovom, ki v podatkovni bazi ni najden, pri čemer storitev vrne status `401 UNAUTHORIZED`.
  - *Zakaj je pomemben:* Zagotavlja varno zavrnitev prijave brez razkrivanja podrobnosti o tem, ali uporabniški račun obstaja.
- **Zavrnitev prijave ob napačnem geslu (`prijavi_napacnoGeslo_vrze401Unauthorized`)**
  - *Kaj preizkuša:* Negativen scenarij prijave obstoječega uporabnika z napačnim geslom, kjer `PasswordEncoder.matches` vrne `false` in se sproži izjema s statusom `401 UNAUTHORIZED`.
  - *Zakaj je pomemben:* Varuje uporabniške račune in potrjuje, da se prijava zavrne vedno, kadar se geslo ne ujema z zgoščeno vrednostjo.

  | Ana Dušak | Razvoj in izvedba testov za prijavo uporabnika (`UporabnikServiceTest` – 5 testov: `prijavi_veljavnoUporabniskoIme_vrneUporabnika`, `prijavi_veljavenEmail_vrneUporabnika`, `prijavi_neobstojecUporabnik_vrze401Unauthorized`, `prijavi_neobstojecEmail_vrze401Unauthorized`, `prijavi_napacnoGeslo_vrze401Unauthorized`) |

  - Vsi enotni testi v `UporabnikServiceTest` (5/5) so uspešno prestali brez odkritih napak v poslovni logiki prijave.