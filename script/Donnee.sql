
insert into type_revetement values ('REV'||seq_revetement.nextval, 'Bois',     1);
insert into type_revetement values ('REV'||seq_revetement.nextval, 'Brique',   1);
insert into type_revetement values ('REV'||seq_revetement.nextval, 'Parpaing', 1);

insert into coeff_niveau values (0, 1.00);
insert into coeff_niveau values (1, 0.80);
insert into coeff_niveau values (2, 0.60);
insert into coeff_niveau values (3, 0.40);

insert into pu values ('PU'||seq_pu.nextval, 1000, date '2026-01-01', date '2026-03-31');
insert into pu values ('PU'||seq_pu.nextval, 1000, date '2026-04-01', date '2026-07-31');
insert into pu values ('PU'||seq_pu.nextval, 1000, date '2026-08-01', date '2026-11-30');
insert into pu values ('PU'||seq_pu.nextval, 1000, date '2026-12-01', null);

insert into commune values ('C'||seq_commune.nextval, 'Ampitatafika');
insert into commune values ('C'||seq_commune.nextval, 'Sabotsy Namehana');
insert into commune values ('C'||seq_commune.nextval, 'Tanjombato');
insert into commune values ('C'||seq_commune.nextval, 'Antananarivo Renivohitra');

insert into quartier values ('Q'||seq_quartier.nextval, 'Mahamasina', 'C4');
insert into quartier values ('Q'||seq_quartier.nextval, 'Anosy1', 'C4');
insert into quartier values ('Q'||seq_quartier.nextval, 'Anosy2', 'C4');
insert into quartier values ('Q'||seq_quartier.nextval, 'Amparibe', 'C4');

insert into batiment values ('B'||seq_batiment.nextval, 'Maison'||seq_batiment.nextval, 'Lot A, Rue'||seq_batiment.nextval, 2, 'Q4');
insert into batiment values ('B'||seq_batiment.nextval, 'Maison'||seq_batiment.nextval, 'Lot B, Rue'||seq_batiment.nextval, 1, 'Q4');
insert into batiment values ('B'||seq_batiment.nextval, 'Maison'||seq_batiment.nextval, 'Lot C, Rue'||seq_batiment.nextval, 2, 'Q4');
insert into batiment values ('B'||seq_batiment.nextval, 'Maison'||seq_batiment.nextval, 'Lot D, Rue'||seq_batiment.nextval, 1, 'Q1');
insert into batiment values ('B'||seq_batiment.nextval, 'Maison'||seq_batiment.nextval, 'Lot E, Rue'||seq_batiment.nextval, 1, 'Q1');
insert into batiment values ('B'||seq_batiment.nextval, 'Maison'||seq_batiment.nextval, 'Lot F, Rue'||seq_batiment.nextval, 3, 'Q3');
insert into batiment values ('B'||seq_batiment.nextval, 'Maison'||seq_batiment.nextval, 'Lot G, Rue'||seq_batiment.nextval, 1, 'Q2');
insert into batiment values ('B'||seq_batiment.nextval, 'Maison'||seq_batiment.nextval, 'Lot H, Rue'||seq_batiment.nextval, 1, 'Q3');
insert into batiment values ('B'||seq_batiment.nextval, 'Maison'||seq_batiment.nextval, 'Lot I, Rue'||seq_batiment.nextval, 3, 'Q2');
insert into batiment values ('B'||seq_batiment.nextval, 'Maison'||seq_batiment.nextval, 'Lot J, Rue'||seq_batiment.nextval, 4, 'Q1');

insert into niveau values ('N'||seq_niveau.nextval, 'B1', 0, 45, 'REV1');
insert into niveau values ('N'||seq_niveau.nextval, 'B1', 1, 45, 'REV1');

insert into niveau values ('N'||seq_niveau.nextval, 'B2', 0, 100, 'REV1');

insert into niveau values ('N'||seq_niveau.nextval, 'B3', 0, 120, 'REV1');
insert into niveau values ('N'||seq_niveau.nextval, 'B3', 1, 60, 'REV1');

insert into niveau values ('N'||seq_niveau.nextval, 'B4', 0, 55, 'REV1');

insert into niveau values ('N'||seq_niveau.nextval, 'B5', 0, 70, 'REV1');

insert into niveau values ('N'||seq_niveau.nextval, 'B6', 0, 100, 'REV2');
insert into niveau values ('N'||seq_niveau.nextval, 'B6', 1, 100, 'REV2');
insert into niveau values ('N'||seq_niveau.nextval, 'B6', 2, 80, 'REV2');

insert into niveau values ('N'||seq_niveau.nextval, 'B7', 0, 40, 'REV1');

insert into niveau values ('N'||seq_niveau.nextval, 'B8', 0, 88, 'REV1');

insert into niveau values ('N'||seq_niveau.nextval, 'B9', 0, 90, 'REV2');
insert into niveau values ('N'||seq_niveau.nextval, 'B9', 1, 80, 'REV2');
insert into niveau values ('N'||seq_niveau.nextval, 'B9', 2, 30, 'REV2');

insert into niveau values ('N'||seq_niveau.nextval, 'B10', 0, 200, 'REV2');
insert into niveau values ('N'||seq_niveau.nextval, 'B10', 1, 180, 'REV2');
insert into niveau values ('N'||seq_niveau.nextval, 'B10', 2, 170, 'REV2');
insert into niveau values ('N'||seq_niveau.nextval, 'B10', 3, 100, 'REV2');

commit;