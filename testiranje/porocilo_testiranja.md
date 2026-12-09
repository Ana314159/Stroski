# Skupno poročilo o unit testiranju

**Projekt:** Stroski – aplikacija za spremljanje stroškov  
**Zaledni del:** Java 17, Spring Boot 3.2  
**Testno okolje:** JUnit 5, Mockito, AssertJ in Spring MockMvc

## 1. Opis testiranja

Za testiranje zalednega dela aplikacije za spremljanje stroškov smo uporabili JUnit 5 in Mockito. S pomočjo testnih dvojnikov (mockov) smo preverjali poslovno logiko in delovanje HTTP vmesnika brez potrebe po zagonu celotnega strežnika ali povezavi s pravo podatkovno bazo PostgreSQL.

Testiranje je zajemalo štiri glavna področja:

- Registracijo uporabnikov.
- Prijavo uporabnikov.
- Delovanje mesečnega limita.
- Preverjanje HTTP zahtevkov in odgovorov pri registraciji.

### 1.1 Registracija uporabnikov (`UporabnikTest`)

Testirali smo poslovno logiko metode `UporabnikService.registriraj`.

| Test | Kaj preizkuša | Zakaj je pomemben |
|---|---|---|
| `registriraj_veljavniPodatki_shraniUporabnikaZHashiranimGeslom` (pozitiven) | Preverja registracijo z veljavnimi podatki, odstranjevanje odvečnih presledkov, normalizacijo e-naslova, hashiranje gesla ter nastavitev privzete vloge in datuma. | Zagotavlja varno shranjevanje gesel in preprečuje podvajanje računov zaradi različnih zapisov e-naslova. |
| `registriraj_zasedenoUporabniskoIme_vrzeIzjemoBrezShranjevanja` (negativen) | Preverja, ali zasedeno uporabniško ime sproži `PodvojenUporabnikException` za polje `uporabniskoIme`, brez shranjevanja uporabnika in hashiranja gesla. | Preprečuje registracijo več uporabnikov z enakim uporabniškim imenom. |
| `registriraj_zasedenEmail_vrzeIzjemoBrezShranjevanja` (negativen) | Preverja, ali že obstoječ e-naslov, tudi z drugačno velikostjo črk ali presledki, sproži ustrezno izjemo. | Preprečuje uporabo istega e-naslova pri več uporabniških računih. |
| `registriraj_krsitevOmejitveVBazi_vrzePodvojenUporabnikException` (negativen) | Preverja pretvorbo izjeme `DataIntegrityViolationException` v `PodvojenUporabnikException`, kadar podatkovna baza zavrne zapis zaradi unikatne omejitve. | Zagotavlja razumljivo napako za uporabnika namesto splošne napake HTTP 500. |

### 1.2 Registracija – HTTP vmesnik (`AuthControllerTest`)

Testirali smo tudi HTTP sloj registracije uporabnikov prek zahtevka `POST /api/auth/registracija`.

| Test | Kaj preizkuša | Zakaj je pomemben |
|---|---|---|
| `registracija_veljavniPodatki_vrne201BrezGesla` (pozitiven) | Preverja, ali uspešna registracija vrne HTTP status 201 in ustrezno telo odgovora, ki ne vsebuje gesla ali njegovega hasha. | Zagotavlja, da občutljivi podatki o geslu niso posredovani odjemalcu. |
| `registracija_neveljavniVnos_vrne400InNeKlicaServisa` (negativen, parametriziran – 5 primerov) | Preverja neveljavne vnose, kot so prekratko ali neveljavno uporabniško ime, e-naslov brez znaka @, prekratko geslo in geslo brez številke. Pričakovan je status 400, servis pa se ne sme poklicati. | Preverja validacijska pravila iz `RegistracijaZahteva` in pravilno delovanje `GlobalniHandlerNapak`. |
| `registracija_podvojenUporabnik_vrne409` (negativen) | Preverja, ali se `PodvojenUporabnikException` pravilno preslika v HTTP status 409 z napako pri ustreznem polju. | Omogoča pravilno prikazovanje napak na uporabniškem vmesniku. |

### 1.3 Prijava uporabnika (`UporabnikServiceTest`)

Testirali smo poslovno logiko metode `UporabnikService.prijavi`, ki omogoča prijavo uporabnika z uporabniškim imenom ali e-poštnim naslovom.

| Test | Kaj preizkuša | Zakaj je pomemben |
|---|---|---|
| `prijavi_veljavnoUporabniskoIme_vrneUporabnika` (pozitiven) | Preverja prijavo z veljavnim uporabniškim imenom, odvečnimi presledki na začetku in koncu ter pravilnim geslom. | Zagotavlja, da sistem pravilno obreže presledke, poišče uporabnika ne glede na velikost črk in vrne ustreznega prijavljenega uporabnika. |
| `prijavi_veljavenEmail_vrneUporabnika` (pozitiven) | Preverja prijavo z e-poštnim naslovom, ki vsebuje velike črke in presledke, ter ujemajočim se geslom. | Preverja, da vnos z znakom `@` preusmeri iskanje na e-poštni naslov (`findByEmailIgnoreCase`) in normalizira zapis na male črke. |
| `prijavi_neobstojecUporabnik_vrze401Unauthorized` (negativen) | Preverja prijavo z uporabniškim imenom, ki ne obstaja v bazi. Pričakovana je izjema `ResponseStatusException` s statusom `401 UNAUTHORIZED`, brez preverjanja gesla. | Preprečuje nepooblaščen dostop in zagotavlja enotno obravnavo neveljavnih prijavnih podatkov. |
| `prijavi_neobstojecEmail_vrze401Unauthorized` (negativen) | Preverja prijavo z e-poštnim naslovom, ki ga ni v podatkovni bazi. Pričakovan je status `401 UNAUTHORIZED`. | Zagotavlja varno zavrnitev prijave brez razkrivanja podrobnosti o obstoju uporabniškega računa. |
| `prijavi_napacnoGeslo_vrze401Unauthorized` (negativen) | Preverja prijavo obstoječega uporabnika z napačnim geslom. Metoda `PasswordEncoder.matches` vrne `false`, zato se sproži izjema s statusom `401 UNAUTHORIZED`. | Varuje uporabniške račune in potrjuje, da se prijava zavrne, kadar se geslo ne ujema z zgoščeno vrednostjo. |

Vsi enotni testi v `UporabnikServiceTest` za funkcionalnost prijave (5/5) so uspešno prestali brez odkritih napak v poslovni logiki prijave.



### 1.4 Mesečni limit (`LimitServiceTest`)

Testirali smo funkcionalnost mesečnega limita, predvsem izračun porabe, preostanka in shranjevanje limita.

| Test | Kaj preizkuša | Zakaj je pomemben |
|---|---|---|
| `pridobi_razlicnaPorabaGledeNaLimit_vrnePravilenIzracun` (parametriziran) | Preverja različne vrednosti porabe glede na limit: porabo pod limitom, natančno dosežen limit in prekoračitev limita. | Zagotavlja pravilen izračun preostanka in pravilno nastavitev zastavice `prekoracen`. |
| `pridobi_brezNastavljenegaLimita_vrneNullLimitInPreostanek` (pozitiven) | Preverja stanje, ko za izbrani mesec limit še ni nastavljen, stroški pa že obstajajo. | Zagotavlja, da aplikacija pravilno vrne `limit = null`, `preostanek = null` in `prekoracen = false`, brez napake `NullPointerException`. |
| `shrani_novMesecniLimit_shraniZnesekInVrnePosodobljenoStanje` (pozitiven) | Preverja shranjevanje novega mesečnega limita, zaokroževanje na dve decimalni mesti, klic metode `save` in izračun posodobljenega stanja. | Zagotavlja pravilno decimalno natančnost zneskov in pravilno posodobitev preostanka. |
| `shrani_neveljavenFormatMeseca_vrzeIzjemoBrezaShranjevanja` (negativen) | Preverja zavrnitev neveljavnega formata meseca, na primer `2026-13`. Pričakovana je izjema `DateTimeParseException`, brez shranjevanja v repozitorij. | Preprečuje zapisovanje neveljavnih časovnih obdobij v podatkovno bazo. |

## 2. Uporabljena orodja in anotacije

Pri implementaciji testov smo uporabili naslednja orodja:

- **JUnit 5** – izvajanje in organizacija unit testov.
- **Mockito** – ustvarjanje lažnih objektov (mockov) za repozitorije in druge odvisnosti.
- **AssertJ** – preverjanje rezultatov in pričakovanih vrednosti.
- **Spring MockMvc** – testiranje HTTP zahtevkov in odgovorov.
- **Spring `@WebMvcTest`** – testiranje kontrolerjev brez zagona celotne aplikacije.

Uporabljene anotacije:

`@ExtendWith(MockitoExtension.class)`, `@Mock`, `@Captor`, `@BeforeEach`, `@Test`, `@DisplayName`, `@ParameterizedTest`, `@CsvSource`, `@ValueSource`, `@WebMvcTest`, `@MockBean` in `@Autowired`.

## 3. Člani skupine in odgovornosti

| Član skupine | Odgovornost | Testni razredi |
|---|---|---|
| Jakob Strmčnik | Razvoj in izvedba testov za registracijo uporabnikov ter preverjanje HTTP vmesnika za registracijo. | `UporabnikServiceTest`, `AuthControllerTest` |
| Kaja Bohorč | Razvoj in izvedba testov za funkcionalnost mesečnega limita. | `LimitServiceTest` |
| Ana Dušak | Razvoj in izvedba testov za prijavo uporabnika (5 testov). | `UporabnikServiceTest` |

## 4. Analiza uspešnosti testiranja

S testiranjem smo preverili pozitivne in negativne scenarije delovanja aplikacije.

Rezultati so pokazali naslednje:

- **Registracija uporabnikov:** Testi so potrdili pravilno normalizacijo e-naslovov, varno hashiranje gesel, nastavitev privzetih podatkov ter pravilno zavračanje podvojenih uporabnikov.
- **HTTP vmesnik registracije:** Preverili smo pravilne statusne kode 201, 400 in 409 ter zagotovili, da se občutljivi podatki ne vračajo v odgovoru.
- **Prijava uporabnikov:** Testi so potrdili pravilno prijavo z uporabniškim imenom in e-poštnim naslovom, normalizacijo vnosov ter zavračanje prijav z neobstoječim uporabnikom ali napačnim geslom. Vseh 5 testov je bilo uspešnih.
- **Mesečni limit:** Testi so potrdili pravilen izračun preostanka, zaznavanje prekoračitve, shranjevanje limita in zavračanje neveljavnega formata meseca.

### Zagon testov

Teste lahko zaženemo z ukazom:

```bash
cd backend
./mvnw test
```

Vsi končni unit testi so bili uspešno zagnani.

**Opomba:** Pri izvajanju testov na Java 25 je bilo zaradi združljivosti Mockito/Byte Buddy potrebno uporabiti JVM zastavico `-Dnet.bytebuddy.experimental=true`. Projekt je sicer zasnovan za Java 17.

## 5. Zaključek

Z izvedenim unit testiranjem smo preverili ključne funkcionalnosti zalednega dela aplikacije za spremljanje stroškov. Testi pokrivajo tako pravilno delovanje pri veljavnih podatkih kot tudi obravnavo različnih napak in neveljavnih vnosov.

Uporaba JUnit 5, Mockito in MockMvc nam je omogočila izolirano testiranje posameznih komponent brez potrebe po zagonu celotnega sistema ali povezavi s pravo podatkovno bazo.

Na podlagi rezultatov lahko zaključimo, da so testirane funkcionalnosti delovale skladno s pričakovanji in da so bili vsi izvedeni testi uspešni.