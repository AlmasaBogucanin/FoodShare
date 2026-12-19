# FoodShare — redizajn: full screen + PnlPonude (konačan plan)

Ovaj plan je rađen prema trenutnom kodu u projektu (`FrmMain`, `PnlPonude`,
`DlgDetalji`, `FoodShare`) i prema dve slike (Početna i Ponude).

Cilj prve faze: **glavni prozor preko celog ekrana**, moderan izgled (FlatLaf)
i **Ponude** da liče na sliku. Ostali paneli se ne diraju sadržinski — kasnije
samo primene isti šablon.

---

## 1. Najvažnije odluke (prvo ovo pročitati)

### 1.1. Šta je šta u Swingu

| Pojam | Šta je | Kako se ponaša |
|---|---|---|
| `JFrame` | glavni prozor aplikacije (`FrmMain`, `LoginFrm`, `FrmRegistracija`) | maksimizuje se preko celog ekrana |
| `JPanel` | sadržaj unutar glavnog prozora (`PnlPonude`, `PnlPocetna`, ...) | sam se rasteže u zavisnosti od layouta, **ne stavljati fiksne dimenzije** |
| `JDialog` | modalna forma preko glavnog prozora (`DlgPonuda`, `DlgDetalji`) | otvara se centrirano, blokira glavni prozor dok se ne zatvori; **nije preko celog ekrana** |

Zato „forme preko celog ekrana" znači: **glavni prozori (JFrame) su maksimizovani**.
Forma za dodavanje/izmenu ponude je **modalni JDialog**, centriran, normalne
veličine (npr. 560–700 px širine). To je standardni desktop obrazac i ne treba
ga maksimizovati.

### 1.2. Zašto trenutno izgleda „upitno"

1. `FrmMain` se ne maksimizuje, a ima `minimumSize(1300, 900)` što na laptopu
   odmah pravi problem.
2. `PnlPonude` ima fiksne dimenzije u `.form` fajlu, čak i kontradiktorne:
   `maximumSize(1000, 616)`, `minimumSize(1188, 616)`, `preferredSize(1350, 640)`.
3. Ceo panel je u jednom velikom `GroupLayout`-u sa ručno upisanim razmacima
   (34, 54, 110...). Kad se prozor promeni, sve se razmiče.
4. Forma za unos je **ugurana desno pored tabele** (`pnlForma`) umesto da se
   otvara u dijalogu. Zato je sve zbijeno i „svaka forma izgleda slično".
5. Nema FlatLaf teme (u projektu je samo `mysql-connector` jar; L&F se postavlja
   na system/Nimbus), pa nema zaobljenih dugmadi, lepih scrollbar-ova, boja.
6. Tabela je standardna belo-siva, bez badge statusa, bez donatora, sa 9 kolona.

### 1.3. Pravilo za dalje

- **Ne vući komponente na slobodne pozicije** i ne koristiti GroupLayout za
  raspored cele strane. Koristiti `BorderLayout`, `BoxLayout`, `GridBagLayout`
  i `EmptyBorder` za padding.
- Fiksne dimenzije davati samo dugmadima, sidebar-u, ikonicama i malim
  labelama. Table, kartice i polja se rastežu.
- Boje, fontove, zaobljenja i padding držati na jednom mestu (`Boje`, `UI`
  helper klase), da bi svi paneli kasnije bili isti.

---

## 2. Faza 0 — tema (FlatLaf) i pomoćne klase

### 2.1. Dodati FlatLaf

1. Skini `flatlaf-3.6.jar` (ili noviju 3.x) sa https://www.formdev.com/flatlaf/
   i kopiraj ga u `lib/` pored `mysql-connector` jara.
2. U NetBeans-u: desni klik na projekat → **Properties → Libraries → Compile →
   Add JAR/Folder** → izaberi `lib/flatlaf-3.6.jar`. (Isto uradi i za Run ako
   NetBeans ne doda sam; obično doda.)
3. U `FoodShare.java` (to je glavna klasa projekta) pre `invokeLater`:

```java
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.UIManager;

public static void main(String[] args) {
    FlatLightLaf.setup();                 // obavezno pre pravljenja prozora
    // globalna podešavanja (može i u posebnoj UI.klasa)
    UIManager.put("defaultFont", new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
    UIManager.put("Button.arc", 12);
    UIManager.put("Component.arc", 12);
    UIManager.put("TextComponent.arc", 10);
    UIManager.put("Table.rowHeight", 42);
    UIManager.put("Table.showVerticalLines", false);
    // ... još po želji

    SwingUtilities.invokeLater(() -> new LoginFrm().setVisible(true));
}
```

4. U `FrmMain.main` (ako se koristi za direktno pokretanje) ukloniti Nimbus i
   postaviti `FlatLightLaf.setup()` na isto mesto.

### 2.2. Klase koje vredi napraviti odmah

- `Boje.java` — sve boje na jednom mestu:

```java
public final class Boje {
    public static final Color POZADINA   = new Color(0xF4F6F8);
    public static final Color KARTICA    = Color.WHITE;
    public static final Color BORDER     = new Color(0xE5E7EB);
    public static final Color SIDEBAR    = new Color(0x1E3D33);
    public static final Color SIDEBAR_AKTIV = new Color(0x2E6F56);
    public static final Color PRIMARNA   = new Color(0x1F9D6B);
    public static final Color TEKST      = new Color(0x1F2937);
    public static final Color TEKST_SLAB = new Color(0x6B7280);
    public static final Color ZELENA_BG  = new Color(0xD1FAE5);
    public static final Color ZELENA_TX  = new Color(0x047857);
    public static final Color NARANDZ_BG = new Color(0xFFEDD5);
    public static final Color NARANDZ_TX = new Color(0xB45309);
    public static final Color CRVENA_BG  = new Color(0xFEE2E2);
    public static final Color CRVENA_TX  = new Color(0xB91C1C);
    public static final Color SIVA_BG    = new Color(0xE5E7EB);
    public static final Color SIVA_TX    = new Color(0x4B5563);
    private Boje() {}
}
```

- `ZaobljeniPanel.java` — bela kartica sa zaobljenim uglovima i tankim
  okvirom (FlatLaf ne zaobljuje običan `JPanel`):

```java
public class ZaobljeniPanel extends JPanel {
    private final int arc;
    public ZaobljeniPanel(LayoutManager lm, int arc) {
        super(lm);
        this.arc = arc;
        setOpaque(false);
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Boje.KARTICA);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        g2.setColor(Boje.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        g2.dispose();
        super.paintComponent(g);
    }
}
```

- `UI.java` (opciono) — mali helperi:
  - `UI.padding(panel, 16, 20, 16, 20)` → `EmptyBorder`
  - `UI.dugmePrimarno(btn)` / `UI.dugmeSekundarno(btn)` / `UI.dugmeOpasno(btn)`
    preko `putClientProperty("FlatLaf.style", "...")` ili direktno boja.
  - `UI.fontNaslov(lbl)` (Segoe UI Bold 22), `UI.fontPodnaslov` (13, siva).

---

## 3. Faza 1 — full screen i okvir aplikacije (`FrmMain`)

Ovo je zajedničko za sve panele, pa se radi jednom.

### 3.1. Maksimizacija

U `FrmMain` konstruktoru, posle `initComponents()`:

```java
setExtendedState(getExtendedState() | JFrame.MAXIMIZED_BOTH);
```

- Ukloniti ili smanjiti `minimumSize` (npr. `new Dimension(1024, 700)`), da
  aplikacija može i na manjim ekranima.
- `setLocationRelativeTo(null)` nije obavezan kad je maksimiziran.
- Isto uraditi u `LoginFrm` i `FrmRegistracija` ako želiš da i one budu preko
  celog ekrana (sadržaj im centrirati karticom, npr. `GridBagLayout`).
- `DlgPonuda` i `DlgDetalji` se **ne** maksimizuju: `pack(); setLocationRelativeTo(parent);`.

### 3.2. Sidebar i tabovi — ostaju kao sada (bez CardLayout-a)

Odluka: **ne menjati strukturu `FrmMain`** (GroupLayout + `JTabbedPane` +
`pnlNavigacija` ostaju). Postojeća navigacija već radi (`prikaziTab`,
`refresh()`), pa nema potrebe za `CardLayout` ni za rušenjem tabova.

- U `FrmMain` uraditi samo maksimizaciju i po potrebi smanjiti `minimumSize`.
- Sidebar (`pnlNavigacija`) i dalje postoji i radi; kasnije, ako se želi slika,
  može samo da se **stilizuje** (boja, širina, font, aktivno dugme) bez
  prelaska na novi layout. To nije uslov za redizajn `PnlPonude`.
- `JTabbedPane` i njegova logika (otvaranje/zatvaranje tabova) se ne diraju.
- Sadržaj panela može da dobije pozadinu `Boje.POZADINA` (`#F4F6F8`) nezavisno
  od `FrmMain`-a.
- Kada se kasnije bude radio „lepši“ shell, tada se može razmotriti
  `BorderLayout` + `CardLayout`, ali to nije deo prve faze.

---

## 4. Faza 2 — „Dodaj ponudu": novi modalni `DlgPonuda` (JDialog)

### 4.1. Zašto JDialog, a ne nova JFrame ili forma u panelu

- **JDialog (modalan)** je pravi izbor: dok je otvoren, ne možeš slučajno da
  klikneš po tabeli; kada se zatvori, `setVisible(true)` se vrati i znaš da li
  je sačuvano (`jeSacuvano()`), pa osvežiš tabelu.
- Nova `JFrame` bi bila drugi prozor u taskbaru, nemodalna, komplikovano je
  vraćanje rezultata i čuvanje stanja.
- Forma unutar `PnlPonude` (kao sada `pnlForma`) je razlog zbog kog je panel
  pretrpan; izbaci je iz panela.

### 4.2. Kako se pravi u NetBeans-u

1. Desni klik na paket `foodshare` → **New → Other → Swing GUI Forms → JDialog
   Form** → ime `DlgPonuda` → Finish.
2. U GUI builderu podesi svojstva dijaloga:
   - `modal` = `true` (ili u kodu `super(parent, true)`),
   - `defaultCloseOperation` = `DISPOSE_ON_CLOSE`,
   - `resizable` = `false` (ili `true` ako će imati scroll),
   - `title` = `Nova ponuda` (kod menja u `Izmena ponude #ID`).
3. Komponente (zadrži ista imena kao ranije da se kod lakše prenese):
   `lblNaslovForme`, `lblNaziv`+`txtNaziv`, `lblKategorija`+`cmbKategorija`,
   `lblKolicina`+`txtKolicina`, `lblJedinicaMere`+`cmbJedinicaMere`,
   `lblRokUpotrebe`+`spnRokUpotrebe`, `lblPocetakPreuzimanja`+`spnPocetakPreuzimanja`,
   `lblKrajPreuzimanja`+`spnKrajPreuzimanja`, `lblGrad`+`txtGrad`,
   `lblAdresaPreuzimanja`+`txtAdresaPreuzimanja`, `lblUsloviCuvanja`+`txtUsloviCuvanja`,
   `lblOpis`+`scrOpis`/`txtOpis`, `btnSacuvaj`, `btnPonisti`.
   **Ne** stavljaj `ActionListener`-e u GUI builder; poveži ih u konstruktoru
   kao u `PnlPonude`.
4. Izgled dijaloga:
   - `BorderLayout` na content pane-u, `EmptyBorder(20, 24, 20, 24)`.
   - `NORTH`: naslov (Bold 20) + podnaslov (siva 12).
   - `CENTER`: forma u `GridBagLayout` (labela iznad polja ili levo, polja
     rastegnuta `weightx = 1`) — npr. 2 kolone:
     - red: Naziv (celom širinom)
     - red: Kategorija | Jedinica mere
     - red: Količina | Rok upotrebe
     - red: Početak preuzimanja | Kraj preuzimanja
     - red: Grad | Adresa preuzimanja
     - red: Uslovi čuvanja (celom širinom)
     - red: Opis (JTextArea u JScrollPane, 3–4 reda)
     Ako je visina velika, `CENTER` stavi u `JScrollPane` bez vidljivog okvira.
   - `SOUTH`: `pnlDugmad` sa `FlowLayout(RIGHT)`: `btnPonisti` (sekundarno) i
     `btnSacuvaj` (primarno zeleno). `getRootPane().setDefaultButton(btnSacuvaj);`
     ESC da zatvori dijalog (key binding ili `btnPonisti` kao cancel).
5. Kod u dijalogu:
   - polje `private Integer idPonude;` (null = nova, broj = izmena),
     `private boolean sacuvano = false;`
   - metode: `postaviPonudu(Integer id)` (učitava kategorije, ako je id != null
     puni polja iz baze i menja naslov; inače čisti formu i stavi podrazumevane
     datume), `sacuvaj()`, `validirajFormu()`, `parsirajKolicinu()`,
     `ocistiFormu()`, `jeSacuvano()`.
   - SQL, validacija i `Evidencija.upisi(...)` se **premeste iz `PnlPonude` u
     `DlgPonuda`** (insert za novu, update za izmenu). Na uspeh:
     `sacuvano = true; dispose();`. Na grešku: `JOptionPane` i dijalog ostaje
     otvoren.
   - `setLocationRelativeTo(parent)` pozvati posle `pack()` (najbolje u
     konstruktoru ili neposredno pre `setVisible(true)`).
6. Pozivanje iz `PnlPonude`:

```java
private void otvoriDijalogPonude(Integer id) {
    java.awt.Frame vlasnik = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
    DlgPonuda dlg = new DlgPonuda(vlasnik, true);
    dlg.postaviPonudu(id);          // null = nova ponuda, id = izmena
    dlg.setLocationRelativeTo(vlasnik);
    dlg.setVisible(true);           // blokira dok se dijalog ne zatvori
    if (dlg.jeSacuvano()) {
        refresh();                  // ponovo učita kategorije, tabelu, brojač
    }
}
```

- **Nova ponuda** (`btnNovaPonuda`, vidi ga samo donator): `otvoriDijalogPonude(null)`.
- **Izmeni** (`btnIzmeni`, samo admin i kad je izabran red): `otvoriDijalogPonude(izabraniId())`.
- Dvoklik na red: admin → izmena, ostali → detalji (ili samo detalji).
- Ako želiš da i donator menja svoje ponude, to je odvojena odluka (trenutno
  `sacuvaj()` ne dozvoljava izmenu osim adminu). Za prvu verziju zadrži
  postojeća pravila.

---

## 5. Faza 3 — novi izgled `PnlPonude`

### 5.1. Struktura panela (tačno ovo)

```
PnlPonude (JPanel, BorderLayout, EmptyBorder 24, pozadina #F4F6F8)
├─ pnlZaglavlje (NORTH, BorderLayout)
│  ├─ pnlNaslov (WEST, BoxLayout Y)
│  │  ├─ lblNaslovPanela  "Ponude hrane"            (Bold 22)
│  │  └─ lblPodnaslov     "Upravljanje aktivnim ponudama i donacijama (CRUD operacije)"  (13, siva)
│  └─ pnlAkcije (EAST, FlowLayout RIGHT, hgap 8)
│     ├─ btnNovaPonuda   "+ Nova ponuda"   (primarno zeleno, samo donator)
│     ├─ btnIzmeni       "Izmeni"          (sekundarno, samo admin, enable kad red izabran)
│     ├─ btnObrisi       "Obriši"          (crveno, samo admin, enable kad red izabran)
│     ├─ btnOtkaziPonudu "Otkaži ponudu"   (opciono u headeru ili u detaljima; samo admin)
│     ├─ btnDetalji      "Detalji"         (sekundarno, enable kad red izabran)
│     └─ btnOsvezi       "Osveži"          (sekundarno)
│
├─ pnlSadrzaj (CENTER, BorderLayout, vgap 16)
│  ├─ pnlFilter (NORTH, ZaobljeniPanel, BorderLayout/GridBagLayout, padding 12 16)
│  │  ├─ txtPretraga (placeholder "Pretraži ponude...", širina raste)
│  │  ├─ cmbFilterKategorija ("Sve kategorije" + iz baze)
│  │  ├─ cmbFilterStatus ("Svi statusi", dostupna, rezervisana, preuzeta, otkazana, istekla)
│  │  └─ btnPretrazi ("Traži" ili ikonica lupe)
│  │
│  └─ pnlTabela (CENTER, ZaobljeniPanel, BorderLayout, padding 12)
│     ├─ scrTabela (CENTER, bez vidljivog okvira, viewport providan)
│     │  └─ tblPonude
│     └─ pnlPodnozje (SOUTH, BorderLayout, padding top 10)
│        ├─ lblPrikazano (WEST) "Prikazano 1–8 od 48 stavki" (za sada stvarni broj redova)
│        └─ pnlStranice (EAST, FlowLayout) — opciono, tek kad uradiš pravu paginaciju
```

Napomena: u NetBeans GUI builderu je najlakše napraviti ovakvu hijerarhiju
preko `JPanel`-a iz palete i `BorderLayout`/`FlowLayout`/`BoxLayout`, a ne
preko jednog GroupLayout-a. Za `ZaobljeniPanel` možeš privremeno koristiti
običan `JPanel` sa belom pozadinom i borderom, pa ga zameniti kasnije.

### 5.2. Tabela — kolone i sadržaj

Kolone (tačno ovim redom):

| Indeks | Naslov | Širina | Sadržaj |
|---|---|---|---|
| 0 | `ID` | 60 | `#1042` (ili samo broj; renderer može dodati `#`) |
| 1 | `Naziv ponude` | rasteže se | `p.naziv` |
| 2 | `Kategorija` | 150 | `k.naziv` |
| 3 | `Količina` | 90 | `kolicina + " " + jedinica_mere`, npr. `15 kg` |
| 4 | `Rok trajanja` | 120 | `dd.MM.yyyy.` |
| 5 | `Donator` | 180 | `d.naziv_organizacije` (fallback ime + prezime) |
| 6 | `Status` | 120 | prikazni status (vidi 5.3) |

SQL za `ucitajPonude(Connection c)`:

```sql
SELECT p.ponuda_hrane_id, p.naziv, k.naziv AS kategorija,
       p.kolicina, p.jedinica_mere, p.rok_upotrebe,
       COALESCE(NULLIF(d.naziv_organizacije, ''),
                CONCAT(d.ime, ' ', d.prezime)) AS donator,
       p.status
FROM ponuda_hrane p
JOIN kategorija_hrane k ON k.kategorija_hrane_id = p.kategorija_hrane_id
JOIN korisnik d ON d.korisnik_id = p.donator_id
WHERE 1=1
  -- isti uslovi po ulozi i filteri kao sada
ORDER BY p.datum_objave DESC, p.ponuda_hrane_id DESC
```

Bitno: filter po statusu i dalje koristi pravi `p.status` iz baze; prikaz u
tabeli može biti drugačiji tekst.

Podešavanja tabele u konstruktoru (ne u GUI builderu):

```java
tblPonude.setDefaultEditor(Object.class, null);
tblPonude.setRowHeight(42);
tblPonude.setShowVerticalLines(false);
tblPonude.setShowHorizontalLines(true);
tblPonude.setGridColor(new Color(0xF1F3F5));
tblPonude.setIntercellSpacing(new Dimension(0, 0));
tblPonude.setSelectionBackground(new Color(0xE7F6EF));
tblPonude.setSelectionForeground(Boje.TEKST);
tblPonude.setFillsViewportHeight(true);
tblPonude.getTableHeader().setReorderingAllowed(false);
tblPonude.getTableHeader().setBackground(new Color(0xF9FAFB));
tblPonude.getTableHeader().setForeground(Boje.TEKST_SLAB);
tblPonude.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
tblPonude.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
```

- Širine kolona podesi kroz `TableColumnModel` (`setPreferredWidth`), npr. ID 60,
  Kategorija 150, Količina 90, Rok 120, Donator 180, Status 120, a Naziv neka
  popuni ostatak.
- Selekcija: `setSelectionMode(ListSelectionModel.SINGLE_SELECTION)`.
- `scrTabela.getViewport().setBackground(Color.WHITE)`, `scrTabela.setBorder(null)`.

### 5.3. Status badge (obojena pilula)

U bazi imamo: `dostupna`, `rezervisana`, `preuzeta`, `otkazana`, `istekla`.
Na slici su prikazi: `Aktivno` (zeleno), `Rezervisano` (narandžasto),
`Ističe uskoro` (crveno), `Preuzeto` (sivo), `Otkazano` (sivo/crveno).

Mapiranje u kodu:

```java
private static String prikazStatusa(String status, java.sql.Date rok) {
    if ("dostupna".equals(status) && rok != null
            && !rok.toLocalDate().isAfter(java.time.LocalDate.now().plusDays(2))) {
        return "istice_uskoro";
    }
    return status == null ? "" : status;
}
```

Renderer (`StatusRenderer extends DefaultTableCellRenderer`):

- na osnovu vrednosti bira tekst i boje:
  - `dostupna` → `Aktivno`, bg `ZELENA_BG`, text `ZELENA_TX`
  - `rezervisana` → `Rezervisano`, bg `NARANDZ_BG`, text `NARANDZ_TX`
  - `istice_uskoro` → `Ističe uskoro`, bg `CRVENA_BG`, text `CRVENA_TX`
  - `preuzeta` → `Preuzeto`, bg `SIVA_BG`, text `SIVA_TX`
  - `otkazana`/`istekla` → `Otkazano`/`Isteklo`, bg `SIVA_BG`/`CRVENA_BG`
- vraća `JPanel` (providan, `GridBagLayout`) sa `JLabel` unutra; `JLabel` je
  `setOpaque(false)` i u `paintComponent` crta zaobljen pravougaonik boje bg
  (ili koristi `BadgeLabel extends JLabel`), tekst boje text, padding 4/10.
- postavi renderer: `tblPonude.getColumnModel().getColumn(6).setCellRenderer(new StatusRenderer());`
- ID kolona može imati renderer koji dodaje `#` ispred broja (opciono).

### 5.4. Filter kartica i header

- `pnlFilter` je `ZaobljeniPanel` sa `GridBagLayout` u jednom redu:
  `txtPretraga` (weightx 1, min širina 250), `cmbFilterKategorija` (150),
  `cmbFilterStatus` (150), `btnPretrazi` (95). Svi isti visina ~36.
- Placeholder za pretragu: `txtPretraga.putClientProperty("JTextField.placeholderText", "Pretraži ponude...");`
- Ikona lupe: može Unicode „🔍" ili SVG; za prvu verziju može i tekst „Traži".
- Naslov i podnaslov: `lblNaslovPanela.setFont(new Font("Segoe UI", Font.BOLD, 22));`
  `lblPodnaslov.setForeground(Boje.TEKST_SLAB);`
- Dugmad u headeru:
  - primarno: FlatLaf style `"arc: 12; background: #1F9D6B; foreground: #FFFFFF; borderWidth: 0; hoverBackground: #25B27A; pressedBackground: #17855A; focusedBackground: #1F9D6B;"`
  - sekundarno: bela pozadina, sivi border, tamni tekst
  - opasno (Obriši): svetlo crvena pozadina, crven tekst (kao na slici)
  - visina dugmadi ~36, padding 10–14.
  - `+` u „+ Nova ponuda" može biti običan tekst.

### 5.5. Uloge i dugmad

Zadrži postojeća pravila iz koda:

| Uloga | Vidi u tabeli | Nova ponuda | Izmeni | Obriši | Otkaži | Detalji |
|---|---|---|---|---|---|---|
| Admin | sve | ne (baza ne dozvoljava insert) | da | da | da | da |
| Donator | svoje | da | ne (po trenutnom kodu) | ne | ne | da |
| Primalac | tuđe dostupne | ne | ne | ne | ne | da |

- `btnIzmeni`, `btnObrisi`, `btnDetalji` su `setEnabled(false)` dok nema
  selekcije; u `ListSelectionListener` ih uključi/isključi.
- Klik na red više ne puni formu (nema je u panelu); samo selektuje red i
  omogućava dugmad.
- `btnOsvezi` uvek vidljiv → `refresh()`.
- Poruke o uspehu posle dijaloga mogu biti `JOptionPane` (kao sada) ili mala
  labela u footeru; za prvu verziju ostavi `JOptionPane`.

---

## 6. Faza 4 — Detalji, brisanje, otkazivanje

- `btnDetalji` i dvoklik na red: pozovi `DlgDetalji` (već postoji) sa tekstom
  sastavljenim iz svih polja ponude (naziv, kategorija, količina/preostalo,
  rok, termin preuzimanja, grad, adresa, uslovi, opis, donator, status).
  U `DlgDetalji` dodati `setLocationRelativeTo(parent)` i po mogućstvu
  `setModal(true)` (u konstruktoru već prima `modal`).
- `btnObrisi` i `btnOtkaziPonudu`: zadržati postojeću logiku (`obrisi()`,
  `otkazi()`) — provera zahteva, potvrda, `sp_otkazi_ponudu`, `Evidencija`,
  pa `refresh()`.
- Posle svake akcije: `ucitajPonude(c)` + `ocistiSelekciju()` + ažuriraj
  `lblPrikazano`.

---

## 7. Faza 5 — poliranje (opciono, ali lepo)

1. **Brojač i paginacija**: na slici piše „Prikazano 1–8 od 48 stavki" i
   postoje brojevi strana. Nemoj stavljati lažne brojeve. Za početak stavi
   tačan broj učitаних redova: `"Prikazano " + model.getRowCount() + " stavki"`.
   Ako želiš pravu paginaciju: `SELECT COUNT(*)` sa istim `WHERE` + glavni upit
   sa `LIMIT ? OFFSET ?`, čuvaj `strana` i `velicinaStranice = 8`, dugmad
   Prva/Prethodna/Sledeća/Poslednja + brojevi.
2. **Prazno stanje**: ako tabela nema redova, prikaži labelu „Nema ponuda za
   izabrane filtere." preko `CardLayout` u `pnlTabela` (zameni tabelu labelom).
3. **Ikone**: `flatlaf-extras` + SVG ikone za sidebar i dugmad.
4. **Skeleton / loading** nije potreban za projekat ovog obima.
5. **Testiranje na 1366×768 i 1920×1080**: prozor maksimizovan, tabela se
   rasteže, nema horizontalnog skrola (osim ako je baš mali ekran), dijalog
   staje na ekran.

---

## 8. Redosled rada (checklist)

1. [ ] `git commit` trenutnog stanja (ili kopija projekta).
2. [ ] Dodati `flatlaf` jar u `lib/` i u Libraries; podesiti `FlatLightLaf.setup()`
   u `FoodShare.java`.
3. [ ] Napraviti `Boje.java`, `ZaobljeniPanel.java`, po želji `UI.java`.
4. [ ] `FrmMain`: samo maksimizacija (`MAXIMIZED_BOTH`) i smanjenje
   `minimumSize`; struktura, tabovi i sidebar ostaju kao sada.
5. [ ] Napraviti `DlgPonuda` (JDialog, modalni) i prebaciti formu, validaciju i
   SQL čuvanja iz `PnlPonude` u njega.
6. [ ] `PnlPonude`: ukloniti `pnlForma` i sva polja/dugmad koja su bila u njoj;
   napraviti header, filter karticu, tabelu karticu, footer; povezati dugmad.
7. [ ] Izmeniti SQL upita u `ucitajPonude` (7 kolona + donator), model tabele,
   status renderer, brojač.
8. [ ] Povezati `btnNovaPonuda`, `btnIzmeni`, `btnDetalji`, `btnOsvezi`,
   `btnObrisi`, `btnOtkaziPonudu`; proveriti sve tri uloge.
9. [ ] Pokrenuti `Clean and Build`, testirati dodavanje, izmenu, brisanje,
   otkazivanje, filtere, pretragu i resize prozora.
10. [ ] Tek posle toga isti šablon (`Boje`, `ZaobljeniPanel`, header + kartica +
    tabela) primeniti na `PnlZahtevi`, `PnlKorisnici`, `PnlIstorija`,
    `PnlKategorije`, `PnlPocetna`, kao i na `LoginFrm`/`FrmRegistracija`.

---

## 9. Šta ne raditi

- Ne maksimizovati `JDialog` za unos; on treba da bude centriran i modalni.
- Ne vraćati formu za unos desno pored tabele.
- Ne ostavljati fiksne `preferredSize/minimumSize/maximumSize` na panelima i
  tabelama; koristi layout da se sam rastegne.
- Ne dodavati `ActionListener`-e u NetBeans GUI builder; veže ih u kodu.
- Ne praviti lažnu paginaciju sa brojevima koji ne rade.
- Ne dirati poslovna pravila (ko sme da kreira/menja) bez dogovora — baza ima
  triggere koji ionako ograničavaju insert na aktivne donatore.

---

## 10. Kasnije — ostali paneli

Kada `PnlPonude` bude gotov, za svaki sledeći panel uraditi samo:

1. isti header (naslov + podnaslov + dugmad),
2. istu karticu za filtere,
3. istu karticu za tabelu (`ZaobljeniPanel`, isti renderer za status),
4. unos/izmena kroz svoj modalni `JDialog` (npr. `DlgZahtev`, `DlgKorisnik`,
   `DlgKategorija`),
5. iste boje i fontove iz `Boje`/`UI`.

Tako će svi paneli automatski ličiti jedan na drugi, bez kopiranja GroupLayout
haosa.
