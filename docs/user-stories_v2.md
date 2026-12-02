
## US-06: Prijava uporabnika v aplikacijo

- **Odgovorni član:** Ana Dušak
- **Ocenjena zahtevnost naloge:** 5 story points (srednje zahtevna)
- **GitHub Issue:** #16

**Uporabniška zgodba:**  
Kot registriran uporabnik aplikacije se želim prijaviti s svojim uporabniškim imenom ali e-naslovom in geslom, da lahko varno dostopam do aplikacije in imam pregled nad svojim uporabniškim statusom.

### Sprejemni kriteriji

**Kriterij 1: uspešna prijava z veljavnimi podatki**
- **Given:** Uporabnik ima ustvarjen račun v bazi podatkov in se nahaja na strani za prijavo (`prijava.html`).
- **When:** Uporabnik vnese pravilno uporabniško ime ali e-naslov ter ustrezno geslo in potrdi obrazec.
- **Then:** Sistem preveri veljavnost vnosa, shrani podatke prijavljenega uporabnika v `localStorage` ter uporabnika preusmeri na glavno stran (`index.html`), kjer se prikaže njegov status prijave.

**Kriterij 2: zavrnitev prijave ob napačnih podatkih**
- **Given:** Uporabnik je na strani za prijavo (`prijava.html`).
- **When:** Uporabnik vnese neobstoječe uporabniško ime/e-naslov ali napačno geslo ter odda obrazec.
- **Then:** Sistem zavrne prijavo (status `401 Unauthorized`) in na obrazcu prikaže jasno opozorilo (`Napačno uporabniško ime/e-naslov ali geslo.`), ne da bi uporabnika preusmeril.

**Kriterij 3: prazen obrazec ali napaka strežnika**
- **Given:** Uporabnik je na strani za prijavo in pusti obvezna polja prazna ali pa pride do napake pri povezavi s strežnikom.
- **When:** Uporabnik poskuša oddati obrazec za prijavo.
- **Then:** Brskalnik prepreči oddajo praznih polj, ob nedostopnosti strežnika pa se uporabniku izpiše ustrezno sporočilo o napaki pri povezavi, ne da bi se aplikacija sesula.

### Podrobnosti implementacije
- **Backend:** končna točka `POST /api/auth/prijava` v `AuthController`, sprejme DTO `PrijavaZahteva` (uporabniško ime ali e-naslov + geslo) in vrne `UporabnikOdgovor`.
- **Poslovna logika:** metoda `UporabnikService.prijavi()` poišče uporabnika v bazi preko `UporabnikRepository` (`findByUporabniskoImeIgnoreCase` ali `findByEmailIgnoreCase`) in preveri geslo s `PasswordEncoder.matches()` (BCrypt).
- **Baza podatkov:** tabela `uporabnik` v PostgreSQL (entiteta `Uporabnik`), kjer so shranjeni registrirani uporabniki in njihovi zgoščeni zapisi gesel (`geslo_hash`).
- **Frontend:** nova stran `frontend/public/prijava.html` z obrazcem za prijavo in klicem `fetch` na `/api/auth/prijava`, povezava iz `index.html` ter prikaz statusa prijave in gumba za odjavo preko `localStorage`.

### Naloge (sub-issues)

| ID | Naziv | Opis |
| :--- | :--- | :--- |
| **T-06.1** | Backend: DTO, repozitorij, storitev in končna točka za prijavo | Ustvariti `PrijavaZahteva`, dodati poizvedbi v `UporabnikRepository`, metodo `prijavi()` v `UporabnikService` ter `POST /api/auth/prijava` v `AuthController`. |
| **T-06.2** | Frontend: stran za prijavo in prikaz statusa prijave | Ustvariti `prijava.html` s klicem API-ja in shranjevanjem seje v `localStorage` ter dodati povezavo in prikaz prijave/odjave v `index.html`. |

### Definition of Ready: pregled pred implementacijo

| Zgodba | Jasno definirana | Sprejemni kriteriji jasni in merljivi | Ekipa razume namen | Podrobnosti implementacije zapisane |
| :--- | :---: | :---: | :---: | :---: |
| **US-06** | ✔ | ✔ | ✔ | ✔ |

---

## US-07: Nastavitev mesečnega limita stroškov in sprotno spremljanje porabe

* **Odgovorni člam:** Kaja Bohorč
* **GitHub issue:** #17
* **Uporabniška zgodba:** Kot uporabnik želim nastaviti svoj mesečni limit stroškov in sproti spremljati trenutno mesečno porabo glede na ta limit, da imam nadzor nad porabo in pravočasno opazim, ko se približujem ali presegam nastavljeni znesek za tekoči mesec.

---

### Sprejemni kriteriji
* **Kriterij 1: uspešna nastavitev in prikaz mesečnega limita**
  * **Given:** Uporabnik je na glavni strani aplikacije in želi določiti mesečni limit uporabe za izbran ali tekoči mesec.
  * **When:** Vnese veljaven pozitiven znesek mesečnega limita in potrdi nastavitev.
  * **Then:** Sistem shrani mesečni limit, sešteje stroške v izbranem mesecu ter na zaslonu prikaže mesečni limit, porabljeni znesek v tem mesecu, preostali znesek in vizualni indikator uporabe.

*  **Kriterij 2: sprotno preračunavanje ob spremembah stroškov**
    *  **Given:** Uporabnik ima nastavljen mesečni limit za tekoči mesec in vidi trenutno mesečno porabo ter preostanek.
    *  **When:** Uporabnik doda nov strošek z datumom v tem mesecu, uredi obstoječi strošek ali izbriše strošek iz tega meseca.
    *  **Then:** Sistem samodejno ponovno izračuna mesečno porabo in preostanek ter takoj posodobi prikaz na zaslonu.

*  **Kriterij 3: opozorilo ob prekoračitvi ali neveljavnem mesečnemu limitu**
    *  **Given:** Uporabnik ima nastavljen mesečni limit ali vnaša vrednosti limita.
    *  **When:** Vsota stroškov v izbranem mesecu preseže limit ali pa uporabnik vnese neveljaven znesek limita.
    *  **Then:** Ob prekoračitvi sistem prikaže opozorilo, da je mesečni limit presežen, ob neveljavnem vnosu limita pa zavrne shranjevanje in prikaže sporočilo o napaki.

---

#### Podrobnosti implementacije
* **Backend:**
  * entiteta `MesecniLimit` (polja: `id`, `letoMesec` v obliki `YearMonth` ali niza `YYYY-MM`, `znesek` kot `BigDecimal`) in repozitoriji `MesecniLimitRepository`(Spring Data JPA);
  * poslovna logika v `LimitService`, ki gleda na izbrani mesec (od prvega do zadnjega dni v mescu) preko `StrosekRepository` sešteje stroške v tem obdobju ter izračuna preostanek(`limit.substract(porabljeno)`) in zastavico prekoračitve;
  * končni točki v `LimitController`: `GET/api/limit?mesec=2026-12` (pridobi mesečni limit, porabo, preostanek in status prekoračitve) ter `PUT/api/limit` (shrani ali posodobi limit za izbrani mesec).
* Denarni zneseki se v Javi obdelujejo z `BigDecimal`, v bazi pa z ustreznim decimalnim tipom (`DECIMAL(12,2)`).
* Neveljaven vnos limita se preveri z validacijskimi anotacijami na DTO-ju in po potrebi obdela prek `GlobalniHandlerNapak`.
* Frontend: v `frontend/public/index.html` polje za vnos mesečnega limita, gumb za shranjevanje, prikaz mesečne porabe, preostanka in opozorila ob prekoračitvni; klic prek `fetch` API-ja, samodejno osveževanje ob dodajanju, urejanju ali brisanju stroška ter izpis besedil s `textContent`.
* Omejitev: limit velja za celoten izbran koledarski mesec (brez delitve po posameznih kategorijah).

---

#### Naloge (sub-issues)

| ID | Naziv | Opis |
| :--- | :--- | :--- |
| **T-07.1** | Backend: entiteta, repozitoriji in storitev za mesečni limit | Ustvariti `MesecniLimit` in `LimitService` za shranjevanje mesečnega limita ter sprotni izračun mesečne porabe in preostanka z `BigDecimal`. |
| **T-07.2** | Backend: končni točki in validacija | Dodati `LimitController` s `GET/api/limit` in `PUT/api/limit`, DTO razrede ter validacijo neveljavnih zneskov limita. |
| **T-07.3** | Frontend: vnos mesečnega limita in sprotni prikaz | V `index.html` dodati obrazec za mesečni limit, prikaz mesečne porabe, preostanka in opozorila ter povezati  `fetch` klice z osveževanjem ob spremembah stroškov. |

---

#### Definition of Ready: pregled pred implementacijo

| Zgodba | Jasno definirana | Sprejemni kriteriji jasni in merljivi | Ekipa razume namen | Podrobnosti implementacije zapisane |
| :---: | :---: | :---: | :---: | :---: |
| **US-01** | ✔ | ✔ | ✔ | ✔ |
| **US-02** | ✔ | ✔ | ✔ | ✔ |
| **US-03** | ✔ | ✔ | ✔ | ✔ |
| **US-04** | ✔ | ✔ | ✔ | ✔ |
| **US-05** | ✔ | ✔ | ✔ | ✔ |
| **US-06** | ✔ | ✔ | ✔ | ✔ |
| **US-07** | ✔ | ✔ | ✔ | ✔ |

## US-08: Pregled in upravljanje lastnih stroškov prijavljenega uporabnika

- **Odgovorni član:** Ana Dušak
- **Ocenjena zahtevnost naloge:** 5 story points (srednje zahtevna)
- **GitHub Issue:** #18

**Uporabniška zgodba:**  
Kot prijavljen uporabnik aplikacije želim, da so moji novo vneseni stroški povezani z mojim uporabniškim računom ter da vidim in upravljam izključno svoje stroške, da imam zaseben in pregleden nadzor nad svojimi financami brez vpogleda v stroške drugih uporabnikov.

### Sprejemni kriteriji

**Kriterij 1: povezava novega stroška s prijavljenim uporabnikom**
- **Given:** Uporabnik je prijavljen v aplikacijo (`prijavljenUporabnik` je shranjen v `localStorage`) in se nahaja na glavni strani (`index.html`).
- **When:** Uporabnik izpolni obrazec za dodajanje stroška in klikne gumb za dodajanje.
- **Then:** Frontend v zahtevek `POST /api/stroski` vključi objekt `uporabnik` z ID-jem prijavljenega uporabnika, backend pa strošek shrani v tabelo `strosek` s pripadajočim `uporabnik_id`.

**Kriterij 2: prikaz in filtriranje izključno lastnih stroškov**
- **Given:** V podatkovni bazi obstajajo stroški več različnih uporabnikov, uporabnik pa je prijavljen v aplikacijo.
- **When:** Uporabnik odpre glavno stran (`index.html`), išče po nazivu ali filtrira stroške po kategoriji.
- **Then:** Frontend v zahtevek `GET /api/stroski` doda parameter `uporabnikId`, sistem pa vrne in prikaže izključno stroške prijavljenega uporabnika.

**Kriterij 3: izračun skupne vsote in števila vnosov za prijavljenega uporabnika**
- **Given:** Uporabnik je prijavljen in ima v bazi shranjene svoje stroške.
- **When:** Se naloži ali posodobi seznam stroškov na strani `index.html`.
- **Then:** Klica `GET /api/stroski/skupaj?uporabnikId={id}` in `GET /api/stroski/stevilo?uporabnikId={id}` izračunata skupni znesek in število vnosov izključno za stroške prijavljenega uporabnika.

### Podrobnosti implementacije
- **Backend:** posodobljen `StrosekController` (`GET /api/stroski`, `GET /api/stroski/skupaj`, `GET /api/stroski/stevilo`) s sprejemom neobveznega parametra `@RequestParam(required = false) Long uporabnikId` ter posredovanjem v `StrosekService` in `StrosekRepository` za filtriranje po `uporabnik_id`.
- **Baza podatkov:** tabela `strosek` v PostgreSQL, kjer tuj ključ `uporabnik_id` povezuje vsak vnos stroška z ustreznim zapisom v tabeli `uporabnik`.
- **Frontend:** posodobljena skripta v `frontend/public/index.html`, ki prebere prijavljenega uporabnika iz `localStorage`, doda `uporabnikId` v vse poizvedbe za pridobivanje stroškov, vsote in števca ter ob oddaji obrazca priloži `uporabnik: { id }`.

### Naloge (sub-issues)

| ID | Naziv | Opis |
| :--- | :--- | :--- |
| **T-08.1** | Backend: filtriranje stroškov, vsote in števca po `uporabnikId` | Posodobiti metode v `StrosekController`, `StrosekService` in `StrosekRepository`, da podpirajo filtriranje stroškov ter izračun skupne vsote in števila vnosov glede na `uporabnikId`. |
| **T-08.2** | Frontend: pošiljanje `uporabnikId` in shranjevanje stroškov na prijavljenega uporabnika | V `index.html` dodati posredovanje `uporabnikId` pri nalaganju tabele, iskanju, filtriranju, vsoti in števcu ter priložiti objekt `uporabnik` ob ustvarjanju stroška. |

### Definition of Ready: pregled pred implementacijo

| Zgodba | Jasno definirana | Sprejemni kriteriji jasni in merljivi | Ekipa razume namen | Podrobnosti implementacije zapisane |
| :--- | :---: | :---: | :---: | :---: |
| **US-08** | ✔ | ✔ | ✔ | ✔ |

## US-09: Izvoz stroškov v CSV

**Odgovorni član:** Jakob Strmčnik
**Ocenjena zahtevnost:** 3 (srednja)
**GitHub Issue:** #25

**Uporabniška zgodba:**
Kot **uporabnik, ki vodi svoje stroške** želim **izvoziti stroške v CSV datoteko**, da **jih lahko odprem v Excelu, shranim kot varnostno kopijo ali posredujem računovodji.**

### Sprejemni kriteriji

**Kriterij 1: uspešen izvoz vseh stroškov**
- **Given:** V aplikaciji je shranjen vsaj en strošek in filtri niso nastavljeni.
- **When:** Uporabnik pritisne »Izvozi CSV«.
- **Then:** Brskalnik prenese datoteko `stroski.csv`. Prva vrstica je `naziv;znesek;kategorija;datum`, vsak strošek je v svoji vrstici, znesek ima decimalno vejico in dve decimalki (npr. `2,50`), datum je v obliki `LLLL-MM-DD`.

**Kriterij 2: izvoz upošteva filtre**
- **Given:** Uporabnik je v iskalno polje vpisal »kava« ali izbral kategorijo.
- **When:** Pritisne »Izvozi CSV«.
- **Then:** Datoteka vsebuje samo stroške, ki ustrezajo filtru (naziv ima prednost pred kategorijo, enako kot pri prikazu seznama).

**Kriterij 3: izvoz brez stroškov**
- **Given:** Ni nobenega stroška ali noben strošek ne ustreza filtru.
- **When:** Uporabnik pritisne »Izvozi CSV«.
- **Then:** Prenese se datoteka, ki vsebuje samo glavo (`naziv;znesek;kategorija;datum`), brez sporočila o napaki.

**Kriterij 4 (napaka/neveljaven vnos): naziv, ki bi ga Excel razumel kot formulo**
- **Given:** Shranjen je strošek z nazivom, ki se začne z `=`, `+`, `-` ali `@` (npr. `=HYPERLINK("http://...")`).
- **When:** Uporabnik izvozi stroške.
- **Then:** V datoteki je naziv zapisan z uvodnim apostrofom (`'=HYPERLINK(...)`), tako da ga Excel prikaže kot besedilo in ne izvede formule.

**Kriterij 5 (napaka): strežnik ni dosegljiv**
- **Given:** Backend ni zagnan ali ni dosegljiv.
- **When:** Uporabnik pritisne »Izvozi CSV«.
- **Then:** Prikaže se rdeče sporočilo »Napaka pri povezavi s strežnikom.« in datoteka se ne prenese.

### Podrobnosti implementacije
- Backend: končna točka `GET /api/stroski/izvoz?naziv=&kategorijaId=` (`CsvController.izvoz`). Seznam stroškov vrne `StrosekService.vrniVseStroske`, zapis v CSV opravi `CsvService.izvozi(List<Strosek>, Writer)`.
- Knjižnica `commons-csv` (nova odvisnost v `pom.xml`). Ločilo je `;`, vrstice se končajo z `\r\n`, znesek se zapiše z `String.format(Locale.GERMANY, "%.2f", …)`, ker slovenski Excel privzeto pričakuje decimalno vejico.
- Datoteka je v UTF-8 z BOM (`\uFEFF`), da se šumniki v Excelu pravilno prikažejo.
- Zaščita pred CSV injection v metodi `zavaruj()`: celicam z `=`, `+`, `-`, `@`, tabulatorjem ali `\r` na začetku se doda predpona `'`.
- Odgovor ima glavi `Content-Type: text/csv;charset=UTF-8` in `Content-Disposition: attachment; filename="stroski.csv"`.
- Frontend: gumb »Izvozi CSV« v `index.html`, funkcija `izvoziCsv()` kliče `fetch`, rezultat shrani kot `Blob` in sproži prenos. Filtri se preberejo iz istih polj kot pri filtriranju seznama.



---


## US-10: Uvoz stroškov iz CSV

**Odgovorni član:** Jakob Strmčnik
**Ocenjena zahtevnost:** 5 (zahtevna)
**GitHub Issue:** 26

**Uporabniška zgodba:**
Kot **uporabnik, ki ima stroške v bančnem izpisku ali preglednici** želim **uvoziti več stroškov naenkrat iz CSV datoteke**, da **mi jih ni treba vnašati ročno enega za drugim.**

### Sprejemni kriteriji

**Kriterij 1: uspešen uvoz**
- **Given:** Uporabnik ima CSV z glavo `naziv;znesek;kategorija;datum` in veljavnimi vrsticami, imena kategorij pa ustrezajo obstoječim kategorijam.
- **When:** Izbere datoteko in pritisne »Uvozi CSV«.
- **Then:** Vsi stroški se shranijo, sistem vrne poročilo »Uvoženih: N, zavrnjenih: 0« in seznam stroškov se osveži.

**Kriterij 2 (neveljaven vnos): delno veljavna datoteka**
- **Given:** Datoteka vsebuje veljavne in neveljavne vrstice (znesek ni število ali ni pozitiven, naziv je prazen ali daljši od 255 znakov, kategorija ne obstaja, datum ne obstaja (npr. `31.2.2026`), število stolpcev se ne ujema z glavo).
- **When:** Uporabnik uvozi datoteko.
- **Then:** Veljavne vrstice se shranijo, neveljavne se preskočijo. Poročilo vsebuje število uvoženih in zavrnjenih vrstic ter za vsako zavrnjeno vrstico njeno zaporedno številko in razlog (npr. `Vrstica 4: kategorija 'Zabava' ne obstaja.`). V poročilu je največ 50 napak, število zavrnjenih vrstic pa je vedno popolno.

**Kriterij 3 (napaka): neveljavna datoteka**
- **Given:** Datoteka je prazna, ji manjka eden od stolpcev `naziv`, `znesek`, `kategorija`, `datum` ali ima več kot 5000 vrstic.
- **When:** Uporabnik uvozi datoteko.
- **Then:** Strežnik vrne status 400 s sporočilom o vzroku (npr. »Manjka stolpec 'kategorija'.«) in **noben** strošek se ne shrani.

**Kriterij 4: podprte oblike zapisa**
- **Given:** Datoteka je izvožena iz Excela ali banke.
- **When:** Uporabnik jo uvozi.
- **Then:** Sistem sprejme ločilo `;` ali `,`, znesek v oblikah `12.50`, `12,50` in `1.234,50`, datum v oblikah `LLLL-MM-DD` in `D.M.LLLL`, imena stolpcev in kategorij ne glede na velikost črk, kodiranje UTF-8 (z BOM ali brez) ter windows-1250.

### Podrobnosti implementacije
- Backend: `POST /api/stroski/uvoz` (`multipart/form-data`, polje `datoteka`) v `CsvController.uvoz`, logika v `CsvService.uvozi(InputStream)`, ki vrne `UvozPorocilo(uvozenih, zavrnjenih, napake)`.
- Razčlenjevanje s `commons-csv`. Ločilo se samodejno zazna iz prve vrstice. Kodiranje je UTF-8, če pa besedilo vsebuje neveljavne znake (`\uFFFD`), se poskusi windows-1250.
- Kategorije se enkrat naložijo (`KategorijaRepository.findAll()`) in iščejo v pomnilniku, zato ni poizvedbe na vrstico.
- Preverjanje vrstice v `preberiVrstico()`: naziv (neprazen, največ 255 znakov), znesek (`parsirajZnesek()`: pozitiven, največ 1.000.000.000, zaokrožen na 2 decimalki), kategorija (mora obstajati), datum (`parsirajDatum()` s `ResolverStyle.STRICT`, da se `31.2.2026` zavrne in ne spremeni v `28.2.2026`).
- Shranjevanje z `saveAll()` v eni transakciji (`@Transactional`). Napake v strukturi datoteke sprožijo `IllegalArgumentException` pred shranjevanjem, kontroler jih pretvori v status 400.
- Omejitev velikosti datoteke: `spring.servlet.multipart.max-file-size=1MB`.
- Omejitev: uvoz še ne ločuje uporabnikov, ker stroški v modelu še niso povezani z uporabnikom.

---

