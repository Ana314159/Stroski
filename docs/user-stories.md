# Uporabniške zgodbe

Funkcionalnost: **Registracija uporabnika**

---

## US-01: Registracija novega uporabnika

**Odgovorni član:** Jakob Strmčnik
**GitHub Issue:** #3

**Uporabniška zgodba:**
Kot **obiskovalec brez računa** želim **ustvariti račun z uporabniškim imenom, e-naslovom in geslom**, da **lahko začnem voditi svoje osebne stroške.**

### Sprejemni kriteriji

**Kriterij 1: uspešna registracija**
- **Given:** Obiskovalec je na strani za registracijo in uporabniškega imena ter e-naslova še nihče ni uporabil.
- **When:** Vnese veljavno uporabniško ime, veljaven e-naslov, geslo in ponovitev gesla ter pritisne »Registriraj se«.
- **Then:** Sistem ustvari račun, prikaže sporočilo o uspešni registraciji z uporabniškim imenom in izprazni obrazec.

**Kriterij 2: gesli se ne ujemata**
- **Given:** Obiskovalec je na strani za registracijo.
- **When:** V polji »Geslo« in »Ponovi geslo« vnese različni vrednosti ter pritisne »Registriraj se«.
- **Then:** Sistem prikaže napako »Gesli se ne ujemata.«, račun se ne ustvari, vneseni podatki pa ostanejo v obrazcu.

**Kriterij 3: obvezna polja**
- **Given:** Obiskovalec je na strani za registracijo.
- **When:** Pusti prazno vsaj eno obvezno polje (uporabniško ime, e-naslov ali geslo) in pritisne »Registriraj se«.
- **Then:** Sistem ob praznem polju prikaže napako, da je polje obvezno, in račun se ne ustvari.

### Podrobnosti implementacije
- Backend: končna točka `POST /api/auth/registracija` (`AuthController`), poslovna logika v `UporabnikService.registriraj()`.
- Podatki se shranijo v tabelo `uporabnik` prek entitete `Uporabnik` in `UporabnikRepository` (Spring Data JPA, brez surovega SQL-a).
- Geslo se nikoli ne shrani v čistopisu, ampak kot BCrypt hash (`spring-security-crypto`). Odgovor strežnika ne vsebuje gesla ali hasha (`UporabnikOdgovor`).
- E-naslov se pred shranjevanjem pretvori v male črke in odstranijo se presledki.
- Ob uspehu strežnik vrne status 201 (Created).
- Frontend: stran `frontend/public/registracija.html`, klic prek `fetch` API, besedilo napak se vstavlja s `textContent`.
- Ujemanje gesel se preveri na odjemalcu, vse ostalo pa vedno še enkrat na strežniku.
- Omejitev: prijave še ni, zato uporabnik po registraciji ni samodejno prijavljen.

### Naloge (sub-issues)
| ID | Naziv | Opis |
|----|-------|------|
| T-01.1 | Backend: entiteta, repozitorij in storitev za registracijo | Ustvariti `Uporabnik`, `UporabnikRepository`, `UporabnikService` in bean `PasswordEncoder`. Geslo se shrani kot BCrypt hash. V `pom.xml` dodati `spring-boot-starter-validation` in `spring-security-crypto`. |
| T-01.2 | Backend: končna točka za registracijo | Dodati `AuthController` s `POST /api/auth/registracija`, DTO `RegistracijaZahteva` in `UporabnikOdgovor` ter vračanje statusa 201. |
| T-01.3 | Frontend: obrazec za registracijo | Ustvariti `registracija.html` s polji, preverbo ujemanja gesel, klicem `fetch`, prikazom uspeha in povezavo iz `index.html`. |

---

## US-02: Jasna sporočila ob neveljavnem vnosu

**Odgovorni član:** Jakob Strmčnik
**GitHub Issue:** #7

**Uporabniška zgodba:**
Kot **obiskovalec, ki se registrira** želim **ob napačnem vnosu dobiti razumljivo sporočilo ob ustreznem polju**, da **lahko podatke hitro popravim brez ugibanja.**

### Sprejemni kriteriji

**Kriterij 1: prekratko ali preenostavno geslo**
- **Given:** Obiskovalec je na strani za registracijo in je vse ostalo pravilno izpolnil.
- **When:** Vnese geslo, ki je krajše od 8 znakov ali nima vsaj ene črke in ene številke, ter pritisne »Registriraj se«.
- **Then:** Sistem pod poljem »Geslo« prikaže pojasnilo, kaj geslo mora izpolnjevati, in račun se ne ustvari.

**Kriterij 2: neveljaven e-naslov**
- **Given:** Obiskovalec je na strani za registracijo.
- **When:** V polje »E-naslov« vnese besedilo, ki ni e-naslov (na primer `ana@`), ter pritisne »Registriraj se«.
- **Then:** Sistem pod poljem »E-naslov« prikaže napako »E-naslov ni veljaven.« in račun se ne ustvari.

**Kriterij 3: neveljavno uporabniško ime**
- **Given:** Obiskovalec je na strani za registracijo.
- **When:** Vnese uporabniško ime, ki ima manj kot 3 znake, več kot 30 znakov ali vsebuje nedovoljene znake (presledek, šumnike), ter pritisne »Registriraj se«.
- **Then:** Sistem pod poljem »Uporabniško ime« prikaže pojasnilo o dovoljeni obliki in račun se ne ustvari.

### Podrobnosti implementacije
- Pravila so zapisana z anotacijami Jakarta Validation na `RegistracijaZahteva`:
  - uporabniško ime: 3–30 znakov, dovoljeno `A-Z a-z 0-9 _ . -`;
  - e-naslov: do 100 znakov in oblika `nekaj@nekaj.nekaj`;
  - geslo: 8–72 znakov (BCrypt obdela največ 72 bajtov), vsaj ena črka in ena številka.
- `GlobalniHandlerNapak` (`@RestControllerAdvice`) ujame `MethodArgumentNotValidException` in vrne status 400 z JSON-om `{"sporocilo": "...", "napake": {"polje": "sporočilo"}}`.
- Frontend iz `napake` vsako sporočilo izpiše pod polje z istim imenom.
- Če strežnik ni dosegljiv, frontend prikaže splošno obvestilo o napaki.

### Naloge (sub-issues)
| ID | Naziv | Opis |
|----|-------|------|
| T-02.1 | Backend: validacijska pravila in obdelava napak | Dodati validacijske anotacije v `RegistracijaZahteva` in `GlobalniHandlerNapak`, ki vrača status 400 s sporočili po poljih. |
| T-02.2 | Frontend: prikaz napak ob poljih | V `registracija.html` prikazati sporočila iz odgovora `napake` pod ustreznimi polji in počistiti stara sporočila ob vsaki novi oddaji. |
| T-02.3 | Testiranje neveljavnih vnosov | Ročno ali z avtomatskim testom preveriti primere: kratko geslo, geslo brez številke, e-naslov brez domene, uporabniško ime s presledkom. |

---

## US-03: Preprečitev podvojenega računa

**Odgovorni član:** Jakob Strmčnik
**GitHub Issue:** #11

**Uporabniška zgodba:**
Kot **obiskovalec** želim **da sistem ne dovoli dveh računov z istim uporabniškim imenom ali e-naslovom**, da **je moj račun enoličen in ga nihče ne more zamenjati z drugim.**

### Sprejemni kriteriji

**Kriterij 1: zasedeno uporabniško ime**
- **Given:** V sistemu že obstaja uporabnik z uporabniškim imenom `ana`.
- **When:** Nov obiskovalec poskusi registracijo z uporabniškim imenom `Ana` ali `ana` in pritisne »Registriraj se«.
- **Then:** Sistem pod poljem »Uporabniško ime« prikaže napako »Uporabniško ime je že zasedeno.« in drugega računa ne ustvari.

**Kriterij 2: že registriran e-naslov**
- **Given:** V sistemu že obstaja uporabnik z e-naslovom `ana@example.com`.
- **When:** Nov obiskovalec poskusi registracijo z e-naslovom `ANA@example.com` in pritisne »Registriraj se«.
- **Then:** Sistem pod poljem »E-naslov« prikaže napako »Uporabnik s tem e-naslovom že obstaja.« in drugega računa ne ustvari.

**Kriterij 3: uspešna registracija z drugačnimi podatki**
- **Given:** V sistemu že obstaja uporabnik z uporabniškim imenom `ana` in e-naslovom `ana@example.com`.
- **When:** Obiskovalec se registrira z drugim uporabniškim imenom in drugim e-naslovom.
- **Then:** Sistem ustvari nov račun, obstoječi uporabnik pa ostane nespremenjen.

### Podrobnosti implementacije
- `UporabnikRepository.existsByUporabniskoImeIgnoreCase()` in `existsByEmailIgnoreCase()` preverita podvojenost brez razlikovanja velikih in malih črk.
- Če uporabnik obstaja, `UporabnikService` vrže `PodvojenUporabnikException`, `GlobalniHandlerNapak` pa jo pretvori v status 409 (Conflict) z imenom polja.
- Na bazi sta še unikatni omejitvi `uq_uporabnik_ime` in `uq_uporabnik_email`, ki zaščitita tudi pred hkratnima zahtevkoma. Takšno kršitev ujame `saveAndFlush` in jo prav tako pretvori v 409.
- Omejitev: za uporabniško ime baza loči velike in male črke, zato je to pravilo zagotovljeno le na ravni storitve. Za strožjo zaščito bi bil potreben unikatni indeks na `lower(uporabnisko_ime)`.

### Naloge (sub-issues)
| ID | Naziv | Opis |
|----|-------|------|
| T-03.1 | Backend: preverjanje podvojenosti | Dodati `exists...IgnoreCase` metodi, `PodvojenUporabnikException` in obdelavo v `GlobalniHandlerNapak` (status 409). |
| T-03.2 | Baza: unikatni omejitvi | Na entiteti `Uporabnik` definirati `@UniqueConstraint` za uporabniško ime in e-naslov ter preveriti, da ju Hibernate ustvari. |
| T-03.3 | Testiranje podvojene registracije | Dvakrat zaporedoma registrirati istega uporabnika (tudi z drugačnimi velikimi črkami) in preveriti sporočila ter da je v bazi le en zapis. |

---

## Definition of Ready: pregled pred implementacijo

| Zgodba | Jasno definirana | Sprejemni kriteriji jasni in merljivi | Ekipa razume namen | Podrobnosti implementacije zapisane |
|--------|:---:|:---:|:---:|:---:|
| US-01 | ✔ | ✔ | ✔ | ✔ |
| US-02 | ✔ | ✔ | ✔ | ✔ |
| US-03 | ✔ | ✔ | ✔ | ✔ |

## US-04: Izračun in prikaz vsote stroškov

**Odgovorni član:** Ana Dušak
**GitHub Issue:** #14

**Uporabniška zgodba:**
Kot **uporabnik aplikacije** želim **videti skupno vsoto vseh zabeleženih stroškov na vrhu zaslona**, da **imam hiter in stalen finančni pregled nad svojimi skupnimi izdatki brez ročnega seštevanja.**

### Sprejemni kriteriji

**Kriterij 1: uspešen izračun ob obstoječih stroških**
- **Given:** Uporabnik je na glavni strani aplikacije in ima v bazi shranjene stroške.
- **When:** Stran se naloži ali se uvozi seznam stroškov.
- **Then:** Sistem izračuna in v posebnem okencu na vrhu prikaže pravilen skupni znesek vseh stroškov v evrih.

**Kriterij 2: uspešno posodabljanje ob brisanju ali dodajanju**
- **Given:** Uporabnik je na glavni strani in vidi trenutno skupno vsoto stroškov.
- **When:** Uporabnik doda nov strošek ali izbriše obstoječi strošek.
- **Then:** Sistem samodejno ponovno izračuna vsoto in takoj posodobi prikaz zneska na zaslonu.

**Kriterij 3: prazen seznam ali napaka strežnika**
- **Given:** Uporabnik odpre aplikacijo, vendar v bazi ni nobenega stroška ali pa pride do napake v komunikaciji s strežnikom.
- **When:** Sistem poskuša pridobiti podatke za izračun vsote.
- **Then:** Sistem kot skupno vsoto prikaže vrednost `0.00 €` ter v konzoli izpiše ustrezno sporočilo o napaki, ne da bi se aplikacija sesula.

### Podrobnosti implementacije
- Backend: končna točka `GET /api/stroski/skupaj` (`StrosekController`), poslovna logika v `StrosekService.izracunajSkupnoVsoto()`.
- Podatki se pridobijo prek `StrosekRepository` (uporaba Spring Data JPA za seštevanje zneskov).
- Odgovor strežnika vrne izračunano skupno vsoto z dvodecimalskim zapisom.
- Frontend: stran `frontend/public/index.html`, klic prek `fetch` API, izpis vsote v ustrezen DOM element z ID-jem `skupniZnesek` s pomočjo `textContent`.
- Samodejno osveževanje se sproži ob vsakem uspešnem dodajanju ali brisanju stroška.

### Naloge (sub-issues)
| ID | Naziv | Opis |
|----|-------|------|
| T-04.1 | Backend: storitev in končna točka za izračun vsote | Dodati metodo za seštevanje v `StrosekService` in končno točko `GET /api/stroski/skupaj` v `StrosekController` ter preveriti pravilnost izračuna. |
| T-04.2 | Frontend: prikaz in samodejno osveževanje vsote | V `index.html` dodati HTML element za prikaz vsote, JavaScript funkcijo za klic API-ja ter poskrbeti za samodejno osveževanje ob dodajanju in brisanju stroškov. |

---

## Definition of Ready: pregled pred implementacijo

| Zgodba | Jasno definirana | Sprejemni kriteriji jasni in merljivi | Ekipa razume namen | Podrobnosti implementacije zapisane |
|--------|:---:|:---:|:---:|:---:|
| US-01 | ✔ | ✔ | ✔ | ✔ |
| US-02 | ✔ | ✔ | ✔ | ✔ |
| US-03 | ✔ | ✔ | ✔ | ✔ |
| US-04 | ✔ | ✔ | ✔ | ✔ |

### US-05: Števec vseh vnesenih stroškov

* **Odgovorni član:** Ana Dušak 
* **GitHub Issue:** #15
* **Uporabniška zgodba:** Kot uporabnik aplikacije želim videti natančno število vseh vnesenih stroškov poleg skupnega zneska, da imam hiter in jasen pregled nad obsegom svojih vnosov.

---

#### Sprejemni kriteriji

* **Kriterij 1: prikaz števca ob nalaganju**
  * **Given:** Uporabnik je na glavni strani aplikacije in ima v bazi shranjene stroške.
  * **When:** Stran se naloži ali se uvozi seznam stroškov.
  * **Then:** Sistem prikaže točno število vseh vnesenih stroškov v ustreznem elementu na zaslonu.

* **Kriterij 2: posodabljanje ob brisanju ali dodajanju**
  * **Given:** Uporabnik je na glavni strani in vidi trenutno število vnosov.
  * **When:** Uporabnik doda nov strošek ali izbriše obstoječi strošek.
  * **Then:** Sistem samodejno posodobi števec vnosov (poveča za 1 ob dodajanju oziroma zmanjša za 1 ob brisanju).

* **Kriterij 3: prazen seznam ali napaka strežnika**
  * **Given:** V bazi ni vnosov ali pa pride do napake v komunikaciji s strežnikom.
  * **When:** Sistem poskuša pridobiti podatek o številu vnosov.
  * **Then:** Sistem prikaže vrednost 0 ter v konzoli izpiše ustrezno sporočilo o napaki, ne da bi se aplikacija sesula.

---

#### Podrobnosti implementacije

* **Backend:** 
  * Končna točka `GET /api/stroski/stevilo` v razredu `StrosekController`.
  * Poslovna logika v `StrosekService.vrniSteviloStroskov()`, ki uporablja `strosekRepository.count()`.
* **Frontend:** 
  * Stran `frontend/public/index.html` z ustreznim HTML elementom in ID-jem `steviloVnosov`.
  * Klic prek `fetch` API-ja in osveževanje vrednosti s pomočjo `innerText`.
* **Samodejno osveževanje:** 
  * Sproži se ob vsakem uspešnem nalaganju, dodajanju ali brisanju stroška.

---

#### Naloge (sub-issues)

| ID | Naziv | Opis |
| :--- | :--- | :--- |
| **T-05.1** | Backend: storitev in končna točka za števec | Dodati metodo za štetje v `StrosekService` in končno točko `GET /api/stroski/stevilo` v `StrosekController` ter preveriti pravilnost izpisa. |
| **T-05.2** | Frontend: prikaz in osveževanje števca | V `index.html` dodati element za prikaz števila, JavaScript funkcijo `osveziStevec()` ter poskrbeti za samodejno osveževanje ob dodajanju in brisanju stroškov. |

---

#### Definition of Ready: pregled pred implementacijo

| Zgodba | Jasno definirana | Sprejemni kriteriji jasni in merljivi | Ekipa razume namen | Podrobnosti implementacije zapisane |
| :---: | :---: | :---: | :---: | :---: |
| **US-01** | ✔ | ✔ | ✔ | ✔ |
| **US-02** | ✔ | ✔ | ✔ | ✔ |
| **US-03** | ✔ | ✔ | ✔ | ✔ |
| **US-04** | ✔ | ✔ | ✔ | ✔ |
| **US-05** | ✔ | ✔ | ✔ | ✔ |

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

## US-07: Pregled in upravljanje lastnih stroškov prijavljenega uporabnika

- **Odgovorni član:** Ana Dušak
- **Ocenjena zahtevnost naloge:** 5 story points (srednje zahtevna)
- **GitHub Issue:** #17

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
| **T-07.1** | Backend: filtriranje stroškov, vsote in števca po `uporabnikId` | Posodobiti metode v `StrosekController`, `StrosekService` in `StrosekRepository`, da podpirajo filtriranje stroškov ter izračun skupne vsote in števila vnosov glede na `uporabnikId`. |
| **T-07.2** | Frontend: pošiljanje `uporabnikId` in shranjevanje stroškov na prijavljenega uporabnika | V `index.html` dodati posredovanje `uporabnikId` pri nalaganju tabele, iskanju, filtriranju, vsoti in števcu ter priložiti objekt `uporabnik` ob ustvarjanju stroška. |

### Definition of Ready: pregled pred implementacijo

| Zgodba | Jasno definirana | Sprejemni kriteriji jasni in merljivi | Ekipa razume namen | Podrobnosti implementacije zapisane |
| :--- | :---: | :---: | :---: | :---: |
| **US-07** | ✔ | ✔ | ✔ | ✔ |




