# PnlPonude — plan forme i funkcionalnosti

Ovaj dokument opisuje šta treba da postoji na panelu **Ponude** pre nego što se
napiše funkcionalnost. Cilj je da se kroz jednu formu pokriju sve CRUD operacije,
ali da kod ostane jednostavan za početnika.

> **Status:** funkcionalnost je implementirana u `src/foodshare/PnlPonude.java`.
> Tabela koristi model i kolone postavljene u GUI builderu; kod samo prazni i
> puni redove. Tekstovi, raspored i širine komponenti se podešavaju u GUI
> builderu, ne u kodu.

---

## 1. Šta panel radi

Panel služi za upravljanje ponudama hrane (`ponuda_hrane`).

| Uloga | Šta vidi u tabeli | Nova | Izmena | Otkaži | Obriši |
|---|---|---|---|---|---|
| Administrator | sve ponude | ne | da | da | da |
| Običan korisnik / donator | samo svoje ponude | da | ne | ne | ne |
| Samo primalac | tuđe dostupne ponude | ne | ne | ne | ne |

Napomene:

- **Administrator** ne može da kreira ponudu jer baza (trigger `trg_ponuda_bi`)
  dozvoljava insert samo aktivnoj organizaciji koja je donator. Zato se dugme
  **Nova ponuda** adminu sakriva. Administrator klikom na red puni formu i menja
  postojeću ponudu.
- **Običan korisnik** (donator) dobija praznu formu za novu ponudu i u tabeli
  vidi samo svoje prethodne ponude. Klik na red mu ne menja formu — forma mu je
  uvek režim „Nova ponuda“.
- **Samo primalac** koristi ovaj panel samo za pregled dostupnih tuđih ponuda.
  Forma mu je disable-ovana.
- Status ponude se **ne menja ručno** u formi. Status menjaju baza/trigeri i
  dugme **Otkaži ponudu**.
- Ako kasnije poželiš da i običan korisnik menja ili otkazuje svoje ponude, to je
  mala izmena — samo se promeni uslov za `btnSacuvaj` / `btnOtkaziPonudu`.

---

## 2. Predlog izgleda

```
┌─────────────────────────────────────────────────────────────────────────────┐
│ Pretraga: [__________________]  Kategorija: [Sve kategorije ▾]               │
│ Status: [Svi statusi ▾]  [Traži]                                            │
├───────────────────────────────────────────────┬─────────────────────────────┤
│ Tabela ponuda                                 │ Forma                       │
│                                               │                             │
│ ID │ Naziv │ Kategorija │ Količina │ ...      │ Nova ponuda / Izmena #5     │
│                                               │ Naziv:       [___________]  │
│                                               │ Kategorija:  [________▾]    │
│                                               │ Količina:    [____] [kg ▾]  │
│                                               │ Rok:         [dd.MM.yyyy]   │
│                                               │ Početak:     [dd.MM.yyyy HH:mm] │
│                                               │ Kraj:        [dd.MM.yyyy HH:mm] │
│                                               │ Grad:        [___________]  │
│                                               │ Adresa:      [___________]  │
│                                               │ Uslovi:      [___________]  │
│                                               │ Opis:        [___________]  │
│                                               │ [Sačuvaj] [Poništi]         │
├───────────────────────────────────────────────┴─────────────────────────────┤
│ [Nova ponuda] [Obriši] [Otkaži ponudu] [Osveži]      lblPoruka              │
└─────────────────────────────────────────────────────────────────────────────┘
```

Preporučeni layout panela:

- `PnlPonude` → `BorderLayout`
  - `NORTH` → `pnlFilter`
  - `CENTER` → `jSplitPane1`
    - levo → `scrTabela` (tabela)
    - desno → `scrForma` (forma, može da se skroluje)
  - `SOUTH` → `pnlDugmad` (donja dugmad)

Može i drugačiji raspored, bitno je da imena komponenti ostanu ista.

---

## 3. Komponente — tačna imena i tekstovi

### 3.1. Filter iznad tabele (`pnlFilter`)

| Name | Tip | Tekst / stavke | Napomena |
|---|---|---|---|
| `lblPretraga` | `JLabel` | `Pretraga (naziv ili grad):` | |
| `txtPretraga` | `JTextField` | prazno | tooltip: `Unesite deo naziva ili grada` |
| `lblFilterKategorija` | `JLabel` | `Kategorija:` | |
| `cmbFilterKategorija` | `JComboBox<String>` | prvo `Sve kategorije` | ostale kategorije se pune iz baze |
| `lblFilterStatus` | `JLabel` | `Status:` | |
| `cmbFilterStatus` | `JComboBox<String>` | vidi 3.4. | |
| `btnPretrazi` | `JButton` | `Traži` | |

### 3.2. Tabela

| Name | Tip | Napomena |
|---|---|---|
| `scrTabela` | `JScrollPane` | obavezno roditelj tabele; daje zaglavlje i skrolbar |
| `tblPonude` | `JTable` | selekcija jednog reda |

U NetBeans-u je najlakše da iz palete prevučeš **Table** direktno na panel —
NetBeans automatski napravi `JScrollPane` oko nje. U Navigatoru tada mora da
stoji:

```
PnlPonude
└── scrTabela
    └── tblPonude
```

Ako tabela nije unutar scroll pane-a, zaglavlje i skrolovanje neće raditi kako
treba. Model i kolone ću postaviti u kodu, pa nije potrebno ručno da ih
podešavaš kroz „Table Contents“.

Kolone tabele, tačno ovim redom:

| Indeks | Naziv kolone | Širina (predlog) |
|---|---|---|
| 0 | `ID` | 45 |
| 1 | `Naziv` | 150 |
| 2 | `Kategorija` | 110 |
| 3 | `Količina` | 70 |
| 4 | `Preostalo` | 75 |
| 5 | `JM` | 55 |
| 6 | `Rok` | 85 |
| 7 | `Grad` | 95 |
| 8 | `Status` | 90 |

`ID` je prva kolona i kod će iz nje čitati `ponuda_hrane_id`. Ne treba je
skrivati — tako je kod jednostavniji.

### 3.3. Forma desno (`pnlForma` unutar `scrForma`)

| Name | Tip | Tekst | Napomena |
|---|---|---|---|
| `lblNaslovForme` | `JLabel` | `Nova ponuda` | bold; kod menja u `Izmena ponude #ID` |
| `lblNaziv` | `JLabel` | `Naziv:` | |
| `txtNaziv` | `JTextField` | prazno | max 100 karaktera |
| `lblKategorija` | `JLabel` | `Kategorija:` | |
| `cmbKategorija` | `JComboBox<String>` | prazno | puni se iz baze |
| `lblKolicina` | `JLabel` | `Količina:` | |
| `txtKolicina` | `JTextField` | prazno | dozvoljen decimalni zarez |
| `lblJedinicaMere` | `JLabel` | `Jedinica mere:` | |
| `cmbJedinicaMere` | `JComboBox<String>` | `kg`, `l`, `kom`, `pakovanje` | |
| `lblRokUpotrebe` | `JLabel` | `Rok upotrebe:` | |
| `spnRokUpotrebe` | `JSpinner` | `dd.MM.yyyy` | samo datum |
| `lblPocetakPreuzimanja` | `JLabel` | `Početak preuzimanja:` | |
| `spnPocetakPreuzimanja` | `JSpinner` | `dd.MM.yyyy HH:mm` | datum + vreme |
| `lblKrajPreuzimanja` | `JLabel` | `Kraj preuzimanja:` | |
| `spnKrajPreuzimanja` | `JSpinner` | `dd.MM.yyyy HH:mm` | datum + vreme |
| `lblGrad` | `JLabel` | `Grad:` | |
| `txtGrad` | `JTextField` | prazno | |
| `lblAdresaPreuzimanja` | `JLabel` | `Adresa preuzimanja:` | |
| `txtAdresaPreuzimanja` | `JTextField` | prazno | |
| `lblUsloviCuvanja` | `JLabel` | `Uslovi čuvanja:` | |
| `txtUsloviCuvanja` | `JTextField` | prazno | nije obavezno |
| `lblOpis` | `JLabel` | `Opis:` | |
| `scrOpis` | `JScrollPane` | — | sadrži `txtOpis` |
| `txtOpis` | `JTextArea` | prazno | 3 reda, `lineWrap`, `wrapStyleWord` |
| `btnSacuvaj` | `JButton` | `Sačuvaj` | admin: update izabrane; korisnik: insert nove |
| `btnPonisti` | `JButton` | `Poništi` | čisti formu i selekciju |

> `spnRokUpotrebe`, `spnPocetakPreuzimanja` i `spnKrajPreuzimanja` mogu biti
> obični `JSpinner` sa `SpinnerDateModel`. Formati se postavljaju u kodu preko
> `JSpinner.DateEditor`. Ako ti je lakše, možeš staviti i `JTextField`, ali onda
> u kodu moram ručno da parsiram datum — spinner je sigurniji.

### 3.4. Donja dugmad (`pnlDugmad`)

| Name | Tip | Tekst | Kada je aktivan |
|---|---|---|---|
| `btnNovaPonuda` | `JButton` | `Nova ponuda` | samo običan korisnik / donator |
| `btnObrisi` | `JButton` | `Obriši` | samo admin, kad je izabran red |
| `btnOtkaziPonudu` | `JButton` | `Otkaži ponudu` | samo admin, kad je izabran red |
| `btnOsvezi` | `JButton` | `Osveži` | opciono; u implementaciji nije dodat jer se tabela osvežava na izbor taba, `Traži` i posle svake izmene |
| `lblPoruka` | `JLabel` | `Izaberite ponudu u tabeli ili kliknite Nova ponuda.` | opciono; u implementaciji se poruke prikazuju kroz `JOptionPane`, a naslov forme glumi status |

### 3.5. Combo box — stavke koje se postavljaju odmah

`cmbJedinicaMere`:

```
kg
l
kom
pakovanje
```

`cmbFilterStatus`:

```
Svi statusi
dostupna
rezervisana
preuzeta
otkazana
istekla
```

`cmbFilterKategorija` i `cmbKategorija` se pune iz baze:

```sql
SELECT kategorija_hrane_id, naziv
FROM kategorija_hrane
WHERE aktivna = 1
ORDER BY naziv;
```

Kod pamti ID-eve u istoj listi (`List<Integer> idKategorija`) da bi iz
`getSelectedIndex()` dobio `kategorija_hrane_id`.

---

## 4. Polja forme → kolone u bazi

| Polje na formi | Kolona | Tip / pravilo |
|---|---|---|
| `txtNaziv` | `naziv` | varchar(100), obavezno |
| `cmbKategorija` | `kategorija_hrane_id` | int, obavezno |
| `txtKolicina` | `kolicina` | decimal(10,2), > 0 |
| `cmbJedinicaMere` | `jedinica_mere` | enum |
| `spnRokUpotrebe` | `rok_upotrebe` | date, obavezno |
| `spnPocetakPreuzimanja` | `pocetak_preuzimanja` | datetime, obavezno |
| `spnKrajPreuzimanja` | `kraj_preuzimanja` | datetime, obavezno |
| `txtGrad` | `grad` | varchar(100), obavezno |
| `txtAdresaPreuzimanja` | `adresa_preuzimanja` | varchar(255), obavezno |
| `txtUsloviCuvanja` | `uslovi_cuvanja` | varchar(255), nije obavezno |
| `txtOpis` | `opis` | text, nije obavezno |

Kolone koje forma **ne dira**:

- `donator_id` — na insertu je `Sesija.getId()`, na updateu ostaje isti.
- `preostala_kolicina` — baza/trigger je postavlja na `kolicina` pri insertu i
  koriguje pri promeni količine.
- `status` — podrazumevano `dostupna`; menja se preko otkazivanja i trigera.
- `datum_objave` — `DEFAULT current_timestamp()`.

---

## 5. CRUD — šta koje dugme radi

### Read

- `ucitajPonude()` puni tabelu.
- Upit je jedan `SELECT` sa `JOIN` na `kategorija_hrane`.
- Uslovi zavise od uloge:
  - admin: bez dodatnog uslova — vidi sve ponude;
  - običan korisnik / donator: `p.donator_id = ?` — vidi samo svoje ponude;
  - samo primalac: `p.donator_id <> ? AND p.status = 'dostupna'
    AND p.preostala_kolicina > 0 AND p.kraj_preuzimanja > NOW()`.
- Filteri se dodaju u `WHERE`:
  - pretraga: `(p.naziv LIKE ? OR p.grad LIKE ?)` sa `%tekst%`;
  - kategorija: `p.kategorija_hrane_id = ?`;
  - status: `p.status = ?`.
- **Klik na red puni formu samo administratoru.** Tada se poziva
  `popuniFormu(id)`:
  - `SELECT * FROM ponuda_hrane WHERE ponuda_hrane_id = ?`;
  - sva polja se popune (i opis, uslovi i datumi, ne samo vidljive kolone);
  - `idPonude` dobije vrednost ID-a;
  - `lblNaslovForme` postane `Izmena ponude #ID`.
- Običnom korisniku klik na red samo menja selekciju u tabeli. Njegova forma
  ostaje u režimu „Nova ponuda“ i ne popunjava se.

Ovo je najjednostavniji pristup: tabela nosi samo ID, a detalji se učitavaju
jednim malim upitom kada administrator izabere red.

### Create

Dugme **Nova ponuda** je vidljivo samo običnom korisniku / donatoru
(administrator ga ne vidi):

- `idPonude = 0`;
- `tblPonude.clearSelection()`;
- `ocistiFormu()`;
- `lblNaslovForme` = `Nova ponuda`;
- fokus na `txtNaziv`.

Dugme **Sačuvaj** radi insert ako je `idPonude == 0` (običan korisnik):

```sql
INSERT INTO ponuda_hrane
(donator_id, kategorija_hrane_id, naziv, opis, kolicina, jedinica_mere,
 rok_upotrebe, uslovi_cuvanja, grad, adresa_preuzimanja,
 pocetak_preuzimanja, kraj_preuzimanja)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
```

`donator_id` = `Sesija.getId()`. `preostala_kolicina` i `status` se ne šalju.

### Update

Ako je `idPonude > 0` **i korisnik je administrator**, **Sačuvaj** radi update:

```sql
UPDATE ponuda_hrane SET
    kategorija_hrane_id = ?, naziv = ?, opis = ?, kolicina = ?,
    jedinica_mere = ?, rok_upotrebe = ?, uslovi_cuvanja = ?,
    grad = ?, adresa_preuzimanja = ?, pocetak_preuzimanja = ?,
    kraj_preuzimanja = ?
WHERE ponuda_hrane_id = ?;
```

`donator_id` se ne menja. Ako se u međuvremenu promeni broj rezervisanih
komada, baza/trigger će prijaviti grešku — samo je prikaži korisniku.

### Delete

Dugme **Obriši** (vidi ga samo administrator):

1. proveri da je izabran red;
2. pitaj korisnika za potvrdu;
3. proveri da li ponuda ima zahteve:

```sql
SELECT COUNT(*) FROM zahtev WHERE ponuda_hrane_id = ?;
```

- ako ima zahteva → poruka: *Ponuda ima zahteve i ne može se obrisati. Koristi
  „Otkaži ponudu“.*
- ako nema → `DELETE FROM ponuda_hrane WHERE ponuda_hrane_id = ?`.

### Otkaži (logičko brisanje)

Dugme **Otkaži ponudu** (vidi ga samo administrator):

1. proveri da je izabran red;
2. potvrda;
3. proveri da li ima prihvaćenih zahteva:

```sql
SELECT COUNT(*) FROM zahtev
WHERE ponuda_hrane_id = ? AND status = 'prihvacen';
```

- ako ima → poruka da prvo treba otkazati prihvaćene zahteve;
- ako nema → pozovi proceduru:

```sql
CALL sp_otkazi_ponudu(?);
```

Procedura sama odbija zahteve na čekanju i postavlja ponudu na `otkazana`.
Ako baza ipak vrati grešku, prikaži `ex.getMessage()` u `JOptionPane`.

### Posle svake izmene

- `ucitajPonude()` — osveži tabelu;
- `ocistiFormu()` — vrati formu u početno stanje;
- `Evidencija.upisi("Ponuda", "Dodata ponuda: " + naziv);` (ili odgovarajući
  tekst za izmenu/brisanje/otkazivanje).

---

## 6. Validacija pre slanja u bazu

Sve poruke idu kroz `JOptionPane.showMessageDialog`.

- `txtNaziv` nije prazan i ima ≤ 100 karaktera.
- Kategorija je izabrana.
- `txtKolicina`:
  - zameni `,` sa `.`;
  - mora biti broj;
  - mora biti > 0;
  - max 2 decimale (zbog `decimal(10,2)`).
- `rok_upotrebe` nije u prošlosti.
- `pocetak_preuzimanja < kraj_preuzimanja`.
- `kraj_preuzimanja` je u budućnosti (baza to traži).
- Datum kraja preuzimanja nije posle `rok_upotrebe`
  (baza ima `chk_ponuda_rok`).
- `txtGrad` i `txtAdresaPreuzimanja` nisu prazni.
- Za administratora: ponuda se menja samo ako je `status` `dostupna` ili
  `rezervisana`. Za `preuzeta`, `otkazana` i `istekla` forma je read-only.
- Ako administrator snizi količinu ispod već rezervisane, baza će baciti grešku —
  uhvati `SQLException` i prikaži poruku.

---

## 7. Datumi i spinneri

U konstruktoru (ili odmah posle `initComponents`) podesiti:

- `spnRokUpotrebe` → `new SpinnerDateModel()`, editor format `dd.MM.yyyy`;
- `spnPocetakPreuzimanja` → editor format `dd.MM.yyyy HH:mm`;
- `spnKrajPreuzimanja` → editor format `dd.MM.yyyy HH:mm`.

Početne vrednosti:

- rok upotrebe: danas + 3 dana;
- početak preuzimanja: sada + 1 sat;
- kraj preuzimanja: sada + 2 sata.

Konverzija je jednostavna preko `getTime()`:

```java
java.util.Date d = (java.util.Date) spnRokUpotrebe.getValue();
java.sql.Date rok = new java.sql.Date(d.getTime());

java.sql.Timestamp pocetak =
        new java.sql.Timestamp(((java.util.Date) spnPocetakPreuzimanja.getValue()).getTime());
```

Isto važi i za `kraj`.

---

## 8. Ponašanje po ulogama u kodu

U `refresh()` ili konstruktoru:

- `boolean jeAdmin = Sesija.jeAdmin();`
- `boolean jeDonator = Sesija.jeDonator();`
- `boolean mozeDaKreira = !jeAdmin && jeDonator;`
- `boolean mozeDaMenja = jeAdmin;`

Zatim:

- `btnNovaPonuda.setVisible(mozeDaKreira);`
- `btnObrisi.setVisible(mozeDaMenja);`
- `btnOtkaziPonudu.setVisible(mozeDaMenja);`
- `btnSacuvaj.setVisible(jeAdmin || mozeDaKreira);`
- Administratoru je `btnSacuvaj` disable-ovan dok ne izabere red; kada izabere
  red, forma se popuni i `btnSacuvaj` se uključi.
- Običnom korisniku je forma odmah u režimu „Nova ponuda“ i `btnSacuvaj` radi
  insert.
- Samo primaocu se disable-uju sva polja i sakrivaju sva dugmad za unos;
  `lblPoruka` = *„Ponude možete samo pregledati.“*
- `pnlForma.setEnabled(...)` ne gasi decu automatski — zato se polja gase
  pojedinačno kroz mali pomoćni metod `omoguciFormu(boolean)`.

Panel mora da implementira `Refresh`, jer `FrmMain` osvežava tab kada se izabere.
Time se dobija i „read“ osvežavanje bez posebnog dugmeta.

---

## 9. Šta je potrebno da uradiš u NetBeans-u

1. Otvori `PnlPonude.java` u GUI builderu.
2. Postavi layout i dodaj komponente iz tabele iznad.
3. **Obavezno zadrži tačna imena** (`txtNaziv`, `cmbKategorija`, ...). Ako nešto
   preimenuješ, javi mi novo ime.
4. Tabelu samo dodaj i preimenuj u `tblPonude`; model i 9 kolona ću postaviti u
   kodu (lakše je nego ručno kroz „Table Contents“).
5. U `cmbJedinicaMere` i `cmbFilterStatus` unesi stavke navedene u 3.5.
6. `cmbKategorija` i `cmbFilterKategorija` ostavi prazne (osim prve stavke
   `Sve kategorije` u filteru) — puniću ih iz baze.
7. **Ne dodaj `ActionListener`-e u GUI builderu.** Veze ću napisati u
   konstruktoru, kao što je urađeno u `PnlPocetna`.
8. Ne dodaj `Refresh` ni SQL kod — to radim u sledećem koraku.
9. Kada završiš, pokreni `Clean and Build` da proverimo da forma kompajlira.
10. Pošalji mi poruku da je forma spremna (i eventualne promene imena).

---

## 10. Šta ću ja napisati u sledećem koraku

U `PnlPonude.java`:

- `implements Refresh`;
- `refresh()` — puni kategorije, tabelu i čisti formu;
- `ucitajKategorije()`;
- `ucitajPonude()` — jedan `SELECT` sa ulogom i filterima;
- `popuniFormu(int id)` — poziva se samo za administratora;
- `ocistiFormu()`;
- `omoguciFormu(boolean)` — uključuje/isključuje sva polja;
- `sacuvaj()` — insert za običnog korisnika, update za administratora, uz
  validaciju i `Evidencija`;
- `obrisi()` — provera zahteva + delete (admin);
- `otkazi()` — provera prihvaćenih zahteva + `CALL sp_otkazi_ponudu` (admin);
- pomoćne metode za datum, broj i poruke.

Sve u istom stilu kao `PnlPocetna`: `try (Connection c = Konekcija.otvori();
PreparedStatement ps = ...)`, bez dodatnih framework-a.

---

## 11. Kasnije (nije za prvu verziju)

- dvoklik na red otvara `DlgDetalji` sa svim podacima;
- obaveštenje adminima kada se pojavi nova ponuda (`Obavestenja.upisiAdminima`);
- sortiranje tabele klikom na zaglavlje;
- štampanje/izvoz ponuda;
- poseban prekidač „moje ponude / sve dostupne“ za donatore.
