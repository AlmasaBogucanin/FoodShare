-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Nov 26, 2026 at 06:11 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `foodshare`
--

DELIMITER $$
--
-- Procedures
--
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_otkazi_ponudu` (IN `p_ponuda_id` INT)   BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    UPDATE zahtev
       SET status = 'odbijen',
           odgovor_donatora = 'Ponuda je otkazana.'
     WHERE ponuda_hrane_id = p_ponuda_id
       AND status = 'na_cekanju';

    UPDATE ponuda_hrane
       SET status = 'otkazana'
     WHERE ponuda_hrane_id = p_ponuda_id
       AND status IN ('dostupna', 'rezervisana');

    COMMIT;
END$$

DELIMITER ;

-- --------------------------------------------------------

--
-- Table structure for table `evidencija_aktivnosti`
--

CREATE TABLE `evidencija_aktivnosti` (
  `evidencija_id` int(11) NOT NULL,
  `korisnik_id` int(11) DEFAULT NULL,
  `akcija` varchar(100) NOT NULL,
  `opis` text DEFAULT NULL,
  `datum` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `kategorija_hrane`
--

CREATE TABLE `kategorija_hrane` (
  `kategorija_hrane_id` int(11) NOT NULL,
  `naziv` varchar(100) NOT NULL,
  `opis` varchar(255) DEFAULT NULL,
  `aktivna` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `kategorija_hrane`
--

INSERT INTO `kategorija_hrane` (`kategorija_hrane_id`, `naziv`, `opis`, `aktivna`) VALUES
(1, 'Pekarski proizvodi', 'Hleb, peciva i slicni proizvodi', 1),
(2, 'Voce i povrce', 'Sveze voce i povrce', 1),
(3, 'Mlecni proizvodi', 'Mleko, sirevi i jogurti', 1),
(4, 'Konzervirana hrana', 'Konzerve i hrana duzeg roka trajanja', 1),
(5, 'Gotova jela', 'Pripremljena jela', 1),
(6, 'Pica i sokovi', 'Voda, sokovi i drugi napici', 1),
(7, 'Ostalo', 'Ostale vrste hrane', 1);

-- --------------------------------------------------------

--
-- Table structure for table `korisnik`
--

CREATE TABLE `korisnik` (
  `korisnik_id` int(11) NOT NULL,
  `korisnicko_ime` varchar(50) NOT NULL,
  `email` varchar(100) NOT NULL,
  `lozinka_hash` varchar(255) NOT NULL,
  `ime` varchar(50) NOT NULL,
  `prezime` varchar(50) NOT NULL,
  `uloga` enum('administrator','organizacija') NOT NULL DEFAULT 'organizacija',
  `je_donator` tinyint(1) NOT NULL DEFAULT 0,
  `je_primalac` tinyint(1) NOT NULL DEFAULT 0,
  `naziv_organizacije` varchar(100) DEFAULT NULL,
  `pib` varchar(20) DEFAULT NULL,
  `maticni_broj` varchar(8) DEFAULT NULL,
  `telefon` varchar(20) DEFAULT NULL,
  `adresa` varchar(255) DEFAULT NULL,
  `grad` varchar(100) DEFAULT NULL,
  `status` enum('na_cekanju','aktivan','blokiran','odbijen') NOT NULL DEFAULT 'na_cekanju',
  `datum_registracije` datetime NOT NULL DEFAULT current_timestamp(),
  `datum_poslednje_prijave` datetime DEFAULT NULL,
  CONSTRAINT `chk_korisnik_uloga` CHECK (`uloga` = 'administrator' or (`je_donator` = 1 or `je_primalac` = 1) and `naziv_organizacije` is not null),
  CONSTRAINT `chk_korisnik_pib` CHECK (`pib` is null or `pib` regexp '^[0-9]{9}$'),
  CONSTRAINT `chk_korisnik_maticni` CHECK (`maticni_broj` is null or `maticni_broj` regexp '^[0-9]{8}$')
) ;

--
-- Dumping data for table `korisnik`
--

INSERT INTO `korisnik` (`korisnik_id`, `korisnicko_ime`, `email`, `lozinka_hash`, `ime`, `prezime`, `uloga`, `je_donator`, `je_primalac`, `naziv_organizacije`, `pib`, `maticni_broj`, `telefon`, `adresa`, `grad`, `status`, `datum_registracije`, `datum_poslednje_prijave`) VALUES
(1, 'admin', 'admin@foodshare.rs', 'PBKDF2$600000$obLD1OX2BxgpOktcbX6PkA==$8MrkuagJNsk0sHswt5y2u8fCsVsEnES0KBzqKMqW/ns=', 'Sistem', 'Administrator', 'administrator', 0, 0, NULL, NULL, NULL, NULL, NULL, NULL, 'aktivan', '2026-11-26 18:05:51', NULL),
(2, 'pekara_klas', 'pekara@example.com', 'PBKDF2$600000$obLD1OX2BxgpOktcbX6PkA==$8MrkuagJNsk0sHswt5y2u8fCsVsEnES0KBzqKMqW/ns=', 'Marko', 'Markovic', 'organizacija', 1, 0, 'Pekara Klas', '100000001', '12345678', '037/111-222', 'Kneza Milosa 10', 'Krusevac', 'aktivan', '2026-11-26 18:05:51', NULL),
(3, 'narodna_kuhinja', 'kuhinja@example.com', 'PBKDF2$600000$obLD1OX2BxgpOktcbX6PkA==$8MrkuagJNsk0sHswt5y2u8fCsVsEnES0KBzqKMqW/ns=', 'Jelena', 'Jovanovic', 'organizacija', 0, 1, 'Narodna kuhinja', '100000002', NULL, '037/333-444', 'Vidovdanska 5', 'Krusevac', 'aktivan', '2026-11-26 18:05:51', NULL),
(4, 'nova_organizacija', 'nova@example.com', 'PBKDF2$600000$obLD1OX2BxgpOktcbX6PkA==$8MrkuagJNsk0sHswt5y2u8fCsVsEnES0KBzqKMqW/ns=', 'Petar', 'Petrovic', 'organizacija', 1, 1, 'Nova organizacija', '100000003', NULL, '037/555-666', 'Cara Lazara 1', 'Krusevac', 'na_cekanju', '2026-11-26 18:05:51', NULL),
(5, 'blokirana_org', 'blokirana@example.com', 'PBKDF2$600000$obLD1OX2BxgpOktcbX6PkA==$8MrkuagJNsk0sHswt5y2u8fCsVsEnES0KBzqKMqW/ns=', 'Ana', 'Anic', 'organizacija', 1, 0, 'Blokirana organizacija', '100000004', NULL, '037/777-888', 'Balkanska 2', 'Krusevac', 'blokiran', '2026-11-26 18:05:51', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `obavestenje`
--

CREATE TABLE `obavestenje` (
  `obavestenje_id` int(11) NOT NULL,
  `korisnik_id` int(11) NOT NULL,
  `poruka` varchar(500) NOT NULL,
  `datum` datetime NOT NULL DEFAULT current_timestamp(),
  `procitano` tinyint(1) NOT NULL DEFAULT 0,
  `obrisano` tinyint(1) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `ponuda_hrane`
--

CREATE TABLE `ponuda_hrane` (
  `ponuda_hrane_id` int(11) NOT NULL,
  `donator_id` int(11) NOT NULL,
  `kategorija_hrane_id` int(11) NOT NULL,
  `naziv` varchar(100) NOT NULL,
  `opis` text DEFAULT NULL,
  `kolicina` decimal(10,2) NOT NULL,
  `preostala_kolicina` decimal(10,2) NOT NULL DEFAULT 0.00,
  `jedinica_mere` enum('kg','l','kom','pakovanje') NOT NULL,
  `rok_upotrebe` date NOT NULL,
  `uslovi_cuvanja` varchar(255) DEFAULT NULL,
  `grad` varchar(100) NOT NULL,
  `adresa_preuzimanja` varchar(255) NOT NULL,
  `pocetak_preuzimanja` datetime NOT NULL,
  `kraj_preuzimanja` datetime NOT NULL,
  `status` enum('dostupna','rezervisana','preuzeta','otkazana','istekla') NOT NULL DEFAULT 'dostupna',
  `datum_objave` datetime NOT NULL DEFAULT current_timestamp(),
  CONSTRAINT `chk_ponuda_kolicina` CHECK (`kolicina` > 0),
  CONSTRAINT `chk_ponuda_preostala` CHECK (`preostala_kolicina` >= 0 and `preostala_kolicina` <= `kolicina`),
  CONSTRAINT `chk_ponuda_termin` CHECK (`kraj_preuzimanja` > `pocetak_preuzimanja`),
  CONSTRAINT `chk_ponuda_rok` CHECK (cast(`kraj_preuzimanja` as date) <= `rok_upotrebe`)
) ;

--
-- Triggers `ponuda_hrane`
--
DELIMITER $$
CREATE TRIGGER `trg_ponuda_bi` BEFORE INSERT ON `ponuda_hrane` FOR EACH ROW BEGIN
    DECLARE v_je_donator BOOLEAN DEFAULT FALSE;
    DECLARE v_status_org VARCHAR(20) DEFAULT NULL;

    SELECT je_donator, status INTO v_je_donator, v_status_org
    FROM korisnik
    WHERE korisnik_id = NEW.donator_id;

    IF v_je_donator = FALSE OR v_status_org <> 'aktivan' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Ponudu moze objaviti samo aktivna organizacija sa ulogom donatora.';
    END IF;

    IF NEW.kraj_preuzimanja <= NOW() THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Kraj termina preuzimanja mora biti u buducnosti.';
    END IF;

    SET NEW.preostala_kolicina = NEW.kolicina;
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `trg_ponuda_bu` BEFORE UPDATE ON `ponuda_hrane` FOR EACH ROW BEGIN
    
    IF NEW.kolicina <> OLD.kolicina
       AND NEW.preostala_kolicina = OLD.preostala_kolicina THEN
        SET NEW.preostala_kolicina =
            OLD.preostala_kolicina + (NEW.kolicina - OLD.kolicina);

        IF NEW.preostala_kolicina < 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Kolicina ne moze biti manja od vec rezervisane kolicine.';
        END IF;
    END IF;

    
    IF NEW.status = 'otkazana' AND OLD.status <> 'otkazana' THEN
        IF EXISTS (SELECT 1
                   FROM zahtev
                   WHERE ponuda_hrane_id = OLD.ponuda_hrane_id
                     AND status = 'prihvacen') THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Ponuda ima prihvacene zahteve. Prvo otkazite te zahteve.';
        END IF;
    END IF;
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Table structure for table `preuzimanje`
--

CREATE TABLE `preuzimanje` (
  `preuzimanje_id` int(11) NOT NULL,
  `zahtev_id` int(11) NOT NULL,
  `potvrdio_donator` tinyint(1) NOT NULL DEFAULT 0,
  `potvrdio_primalac` tinyint(1) NOT NULL DEFAULT 0,
  `datum_preuzimanja` datetime DEFAULT NULL,
  `napomena` text DEFAULT NULL,
  CONSTRAINT `chk_preuzimanje_datum` CHECK (`datum_preuzimanja` is null or `potvrdio_donator` = 1 and `potvrdio_primalac` = 1)
) ;

--
-- Triggers `preuzimanje`
--
DELIMITER $$
CREATE TRIGGER `trg_preuzimanje_au` AFTER UPDATE ON `preuzimanje` FOR EACH ROW BEGIN
    DECLARE v_ponuda_id INT DEFAULT NULL;

    
    IF NEW.datum_preuzimanja IS NOT NULL AND OLD.datum_preuzimanja IS NULL THEN

        SELECT ponuda_hrane_id INTO v_ponuda_id
        FROM zahtev
        WHERE zahtev_id = NEW.zahtev_id;

        UPDATE ponuda_hrane
           SET status = 'preuzeta'
         WHERE ponuda_hrane_id = v_ponuda_id
           AND status = 'rezervisana'
           AND NOT EXISTS (
                SELECT 1
                FROM zahtev z
                JOIN preuzimanje pr ON pr.zahtev_id = z.zahtev_id
                WHERE z.ponuda_hrane_id = v_ponuda_id
                  AND z.status = 'prihvacen'
                  AND pr.datum_preuzimanja IS NULL
           );
    END IF;
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `trg_preuzimanje_bu` BEFORE UPDATE ON `preuzimanje` FOR EACH ROW BEGIN
    DECLARE v_status_zahteva VARCHAR(20) DEFAULT NULL;

    IF OLD.datum_preuzimanja IS NOT NULL
       AND (NEW.potvrdio_donator = FALSE OR NEW.potvrdio_primalac = FALSE) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Realizovano preuzimanje se ne moze menjati.';
    END IF;

    IF NEW.potvrdio_donator <> OLD.potvrdio_donator
       OR NEW.potvrdio_primalac <> OLD.potvrdio_primalac THEN

        SELECT status INTO v_status_zahteva
        FROM zahtev
        WHERE zahtev_id = NEW.zahtev_id;

        IF v_status_zahteva <> 'prihvacen' THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Preuzimanje se moze potvrditi samo za prihvacen zahtev.';
        END IF;
    END IF;

    
    IF NEW.potvrdio_donator = TRUE
       AND NEW.potvrdio_primalac = TRUE
       AND NEW.datum_preuzimanja IS NULL THEN
        SET NEW.datum_preuzimanja = NOW();
    END IF;
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Stand-in structure for view `v_dostupne_ponude`
-- (See below for the actual view)
--
CREATE TABLE `v_dostupne_ponude` (
`ponuda_hrane_id` int(11)
,`naziv` varchar(100)
,`kategorija` varchar(100)
,`preostala_kolicina` decimal(10,2)
,`jedinica_mere` enum('kg','l','kom','pakovanje')
,`rok_upotrebe` date
,`grad` varchar(100)
,`adresa_preuzimanja` varchar(255)
,`pocetak_preuzimanja` datetime
,`kraj_preuzimanja` datetime
,`donator_id` int(11)
,`donator` varchar(100)
);

-- --------------------------------------------------------

--
-- Stand-in structure for view `v_preuzeta_hrana`
-- (See below for the actual view)
--
CREATE TABLE `v_preuzeta_hrana` (
`datum_preuzimanja` datetime
,`donator_id` int(11)
,`donator` varchar(100)
,`donator_pib` varchar(20)
,`donator_maticni_broj` varchar(8)
,`primalac_id` int(11)
,`primalac` varchar(100)
,`primalac_pib` varchar(20)
,`primalac_maticni_broj` varchar(8)
,`hrana` varchar(100)
,`kategorija` varchar(100)
,`kolicina` decimal(10,2)
,`jedinica_mere` enum('kg','l','kom','pakovanje')
);

-- --------------------------------------------------------

--
-- Stand-in structure for view `v_zahtevi_pregled`
-- (See below for the actual view)
--
CREATE TABLE `v_zahtevi_pregled` (
`zahtev_id` int(11)
,`status` enum('na_cekanju','prihvacen','odbijen','otkazan')
,`trazena_kolicina` decimal(10,2)
,`jedinica_mere` enum('kg','l','kom','pakovanje')
,`datum_zahteva` datetime
,`datum_odgovora` datetime
,`ponuda_hrane_id` int(11)
,`ponuda` varchar(100)
,`donator_id` int(11)
,`donator` varchar(100)
,`primalac_id` int(11)
,`primalac` varchar(100)
,`potvrdio_donator` tinyint(1)
,`potvrdio_primalac` tinyint(1)
,`datum_preuzimanja` datetime
);

-- --------------------------------------------------------

--
-- Table structure for table `zahtev`
--

CREATE TABLE `zahtev` (
  `zahtev_id` int(11) NOT NULL,
  `ponuda_hrane_id` int(11) NOT NULL,
  `primalac_id` int(11) NOT NULL,
  `trazena_kolicina` decimal(10,2) NOT NULL,
  `status` enum('na_cekanju','prihvacen','odbijen','otkazan') NOT NULL DEFAULT 'na_cekanju',
  `napomena` text DEFAULT NULL,
  `odgovor_donatora` text DEFAULT NULL,
  `datum_zahteva` datetime NOT NULL DEFAULT current_timestamp(),
  `datum_odgovora` datetime DEFAULT NULL,
  `aktivan_primalac` int(11) GENERATED ALWAYS AS (case when `status` in ('na_cekanju','prihvacen') then `primalac_id` else NULL end) STORED,
  CONSTRAINT `chk_zahtev_kolicina` CHECK (`trazena_kolicina` > 0)
) ;

--
-- Triggers `zahtev`
--
DELIMITER $$
CREATE TRIGGER `trg_zahtev_au` AFTER UPDATE ON `zahtev` FOR EACH ROW BEGIN
    
    IF NEW.status = 'prihvacen' AND OLD.status <> 'prihvacen' THEN
        UPDATE ponuda_hrane
           SET preostala_kolicina = preostala_kolicina - NEW.trazena_kolicina
         WHERE ponuda_hrane_id = NEW.ponuda_hrane_id;

        UPDATE ponuda_hrane
           SET status = 'rezervisana'
         WHERE ponuda_hrane_id = NEW.ponuda_hrane_id
           AND preostala_kolicina = 0
           AND status = 'dostupna';

        INSERT INTO preuzimanje (zahtev_id) VALUES (NEW.zahtev_id);
    END IF;

    
    IF OLD.status = 'prihvacen' AND NEW.status = 'otkazan' THEN
        UPDATE ponuda_hrane
           SET preostala_kolicina = preostala_kolicina + OLD.trazena_kolicina
         WHERE ponuda_hrane_id = OLD.ponuda_hrane_id;

        UPDATE ponuda_hrane
           SET status = 'dostupna'
         WHERE ponuda_hrane_id = OLD.ponuda_hrane_id
           AND preostala_kolicina > 0
           AND status = 'rezervisana';
    END IF;
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `trg_zahtev_bi` BEFORE INSERT ON `zahtev` FOR EACH ROW BEGIN
    DECLARE v_je_primalac   BOOLEAN DEFAULT FALSE;
    DECLARE v_status_org    VARCHAR(20) DEFAULT NULL;
    DECLARE v_donator_id    INT DEFAULT NULL;
    DECLARE v_status_ponude VARCHAR(20) DEFAULT NULL;
    DECLARE v_preostalo     DECIMAL(10,2) DEFAULT 0;
    DECLARE v_kraj          DATETIME DEFAULT NULL;

    SELECT je_primalac, status INTO v_je_primalac, v_status_org
    FROM korisnik
    WHERE korisnik_id = NEW.primalac_id;

    IF v_je_primalac = FALSE OR v_status_org <> 'aktivan' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Zahtev moze poslati samo aktivna organizacija sa ulogom primaoca.';
    END IF;

    SELECT donator_id, status, preostala_kolicina, kraj_preuzimanja
      INTO v_donator_id, v_status_ponude, v_preostalo, v_kraj
    FROM ponuda_hrane
    WHERE ponuda_hrane_id = NEW.ponuda_hrane_id;

    IF v_donator_id = NEW.primalac_id THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Organizacija ne moze traziti hranu iz sopstvene ponude.';
    END IF;

    IF v_status_ponude <> 'dostupna' OR v_kraj <= NOW() THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Ponuda vise nije dostupna.';
    END IF;

    IF NEW.trazena_kolicina > v_preostalo THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Trazena kolicina je veca od preostale kolicine u ponudi.';
    END IF;

    
    SET NEW.status = 'na_cekanju';
    SET NEW.datum_odgovora = NULL;
    SET NEW.odgovor_donatora = NULL;
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `trg_zahtev_bu` BEFORE UPDATE ON `zahtev` FOR EACH ROW BEGIN
    DECLARE v_status_ponude VARCHAR(20) DEFAULT NULL;
    DECLARE v_preostalo     DECIMAL(10,2) DEFAULT 0;
    DECLARE v_kraj          DATETIME DEFAULT NULL;

    IF NEW.ponuda_hrane_id <> OLD.ponuda_hrane_id
       OR NEW.primalac_id <> OLD.primalac_id THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Ponuda i primalac zahteva se ne mogu menjati.';
    END IF;

    IF NEW.trazena_kolicina <> OLD.trazena_kolicina
       AND OLD.status <> 'na_cekanju' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Kolicina se moze menjati samo dok je zahtev na cekanju.';
    END IF;

    IF NEW.status <> OLD.status THEN
        
        
        IF NOT (
               (OLD.status = 'na_cekanju'
                AND NEW.status IN ('prihvacen', 'odbijen', 'otkazan'))
            OR (OLD.status = 'prihvacen' AND NEW.status = 'otkazan')
        ) THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Nedozvoljena promena statusa zahteva.';
        END IF;

        IF NEW.status IN ('prihvacen', 'odbijen') THEN
            SET NEW.datum_odgovora = NOW();
        END IF;

        
        IF OLD.status = 'prihvacen' AND NEW.status = 'otkazan' THEN
            IF EXISTS (SELECT 1
                       FROM preuzimanje
                       WHERE zahtev_id = OLD.zahtev_id
                         AND datum_preuzimanja IS NOT NULL) THEN
                SIGNAL SQLSTATE '45000'
                    SET MESSAGE_TEXT = 'Preuzimanje je vec realizovano, zahtev se ne moze otkazati.';
            END IF;
        END IF;
    END IF;

    
    
    IF (NEW.status = 'prihvacen' AND OLD.status <> 'prihvacen')
       OR (NEW.status = 'na_cekanju'
           AND NEW.trazena_kolicina <> OLD.trazena_kolicina) THEN

        SELECT status, preostala_kolicina, kraj_preuzimanja
          INTO v_status_ponude, v_preostalo, v_kraj
        FROM ponuda_hrane
        WHERE ponuda_hrane_id = NEW.ponuda_hrane_id;

        IF NEW.status = 'prihvacen' AND v_status_ponude <> 'dostupna' THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Ponuda vise nije dostupna.';
        END IF;

        
        IF NEW.status = 'prihvacen' AND v_kraj <= NOW() THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Termin preuzimanja je istekao.';
        END IF;

        IF NEW.trazena_kolicina > v_preostalo THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Nema dovoljno preostale kolicine u ponudi.';
        END IF;
    END IF;
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Structure for view `v_dostupne_ponude`
--
DROP TABLE IF EXISTS `v_dostupne_ponude`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v_dostupne_ponude`  AS SELECT `p`.`ponuda_hrane_id` AS `ponuda_hrane_id`, `p`.`naziv` AS `naziv`, `k`.`naziv` AS `kategorija`, `p`.`preostala_kolicina` AS `preostala_kolicina`, `p`.`jedinica_mere` AS `jedinica_mere`, `p`.`rok_upotrebe` AS `rok_upotrebe`, `p`.`grad` AS `grad`, `p`.`adresa_preuzimanja` AS `adresa_preuzimanja`, `p`.`pocetak_preuzimanja` AS `pocetak_preuzimanja`, `p`.`kraj_preuzimanja` AS `kraj_preuzimanja`, `d`.`korisnik_id` AS `donator_id`, `d`.`naziv_organizacije` AS `donator` FROM ((`ponuda_hrane` `p` join `kategorija_hrane` `k` on(`k`.`kategorija_hrane_id` = `p`.`kategorija_hrane_id`)) join `korisnik` `d` on(`d`.`korisnik_id` = `p`.`donator_id`)) WHERE `p`.`status` = 'dostupna' AND `p`.`preostala_kolicina` > 0 AND `p`.`kraj_preuzimanja` > current_timestamp() ;

-- --------------------------------------------------------

--
-- Structure for view `v_preuzeta_hrana`
--
DROP TABLE IF EXISTS `v_preuzeta_hrana`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v_preuzeta_hrana`  AS SELECT `pr`.`datum_preuzimanja` AS `datum_preuzimanja`, `p`.`donator_id` AS `donator_id`, `d`.`naziv_organizacije` AS `donator`, `d`.`pib` AS `donator_pib`, `d`.`maticni_broj` AS `donator_maticni_broj`, `z`.`primalac_id` AS `primalac_id`, `r`.`naziv_organizacije` AS `primalac`, `r`.`pib` AS `primalac_pib`, `r`.`maticni_broj` AS `primalac_maticni_broj`, `p`.`naziv` AS `hrana`, `k`.`naziv` AS `kategorija`, `z`.`trazena_kolicina` AS `kolicina`, `p`.`jedinica_mere` AS `jedinica_mere` FROM (((((`preuzimanje` `pr` join `zahtev` `z` on(`z`.`zahtev_id` = `pr`.`zahtev_id`)) join `ponuda_hrane` `p` on(`p`.`ponuda_hrane_id` = `z`.`ponuda_hrane_id`)) join `korisnik` `d` on(`d`.`korisnik_id` = `p`.`donator_id`)) join `korisnik` `r` on(`r`.`korisnik_id` = `z`.`primalac_id`)) join `kategorija_hrane` `k` on(`k`.`kategorija_hrane_id` = `p`.`kategorija_hrane_id`)) WHERE `pr`.`datum_preuzimanja` is not null ;

-- --------------------------------------------------------

--
-- Structure for view `v_zahtevi_pregled`
--
DROP TABLE IF EXISTS `v_zahtevi_pregled`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v_zahtevi_pregled`  AS SELECT `z`.`zahtev_id` AS `zahtev_id`, `z`.`status` AS `status`, `z`.`trazena_kolicina` AS `trazena_kolicina`, `p`.`jedinica_mere` AS `jedinica_mere`, `z`.`datum_zahteva` AS `datum_zahteva`, `z`.`datum_odgovora` AS `datum_odgovora`, `p`.`ponuda_hrane_id` AS `ponuda_hrane_id`, `p`.`naziv` AS `ponuda`, `p`.`donator_id` AS `donator_id`, `d`.`naziv_organizacije` AS `donator`, `z`.`primalac_id` AS `primalac_id`, `r`.`naziv_organizacije` AS `primalac`, `pr`.`potvrdio_donator` AS `potvrdio_donator`, `pr`.`potvrdio_primalac` AS `potvrdio_primalac`, `pr`.`datum_preuzimanja` AS `datum_preuzimanja` FROM ((((`zahtev` `z` join `ponuda_hrane` `p` on(`p`.`ponuda_hrane_id` = `z`.`ponuda_hrane_id`)) join `korisnik` `d` on(`d`.`korisnik_id` = `p`.`donator_id`)) join `korisnik` `r` on(`r`.`korisnik_id` = `z`.`primalac_id`)) left join `preuzimanje` `pr` on(`pr`.`zahtev_id` = `z`.`zahtev_id`)) ;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `evidencija_aktivnosti`
--
ALTER TABLE `evidencija_aktivnosti`
  ADD PRIMARY KEY (`evidencija_id`),
  ADD KEY `idx_evidencija_korisnik` (`korisnik_id`),
  ADD KEY `idx_evidencija_datum` (`datum`);

--
-- Indexes for table `kategorija_hrane`
--
ALTER TABLE `kategorija_hrane`
  ADD PRIMARY KEY (`kategorija_hrane_id`),
  ADD UNIQUE KEY `uq_kategorija_naziv` (`naziv`);

--
-- Indexes for table `korisnik`
--
ALTER TABLE `korisnik`
  ADD PRIMARY KEY (`korisnik_id`),
  ADD UNIQUE KEY `uq_korisnik_korisnicko_ime` (`korisnicko_ime`),
  ADD UNIQUE KEY `uq_korisnik_email` (`email`),
  ADD UNIQUE KEY `uq_korisnik_pib` (`pib`),
  ADD UNIQUE KEY `uq_korisnik_maticni` (`maticni_broj`);

--
-- Indexes for table `obavestenje`
--
ALTER TABLE `obavestenje`
  ADD PRIMARY KEY (`obavestenje_id`),
  ADD KEY `idx_obavestenje_korisnik` (`korisnik_id`,`procitano`,`datum`);

--
-- Indexes for table `ponuda_hrane`
--
ALTER TABLE `ponuda_hrane`
  ADD PRIMARY KEY (`ponuda_hrane_id`),
  ADD KEY `idx_ponuda_status_kraj` (`status`,`kraj_preuzimanja`),
  ADD KEY `idx_ponuda_grad` (`grad`),
  ADD KEY `idx_ponuda_rok` (`rok_upotrebe`),
  ADD KEY `idx_ponuda_donator` (`donator_id`),
  ADD KEY `idx_ponuda_kategorija` (`kategorija_hrane_id`);

--
-- Indexes for table `preuzimanje`
--
ALTER TABLE `preuzimanje`
  ADD PRIMARY KEY (`preuzimanje_id`),
  ADD UNIQUE KEY `uq_preuzimanje_zahtev` (`zahtev_id`);

--
-- Indexes for table `zahtev`
--
ALTER TABLE `zahtev`
  ADD PRIMARY KEY (`zahtev_id`),
  ADD UNIQUE KEY `uq_zahtev_aktivan` (`ponuda_hrane_id`,`aktivan_primalac`),
  ADD KEY `idx_zahtev_primalac` (`primalac_id`),
  ADD KEY `idx_zahtev_status` (`status`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `evidencija_aktivnosti`
--
ALTER TABLE `evidencija_aktivnosti`
  MODIFY `evidencija_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `kategorija_hrane`
--
ALTER TABLE `kategorija_hrane`
  MODIFY `kategorija_hrane_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `korisnik`
--
ALTER TABLE `korisnik`
  MODIFY `korisnik_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `obavestenje`
--
ALTER TABLE `obavestenje`
  MODIFY `obavestenje_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `ponuda_hrane`
--
ALTER TABLE `ponuda_hrane`
  MODIFY `ponuda_hrane_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `preuzimanje`
--
ALTER TABLE `preuzimanje`
  MODIFY `preuzimanje_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `zahtev`
--
ALTER TABLE `zahtev`
  MODIFY `zahtev_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `evidencija_aktivnosti`
--
ALTER TABLE `evidencija_aktivnosti`
  ADD CONSTRAINT `fk_evidencija_korisnik` FOREIGN KEY (`korisnik_id`) REFERENCES `korisnik` (`korisnik_id`) ON DELETE SET NULL;

--
-- Constraints for table `obavestenje`
--
ALTER TABLE `obavestenje`
  ADD CONSTRAINT `fk_obavestenje_korisnik` FOREIGN KEY (`korisnik_id`) REFERENCES `korisnik` (`korisnik_id`) ON DELETE CASCADE;

--
-- Constraints for table `ponuda_hrane`
--
ALTER TABLE `ponuda_hrane`
  ADD CONSTRAINT `fk_ponuda_donator` FOREIGN KEY (`donator_id`) REFERENCES `korisnik` (`korisnik_id`),
  ADD CONSTRAINT `fk_ponuda_kategorija` FOREIGN KEY (`kategorija_hrane_id`) REFERENCES `kategorija_hrane` (`kategorija_hrane_id`);

--
-- Constraints for table `preuzimanje`
--
ALTER TABLE `preuzimanje`
  ADD CONSTRAINT `fk_preuzimanje_zahtev` FOREIGN KEY (`zahtev_id`) REFERENCES `zahtev` (`zahtev_id`);

--
-- Constraints for table `zahtev`
--
ALTER TABLE `zahtev`
  ADD CONSTRAINT `fk_zahtev_ponuda` FOREIGN KEY (`ponuda_hrane_id`) REFERENCES `ponuda_hrane` (`ponuda_hrane_id`),
  ADD CONSTRAINT `fk_zahtev_primalac` FOREIGN KEY (`primalac_id`) REFERENCES `korisnik` (`korisnik_id`);

DELIMITER $$
--
-- Events
--
CREATE DEFINER=`root`@`localhost` EVENT `ev_istekle_ponude` ON SCHEDULE EVERY 1 HOUR STARTS '2026-11-26 18:05:51' ON COMPLETION NOT PRESERVE ENABLE DO BEGIN
    UPDATE zahtev
       SET status = 'odbijen',
           odgovor_donatora = 'Termin preuzimanja je istekao.'
     WHERE status = 'na_cekanju'
       AND ponuda_hrane_id IN (SELECT ponuda_hrane_id
                               FROM ponuda_hrane
                               WHERE status = 'dostupna'
                                 AND kraj_preuzimanja < NOW());

    UPDATE ponuda_hrane
       SET status = 'istekla'
     WHERE status = 'dostupna'
       AND kraj_preuzimanja < NOW();
END$$

DELIMITER ;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
