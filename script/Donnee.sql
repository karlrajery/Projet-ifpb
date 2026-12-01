-- =====================================================================
-- Données de test adaptées au schéma de init.sql (Oracle)
-- Identifiants explicites (aucun NEXTVAL). A lancer après init.sql :
-- remplace les données d'exemple de init.sql (types, coefficients, PU,
-- communes, quartiers, bâtiments, niveaux, impositions).
-- =====================================================================

-- 0. Nettoyage (ordre inverse des clés étrangères)
delete from imposition_valide;
delete from imposition_invalide;
delete from imposition;
delete from niveau;
delete from batiment;
delete from quartier;
delete from commune;
delete from pu;
delete from type_revetement;

-- 1. Types de revêtement
insert into type_revetement (id_type_revetement, revetement, coefficient) values ('REV1', 'Ciment',       1.00);
insert into type_revetement (id_type_revetement, revetement, coefficient) values ('REV2', 'Carrelage',    1.15);
insert into type_revetement (id_type_revetement, revetement, coefficient) values ('REV3', 'Bois',         1.10);
insert into type_revetement (id_type_revetement, revetement, coefficient) values ('REV4', 'Terre battue', 0.80);
insert into type_revetement (id_type_revetement, revetement, coefficient) values ('REV5', 'Marbre',       1.40);

-- 2. Prix unitaire (la date de fin est incluse : fin = veille du début suivant)
insert into pu (id_pu, pu, debut, fin) values ('PU1', 2500, date '2026-01-01', date '2026-02-28');
insert into pu (id_pu, pu, debut, fin) values ('PU2', 3000, date '2026-03-01', date '2026-05-31');
insert into pu (id_pu, pu, debut, fin) values ('PU3', 3200, date '2026-06-01', date '2026-08-31');
insert into pu (id_pu, pu, debut, fin) values ('PU4', 4000, date '2026-09-01', null);

-- 3. Communes et quartiers
insert into commune (id_commune, nom_commune) values ('C1', 'Ampitatafika');
insert into commune (id_commune, nom_commune) values ('C2', 'Sabotsy Namehana');
insert into commune (id_commune, nom_commune) values ('C3', 'Tanjombato');
insert into commune (id_commune, nom_commune) values ('C4', 'Antananarivo Renivohitra');

insert into quartier (id_quartier, nom_quartier, id_commune) values ('Q1', 'Mahamasina', 'C4');
insert into quartier (id_quartier, nom_quartier, id_commune) values ('Q2', 'Anosy1', 'C4');
insert into quartier (id_quartier, nom_quartier, id_commune) values ('Q3', 'Anosy2', 'C4');
insert into quartier (id_quartier, nom_quartier, id_commune) values ('Q4', 'Amparibe', 'C4');
insert into quartier (id_quartier, nom_quartier, id_commune) values ('Q5', 'Ampitatafika Centre', 'C1');
insert into quartier (id_quartier, nom_quartier, id_commune) values ('Q6', 'Sabotsy Namehana Centre', 'C2');
insert into quartier (id_quartier, nom_quartier, id_commune) values ('Q7', 'Tanjombato Centre', 'C3');

-- 4. Bâtiments : 20 bâtiments, cinq par commune

insert into batiment (id_batiment, nom_batiment, adresse_batiment, nombre_niveau, id_quartier) values ('B1', 'TEST-001', 'Lot TEST-001, Ampitatafika', 1, 'Q5');
insert into batiment (id_batiment, nom_batiment, adresse_batiment, nombre_niveau, id_quartier) values ('B2', 'TEST-002', 'Lot TEST-002, Ampitatafika', 2, 'Q5');
insert into batiment (id_batiment, nom_batiment, adresse_batiment, nombre_niveau, id_quartier) values ('B3', 'TEST-003', 'Lot TEST-003, Ampitatafika', 3, 'Q5');
insert into batiment (id_batiment, nom_batiment, adresse_batiment, nombre_niveau, id_quartier) values ('B4', 'TEST-004', 'Lot TEST-004, Ampitatafika', 4, 'Q5');
insert into batiment (id_batiment, nom_batiment, adresse_batiment, nombre_niveau, id_quartier) values ('B5', 'TEST-005', 'Lot TEST-005, Ampitatafika', 5, 'Q5');
insert into batiment (id_batiment, nom_batiment, adresse_batiment, nombre_niveau, id_quartier) values ('B6', 'TEST-006', 'Lot TEST-006, Antananarivo Renivohitra', 6, 'Q1');
insert into batiment (id_batiment, nom_batiment, adresse_batiment, nombre_niveau, id_quartier) values ('B7', 'TEST-007', 'Lot TEST-007, Antananarivo Renivohitra', 7, 'Q1');
insert into batiment (id_batiment, nom_batiment, adresse_batiment, nombre_niveau, id_quartier) values ('B8', 'TEST-008', 'Lot TEST-008, Antananarivo Renivohitra', 1, 'Q1');
insert into batiment (id_batiment, nom_batiment, adresse_batiment, nombre_niveau, id_quartier) values ('B9', 'TEST-009', 'Lot TEST-009, Antananarivo Renivohitra', 2, 'Q1');
insert into batiment (id_batiment, nom_batiment, adresse_batiment, nombre_niveau, id_quartier) values ('B10', 'TEST-010', 'Lot TEST-010, Antananarivo Renivohitra', 3, 'Q1');
insert into batiment (id_batiment, nom_batiment, adresse_batiment, nombre_niveau, id_quartier) values ('B11', 'TEST-011', 'Lot TEST-011, Sabotsy Namehana', 4, 'Q6');
insert into batiment (id_batiment, nom_batiment, adresse_batiment, nombre_niveau, id_quartier) values ('B12', 'TEST-012', 'Lot TEST-012, Sabotsy Namehana', 5, 'Q6');
insert into batiment (id_batiment, nom_batiment, adresse_batiment, nombre_niveau, id_quartier) values ('B13', 'TEST-013', 'Lot TEST-013, Sabotsy Namehana', 6, 'Q6');
insert into batiment (id_batiment, nom_batiment, adresse_batiment, nombre_niveau, id_quartier) values ('B14', 'TEST-014', 'Lot TEST-014, Sabotsy Namehana', 7, 'Q6');
insert into batiment (id_batiment, nom_batiment, adresse_batiment, nombre_niveau, id_quartier) values ('B15', 'TEST-015', 'Lot TEST-015, Sabotsy Namehana', 1, 'Q6');
insert into batiment (id_batiment, nom_batiment, adresse_batiment, nombre_niveau, id_quartier) values ('B16', 'TEST-016', 'Lot TEST-016, Tanjombato', 2, 'Q7');
insert into batiment (id_batiment, nom_batiment, adresse_batiment, nombre_niveau, id_quartier) values ('B17', 'TEST-017', 'Lot TEST-017, Tanjombato', 3, 'Q7');
insert into batiment (id_batiment, nom_batiment, adresse_batiment, nombre_niveau, id_quartier) values ('B18', 'TEST-018', 'Lot TEST-018, Tanjombato', 4, 'Q7');
insert into batiment (id_batiment, nom_batiment, adresse_batiment, nombre_niveau, id_quartier) values ('B19', 'TEST-019', 'Lot TEST-019, Tanjombato', 5, 'Q7');
insert into batiment (id_batiment, nom_batiment, adresse_batiment, nombre_niveau, id_quartier) values ('B20', 'TEST-020', 'Lot TEST-020, Tanjombato', 6, 'Q7');

-- 5. Niveaux : identiques à la source (num_niveau 0 = rez-de-chaussée, coefficient propre à chaque niveau)
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N1', 'B1', 0, 72.00, 1.00, 'REV1');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N2', 'B2', 0, 95.00, 0.95, 'REV2');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N3', 'B2', 1, 91.00, 1.05, 'REV3');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N4', 'B3', 0, 110.00, 1.05, 'REV3');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N5', 'B3', 1, 106.00, 0.90, 'REV4');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N6', 'B3', 2, 102.00, 1.10, 'REV5');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N7', 'B4', 0, 68.00, 0.90, 'REV4');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N8', 'B4', 1, 64.00, 1.10, 'REV5');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N9', 'B4', 2, 60.00, 1.00, 'REV1');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N10', 'B4', 3, 56.00, 0.95, 'REV2');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N11', 'B5', 0, 130.00, 1.10, 'REV5');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N12', 'B5', 1, 126.00, 1.00, 'REV1');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N13', 'B5', 2, 122.00, 0.95, 'REV2');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N14', 'B5', 3, 118.00, 1.05, 'REV3');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N15', 'B5', 4, 114.00, 0.90, 'REV4');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N16', 'B6', 0, 88.00, 1.00, 'REV1');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N17', 'B6', 1, 84.00, 0.95, 'REV2');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N18', 'B6', 2, 80.00, 1.05, 'REV3');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N19', 'B6', 3, 76.00, 0.90, 'REV4');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N20', 'B6', 4, 72.00, 1.10, 'REV5');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N21', 'B6', 5, 68.00, 1.00, 'REV1');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N22', 'B7', 0, 145.00, 0.95, 'REV2');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N23', 'B7', 1, 141.00, 1.05, 'REV3');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N24', 'B7', 2, 137.00, 0.90, 'REV4');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N25', 'B7', 3, 133.00, 1.10, 'REV5');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N26', 'B7', 4, 129.00, 1.00, 'REV1');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N27', 'B7', 5, 125.00, 0.95, 'REV2');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N28', 'B7', 6, 121.00, 1.05, 'REV3');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N29', 'B8', 0, 80.00, 1.05, 'REV3');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N30', 'B9', 0, 102.00, 0.90, 'REV4');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N31', 'B9', 1, 98.00, 1.10, 'REV5');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N32', 'B10', 0, 125.00, 1.10, 'REV5');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N33', 'B10', 1, 121.00, 1.00, 'REV1');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N34', 'B10', 2, 117.00, 0.95, 'REV2');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N35', 'B11', 0, 75.00, 1.00, 'REV1');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N36', 'B11', 1, 71.00, 0.95, 'REV2');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N37', 'B11', 2, 67.00, 1.05, 'REV3');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N38', 'B11', 3, 63.00, 0.90, 'REV4');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N39', 'B12', 0, 118.00, 0.95, 'REV2');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N40', 'B12', 1, 114.00, 1.05, 'REV3');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N41', 'B12', 2, 110.00, 0.90, 'REV4');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N42', 'B12', 3, 106.00, 1.10, 'REV5');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N43', 'B12', 4, 102.00, 1.00, 'REV1');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N44', 'B13', 0, 140.00, 1.05, 'REV3');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N45', 'B13', 1, 136.00, 0.90, 'REV4');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N46', 'B13', 2, 132.00, 1.10, 'REV5');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N47', 'B13', 3, 128.00, 1.00, 'REV1');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N48', 'B13', 4, 124.00, 0.95, 'REV2');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N49', 'B13', 5, 120.00, 1.05, 'REV3');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N50', 'B14', 0, 92.00, 0.90, 'REV4');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N51', 'B14', 1, 88.00, 1.10, 'REV5');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N52', 'B14', 2, 84.00, 1.00, 'REV1');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N53', 'B14', 3, 80.00, 0.95, 'REV2');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N54', 'B14', 4, 76.00, 1.05, 'REV3');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N55', 'B14', 5, 72.00, 0.90, 'REV4');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N56', 'B14', 6, 68.00, 1.10, 'REV5');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N57', 'B15', 0, 65.00, 1.10, 'REV5');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N58', 'B16', 0, 105.00, 1.00, 'REV1');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N59', 'B16', 1, 101.00, 0.95, 'REV2');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N60', 'B17', 0, 115.00, 0.95, 'REV2');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N61', 'B17', 1, 111.00, 1.05, 'REV3');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N62', 'B17', 2, 107.00, 0.90, 'REV4');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N63', 'B18', 0, 135.00, 1.05, 'REV3');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N64', 'B18', 1, 131.00, 0.90, 'REV4');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N65', 'B18', 2, 127.00, 1.10, 'REV5');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N66', 'B18', 3, 123.00, 1.00, 'REV1');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N67', 'B19', 0, 85.00, 0.90, 'REV4');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N68', 'B19', 1, 81.00, 1.10, 'REV5');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N69', 'B19', 2, 77.00, 1.00, 'REV1');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N70', 'B19', 3, 73.00, 0.95, 'REV2');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N71', 'B19', 4, 69.00, 1.05, 'REV3');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N72', 'B20', 0, 120.00, 1.10, 'REV5');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N73', 'B20', 1, 116.00, 1.00, 'REV1');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N74', 'B20', 2, 112.00, 0.95, 'REV2');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N75', 'B20', 3, 108.00, 1.05, 'REV3');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N76', 'B20', 4, 104.00, 0.90, 'REV4');
insert into niveau (id_niveau, id_batiment, num_niveau, surface, coefficient, id_type_revetement) values ('N77', 'B20', 5, 100.00, 1.10, 'REV5');

commit;
    
-- 7. Séquences : les prochains NEXTVAL repartent après les identifiants ci-dessus
drop sequence seq_revetement;
create sequence seq_revetement     start with 6  increment by 1 minvalue 0 nocache;
drop sequence seq_pu;
create sequence seq_pu             start with 5  increment by 1 minvalue 0 nocache;
drop sequence seq_commune;
create sequence seq_commune        start with 5  increment by 1 minvalue 0 nocache;
drop sequence seq_quartier;
create sequence seq_quartier       start with 8  increment by 1 minvalue 0 nocache;
drop sequence seq_batiment;
create sequence seq_batiment       start with 21 increment by 1 minvalue 0 nocache;
drop sequence seq_niveau;
create sequence seq_niveau         start with 78 increment by 1 minvalue 0 nocache;

-- 8. Vérification
select b.id_batiment, b.nom_batiment, c.nom_commune, count(n.id_niveau) as nb_niveaux
from batiment b
join quartier q on q.id_quartier = b.id_quartier
join commune c on c.id_commune = q.id_commune
left join niveau n on n.id_batiment = b.id_batiment
group by b.id_batiment, b.nom_batiment, c.nom_commune
order by to_number(substr(b.id_batiment, 2));   