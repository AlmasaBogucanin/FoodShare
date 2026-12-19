
USE foodshare;

DROP TEMPORARY TABLE IF EXISTS tmp_demo_istorija;
CREATE TEMPORARY TABLE tmp_demo_istorija (
  naziv VARCHAR(100) NOT NULL,
  kat INT NOT NULL,
  kolicina DECIMAL(10,2) NOT NULL,
  jedinica ENUM('kg','l','kom','pakovanje') NOT NULL,
  mjesec INT NOT NULL,
  dan INT NOT NULL,
  sat INT NOT NULL,
  grad VARCHAR(100) NOT NULL,
  adresa VARCHAR(255) NOT NULL,
  uslovi VARCHAR(255) NOT NULL,
  opis TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO tmp_demo_istorija
(naziv, kat, kolicina, jedinica, mjesec, dan, sat, grad, adresa, uslovi, opis) VALUES
('Domaći hleb od celog zrna', 1, 50.00, 'kg', 5, 6, 10, 'Kruševac', 'Kneza Miloša 10', 'Čuvati na suvom mestu', 'Domaći hleb od integralnog brašna.'),
('Sveže jabuke iz voćnjaka', 2, 40.00, 'kg', 5, 12, 9, 'Trstenik', 'Cara Dušana 12', 'Čuvati na hladnom mestu', 'Jabuke iz lokalnog voćnjaka.'),
('Mleko i jogurt iz mlekare', 3, 30.00, 'kg', 5, 20, 11, 'Kruševac', 'Industrijska 4', 'Čuvati u frižideru', 'Sveže mleko i jogurt.'),
('Domaći gulaš u pakovanju', 5, 70.00, 'kg', 4, 7, 12, 'Kruševac', 'Vidovdanska 5', 'Čuvati u frižideru', 'Gotov gulaš spakovan za preuzimanje.'),
('Sveži sir i kajmak', 3, 60.00, 'kg', 4, 14, 10, 'Trstenik', 'Cara Dušana 12', 'Čuvati u frižideru', 'Sveži mlečni proizvodi.'),
('Pšenični hleb i kifle', 1, 50.00, 'kg', 4, 22, 8, 'Kruševac', 'Kneza Miloša 10', 'Čuvati na suvom mestu', 'Sveže pečeni hleb i kifle.'),
('Šargarepa i krompir', 2, 45.00, 'kg', 3, 9, 9, 'Ćićevac', 'Trg jedinstva 3', 'Čuvati u mraku i na hladnom', 'Domaće povrće iz okoline.'),
('Ražani hleb', 1, 30.00, 'kg', 3, 18, 10, 'Kruševac', 'Kneza Miloša 10', 'Čuvati na suvom mestu', 'Ražani hleb od domaćeg brašna.'),
('Kuvana jela za ručak', 5, 90.00, 'kg', 2, 5, 11, 'Kruševac', 'Vidovdanska 5', 'Čuvati u frižideru', 'Kuvana jela spremna za podelu.'),
('Sveže jabuke i kruške', 2, 60.00, 'kg', 2, 15, 9, 'Trstenik', 'Cara Dušana 12', 'Čuvati na hladnom mestu', 'Mešano voće iz lokalnog voćnjaka.'),
('Domaći hleb i peciva', 1, 60.00, 'kg', 2, 24, 8, 'Kruševac', 'Kneza Miloša 10', 'Čuvati na suvom mestu', 'Hleb i peciva iz pekare.'),
('Jogurt i kiselo mleko', 3, 50.00, 'kg', 1, 6, 10, 'Trstenik', 'Cara Dušana 12', 'Čuvati u frižideru', 'Sveži mlečni proizvodi.'),
('Sveže voće iz voćnjaka', 2, 50.00, 'kg', 1, 16, 9, 'Varvarin', 'Glavna 8', 'Čuvati na hladnom mestu', 'Sezonsko voće iz voćnjaka.'),
('Integralni hleb', 1, 40.00, 'kg', 1, 25, 8, 'Kruševac', 'Kneza Miloša 10', 'Čuvati na suvom mestu', 'Integralni hleb od celog zrna.'),
('Sveže jabuke i šljive', 2, 65.00, 'kg', 0, 3, 9, 'Trstenik', 'Cara Dušana 12', 'Čuvati na hladnom mestu', 'Sveže voće iz lokalnog voćnjaka.'),
('Kuvana jela za ručak', 5, 55.00, 'kg', 0, 6, 12, 'Kruševac', 'Vidovdanska 5', 'Čuvati u frižideru', 'Kuvana jela spremna za podelu.'),
('Pekarski proizvodi', 1, 50.00, 'kg', 0, 10, 8, 'Kruševac', 'Kneza Miloša 10', 'Čuvati na suvom mestu', 'Sveži hleb i peciva.');

DROP TEMPORARY TABLE IF EXISTS tmp_demo_aktivne;
CREATE TEMPORARY TABLE tmp_demo_aktivne (
  redosled INT NOT NULL,
  naziv VARCHAR(100) NOT NULL,
  kat INT NOT NULL,
  kolicina DECIMAL(10,2) NOT NULL,
  jedinica ENUM('kg','l','kom','pakovanje') NOT NULL,
  dana INT NOT NULL,
  rezervisana TINYINT(1) NOT NULL DEFAULT 0,
  grad VARCHAR(100) NOT NULL,
  adresa VARCHAR(255) NOT NULL,
  uslovi VARCHAR(255) NOT NULL,
  opis TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO tmp_demo_aktivne
(redosled, naziv, kat, kolicina, jedinica, dana, rezervisana, grad, adresa, uslovi, opis) VALUES
(1, 'Sveže jabuke', 2, 50.00, 'kg', 5, 0, 'Kruševac', 'Kneza Miloša 10', 'Čuvati na hladnom mestu', 'Jabuke sorti Ajdared i Golden.'),
(2, 'Jogurt i kiselo mleko', 3, 30.00, 'l', 4, 0, 'Trstenik', 'Cara Dušana 12', 'Čuvati u frižideru', 'Sveži mlečni proizvodi.'),
(3, 'Domaća kuvana jela', 5, 40.00, 'pakovanje', 6, 0, 'Kruševac', 'Vidovdanska 5', 'Čuvati u frižideru', 'Gotova jela u zatvorenim pakovanjima.'),
(4, 'Integralni hleb i peciva', 1, 35.00, 'kg', 3, 0, 'Kruševac', 'Kneza Miloša 10', 'Čuvati na suvom mestu', 'Sveže pečeni hleb i peciva.'),
(5, 'Prirodni sok od jabuke', 6, 24.00, 'l', 7, 0, 'Varvarin', 'Glavna 8', 'Čuvati na hladnom mestu', 'Sok od jabuke bez dodatnog šećera.'),
(6, 'Krompir i šargarepa', 2, 60.00, 'kg', 5, 0, 'Ćićevac', 'Trg jedinstva 3', 'Čuvati u mraku i na hladnom', 'Domaći krompir i šargarepa.'),
(7, 'Konzervisani grašak', 4, 30.00, 'kom', 6, 1, 'Kruševac', 'Kneza Miloša 10', 'Čuvati na suvom mestu', 'Konzerve graška iz domaće proizvodnje.'),
(8, 'Kuvana jela za zamrzavanje', 5, 25.00, 'pakovanje', 8, 1, 'Aleksandrovac', 'Župska 4', 'Čuvati u zamrzivaču', 'Gotova jela pripremljena za zamrzavanje.');

DROP PROCEDURE IF EXISTS sp_demo_podaci;
DELIMITER $$
CREATE PROCEDURE sp_demo_podaci()
BEGIN
  DECLARE v_done INT DEFAULT 0;

  DECLARE v_naziv VARCHAR(100);
  DECLARE v_kat INT;
  DECLARE v_kolicina DECIMAL(10,2);
  DECLARE v_jed VARCHAR(20);
  DECLARE v_mjesec INT;
  DECLARE v_dan INT;
  DECLARE v_sat INT;
  DECLARE v_grad VARCHAR(100);
  DECLARE v_adresa VARCHAR(255);
  DECLARE v_uslovi VARCHAR(255);
  DECLARE v_opis TEXT;

  DECLARE v_red INT;
  DECLARE v_rez TINYINT;
  DECLARE v_dana INT;

  DECLARE v_pid INT;
  DECLARE v_zid INT;
  DECLARE v_prvi DATETIME;
  DECLARE v_vrijeme DATETIME;
  DECLARE v_zahtjev DATETIME;
  DECLARE v_odgovor DATETIME;
  DECLARE v_pocetak DATETIME;
  DECLARE v_kraj DATETIME;
  DECLARE v_rok DATE;
  DECLARE v_sada DATETIME;

  DECLARE curIstorija CURSOR FOR
    SELECT naziv, kat, kolicina, jedinica, mjesec, dan, sat, grad, adresa, uslovi, opis
    FROM tmp_demo_istorija
    ORDER BY mjesec DESC, dan, sat;

  DECLARE curAktivne CURSOR FOR
    SELECT redosled, naziv, kat, kolicina, jedinica, dana, rezervisana, grad, adresa, uslovi, opis
    FROM tmp_demo_aktivne
    ORDER BY redosled;

  DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = 1;
  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    ROLLBACK;
    RESIGNAL;
  END;

  IF EXISTS (SELECT 1 FROM ponuda_hrane WHERE naziv = 'Sveže jabuke' AND donator_id = 2) THEN
    SELECT 'Demo podaci su već u bazi.' AS poruka;
  ELSE
    SET v_prvi = DATE_SUB(DATE(NOW()), INTERVAL (DAY(NOW()) - 1) DAY);
    START TRANSACTION;

    OPEN curIstorija;
    istorija_loop: LOOP
      FETCH curIstorija INTO v_naziv, v_kat, v_kolicina, v_jed, v_mjesec, v_dan, v_sat, v_grad, v_adresa, v_uslovi, v_opis;
      IF v_done = 1 THEN
        LEAVE istorija_loop;
      END IF;

      SET v_vrijeme = TIMESTAMPADD(HOUR, v_sat, TIMESTAMPADD(DAY, v_dan - 1, TIMESTAMPADD(MONTH, -v_mjesec, v_prvi)));
      SET v_zahtjev = DATE_SUB(v_vrijeme, INTERVAL 2 DAY);
      SET v_odgovor = DATE_SUB(v_vrijeme, INTERVAL 1 DAY);
      SET v_pocetak = DATE_SUB(v_vrijeme, INTERVAL 2 HOUR);
      SET v_kraj = DATE_ADD(v_vrijeme, INTERVAL 2 HOUR);
      SET v_rok = DATE_ADD(DATE(v_vrijeme), INTERVAL 3 DAY);

      INSERT INTO ponuda_hrane
        (donator_id, kategorija_hrane_id, naziv, opis, kolicina, jedinica_mere, rok_upotrebe,
         uslovi_cuvanja, grad, adresa_preuzimanja, pocetak_preuzimanja, kraj_preuzimanja)
      VALUES
        (2, v_kat, v_naziv, v_opis, v_kolicina, v_jed, DATE_ADD(CURDATE(), INTERVAL 30 DAY),
         v_uslovi, v_grad, v_adresa, DATE_ADD(NOW(), INTERVAL 10 DAY), DATE_ADD(NOW(), INTERVAL 11 DAY));
      SET v_pid = LAST_INSERT_ID();

      INSERT INTO zahtev (ponuda_hrane_id, primalac_id, trazena_kolicina, napomena)
      VALUES (v_pid, 3, v_kolicina, 'Demo zahtev za preuzimanje.');
      SET v_zid = LAST_INSERT_ID();

      UPDATE zahtev SET status = 'prihvacen', odgovor_donatora = 'Odobreno.' WHERE zahtev_id = v_zid;
      UPDATE preuzimanje SET potvrdio_donator = 1, potvrdio_primalac = 1, napomena = 'Preuzimanje realizovano.' WHERE zahtev_id = v_zid;

      UPDATE preuzimanje SET datum_preuzimanja = v_vrijeme WHERE zahtev_id = v_zid;
      UPDATE zahtev SET datum_zahteva = v_zahtjev, datum_odgovora = v_odgovor WHERE zahtev_id = v_zid;
      UPDATE ponuda_hrane
         SET datum_objave = DATE_SUB(v_zahtjev, INTERVAL 1 DAY),
             pocetak_preuzimanja = v_pocetak,
             kraj_preuzimanja = v_kraj,
             rok_upotrebe = v_rok
       WHERE ponuda_hrane_id = v_pid;

      INSERT INTO evidencija_aktivnosti (korisnik_id, akcija, opis, datum) VALUES
        (2, 'Objava ponude', CONCAT('Objavljena ponuda ', v_naziv, ' (', FORMAT(v_kolicina, 0), ' ', v_jed, ').'), DATE_SUB(v_zahtjev, INTERVAL 1 DAY)),
        (3, 'Preuzimanje hrane', CONCAT('Preuzeta donacija ', v_naziv, ' (', FORMAT(v_kolicina, 0), ' ', v_jed, ').'), v_vrijeme);
    END LOOP;
    CLOSE curIstorija;

    SET v_done = 0;
    OPEN curAktivne;
    aktivne_loop: LOOP
      FETCH curAktivne INTO v_red, v_naziv, v_kat, v_kolicina, v_jed, v_dana, v_rez, v_grad, v_adresa, v_uslovi, v_opis;
      IF v_done = 1 THEN
        LEAVE aktivne_loop;
      END IF;

      SET v_sada = DATE_SUB(NOW(), INTERVAL v_red HOUR);

      INSERT INTO ponuda_hrane
        (donator_id, kategorija_hrane_id, naziv, opis, kolicina, jedinica_mere, rok_upotrebe,
         uslovi_cuvanja, grad, adresa_preuzimanja, pocetak_preuzimanja, kraj_preuzimanja, datum_objave)
      VALUES
        (2, v_kat, v_naziv, v_opis, v_kolicina, v_jed, DATE_ADD(CURDATE(), INTERVAL v_dana + 5 DAY),
         v_uslovi, v_grad, v_adresa, DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL v_dana DAY), v_sada);
      SET v_pid = LAST_INSERT_ID();

      IF v_rez = 1 THEN
        INSERT INTO zahtev (ponuda_hrane_id, primalac_id, trazena_kolicina, napomena)
        VALUES (v_pid, 3, v_kolicina, 'Demo rezervacija za preuzimanje.');
        SET v_zid = LAST_INSERT_ID();
        UPDATE zahtev SET status = 'prihvacen', odgovor_donatora = 'Odobreno.' WHERE zahtev_id = v_zid;
      END IF;

      INSERT INTO evidencija_aktivnosti (korisnik_id, akcija, opis, datum)
      VALUES (2, 'Objava ponude', CONCAT('Objavljena ponuda ', v_naziv, ' (', FORMAT(v_kolicina, 0), ' ', v_jed, ').'), v_sada);

      IF v_rez = 1 THEN
        INSERT INTO evidencija_aktivnosti (korisnik_id, akcija, opis, datum) VALUES
          (3, 'Slanje zahteva', CONCAT('Poslat zahtev za ponudu ', v_naziv, '.'), DATE_ADD(v_sada, INTERVAL 10 MINUTE)),
          (2, 'Prihvatanje zahteva', CONCAT('Prihvaćen zahtev za ponudu ', v_naziv, '.'), DATE_ADD(v_sada, INTERVAL 20 MINUTE));
      END IF;
    END LOOP;
    CLOSE curAktivne;

    COMMIT;
    SELECT 'Demo podaci su uspešno dodati.' AS poruka;
  END IF;
END$$
DELIMITER ;

CALL sp_demo_podaci();

DROP PROCEDURE IF EXISTS sp_demo_podaci;
DROP TEMPORARY TABLE IF EXISTS tmp_demo_istorija;
DROP TEMPORARY TABLE IF EXISTS tmp_demo_aktivne;
