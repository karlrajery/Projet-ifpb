create user impot identified by impot;

grant dba to impot;

create table commune (
    id_commune  varchar2(10) primary key,
    nom_commune varchar2(50) not null
);

create sequence seq_commune minvalue 0 start with 0 increment by 1 nocache;

create table quartier (
    id_quartier  varchar2(10) primary key,
    nom_quartier varchar2(50) not null,
    id_commune   varchar2(10),
    constraint fk_quartier_commune
    foreign key (id_commune)
    references commune(id_commune)
);

create sequence seq_quartier minvalue 0 start with 0 increment by 1 nocache;

create table batiment (
    id_batiment         varchar2(10) primary key,
    nom_batiment        varchar2(50) not null,
    adresse_batiment    varchar2(100) not null,
    nombre_niveau       number(2) not null,
    id_quartier         varchar2(10),
    constraint fk_batiment_quartier
    foreign key (id_quartier)
    references quartier(id_quartier)
);

create sequence seq_batiment minvalue 0 start with 0 increment by 1 nocache;

create table type_revetement (
    id_type_revetement  varchar2(10) primary key,
    revetement          varchar2(20) not null,
    coefficient         number(4,2) not null
);

create sequence seq_revetement minvalue 0 start with 0 increment by 1 nocache;

create table pu (
    id_pu   varchar2(10) primary key,
    pu      number(10,2) not null,
    debut   date,
    fin     date
);

create sequence seq_pu minvalue 0 start with 0 increment by 1 nocache;

create table coeff_niveau (
    num_niveau  number(2) primary key,
    coefficient number(4,2) not null
);

create sequence seq_coeff_niveau minvalue 0 start with 0 increment by 1 nocache;

create table niveau (
    id_niveau           varchar2(10) primary key,
    id_batiment         varchar2(10) not null,
    num_niveau          number(2) not null,
    surface             number(10,2) not null,
    id_type_revetement  varchar2(10) not null,
    constraint fk_niv_bat
    foreign key (id_batiment)
    references batiment(id_batiment),
    constraint fk_niv_rev
    foreign key (id_type_revetement)
    references type_revetement(id_type_revetement)
);

create sequence seq_niveau minvalue 0 start with 0 increment by 1 nocache;

create table imposition (
    id_imposition   varchar2(10) primary key,
    id_batiment     varchar2(10),
    impot           number(10,2),
    debut           date,
    fin             date,
    constraint fk_imp_bat
    foreign key (id_batiment)
    references batiment(id_batiment)
);

create sequence seq_imposition minvalue 0 start with 0 increment by 1 nocache;

create table imposition_valide (
    id_imposition_valide  varchar2(10) primary key,
    id_imposition         varchar2(10) not null,
    constraint uq_valide_imp unique (id_imposition),
    constraint fk_valide_imp
    foreign key (id_imposition)
    references imposition(id_imposition)
);

create sequence seq_imposition_valide minvalue 0 start with 0 increment by 1 nocache;

create table imposition_invalide (
    id_imposition_invalide  varchar2(10) primary key,
    id_imposition           varchar2(10) not null,
    constraint uq_invalide_imp unique (id_imposition),
    constraint fk_invalide_imp
    foreign key (id_imposition)
    references imposition(id_imposition)
);

create sequence seq_imposition_invalide minvalue 0 start with 0 increment by 1 nocache;

create or replace view v_niveau_complet as
select n.id_batiment, n.num_niveau, n.surface,
        n.id_type_revetement, t.revetement,
        t.coefficient  as coeff_revetement,
        cn.coefficient as coeff_niveau,
        p.pu,
        p.debut as pu_debut,
        p.fin   as pu_fin
from niveau n
join type_revetement t on t.id_type_revetement = n.id_type_revetement
join coeff_niveau cn on cn.num_niveau = n.num_niveau
cross join pu p;

insert into type_revetement values ('REV1', 'Bois',     0.5);
insert into type_revetement values ('REV2', 'Brique',   0.7);
insert into type_revetement values ('REV3', 'Parpaing', 0.8);

insert into coeff_niveau values (1, 1.00);
insert into coeff_niveau values (2, 0.90);
insert into coeff_niveau values (3, 0.80);
insert into coeff_niveau values (4, 0.70);

insert into pu values ('PU1', 1000, date '2025-01-01', date '2025-12-31');
insert into pu values ('PU2', 1200, date '2026-01-01', null);

insert into commune values ('C1', 'Commune 1');
insert into commune values ('C2', 'Commune 2');

insert into quartier values ('Q1', 'Quartier 1', 'C1');
insert into quartier values ('Q2', 'Quartier 2', 'C1');
insert into quartier values ('Q3', 'Quartier 3', 'C2');

insert into batiment values ('B001', 'Résidence A', 'Lot A, Rue 1', 2, 'Q1');
insert into batiment values ('B002', 'Immeuble B',  'Lot B, Rue 2', 3, 'Q2');
insert into batiment values ('B003', 'Villa C',     'Lot C, Rue 3', 1, 'Q3');

insert into niveau values ('N001', 'B001', 1, 100, 'REV2');
insert into niveau values ('N002', 'B001', 2,  80, 'REV1');
insert into niveau values ('N003', 'B002', 1, 150, 'REV3');
insert into niveau values ('N004', 'B002', 2, 150, 'REV3');
insert into niveau values ('N005', 'B002', 3, 120, 'REV1');
insert into niveau values ('N006', 'B003', 1, 200, 'REV2');

commit;