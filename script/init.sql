create user impot identified by impot;

grant dba to impot;

    create table commune (
        id_commune  varchar2(10) primary key,
        nom_commune varchar2(50) not null
    );

    create sequence seq_commune minvalue 1 start with 1 increment by 1 nocache;

    create table quartier (
        id_quartier  varchar2(10) primary key,
        nom_quartier varchar2(50) not null,
        id_commune   varchar2(10),
        constraint fk_quartier_commune
        foreign key (id_commune)
        references commune(id_commune)
    );

    create sequence seq_quartier minvalue 1 start with 1 increment by 1 nocache;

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

    create sequence seq_batiment minvalue 1 start with 1 increment by 1 nocache;

    create table type_revetement (
        id_type_revetement  varchar2(10) primary key,
        revetement          varchar2(20) not null,
        coefficient         number(4,2) not null
    );

    create sequence seq_revetement minvalue 1 start with 1 increment by 1 nocache;

    create table pu (
        id_pu   varchar2(10) primary key,
        pu      number(10,2) not null,
        debut   date,
        fin     date
    );

    create sequence seq_pu minvalue 1 start with 1 increment by 1 nocache;

    -- (coefficient par niveau désormais stocké dans niveau.coefficient)
    -- create table coeff_niveau (
    --     num_niveau  number(2) primary key,
    --     coefficient number(4,2) not null
    -- );

    -- create sequence seq_coeff_niveau minvalue 1 start with 1 increment by 1 nocache;

    create table niveau (
        id_niveau           varchar2(10) primary key,
        id_batiment         varchar2(10) not null,
        num_niveau          number(2) not null,
        surface             number(10,2) not null,
        coefficient         number(4,2) not null,
        id_type_revetement  varchar2(10) not null,
        constraint fk_niv_bat
        foreign key (id_batiment)
        references batiment(id_batiment),
        constraint fk_niv_rev
        foreign key (id_type_revetement)
        references type_revetement(id_type_revetement)
    );

    create sequence seq_niveau minvalue 1 start with 1 increment by 1 nocache;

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

    create sequence seq_imposition minvalue 1 start with 1 increment by 1 nocache;

    create table imposition_valide (
        id_imposition_valide  varchar2(10) primary key,
        id_imposition         varchar2(10) not null,
        date_validation       date not null,
        constraint uq_valide_imp unique (id_imposition),
        constraint fk_valide_imp
        foreign key (id_imposition)
        references imposition(id_imposition)
    );

    create sequence seq_imposition_valide minvalue 1 start with 1 increment by 1 nocache;

    create table imposition_invalide (
        id_imposition_invalide  varchar2(10) primary key,
        id_imposition           varchar2(10) not null,
        date_invalidation       date not null,
        constraint uq_invalide_imp unique (id_imposition),
        constraint fk_invalide_imp
        foreign key (id_imposition)
        references imposition(id_imposition)
    );

    create sequence seq_imposition_invalide minvalue 1 start with 1 increment by 1 nocache;

    create or replace view v_niveau_complet as
    select n.id_batiment, n.num_niveau, n.surface,
            n.id_type_revetement, t.revetement,
            t.coefficient  as coeff_revetement,
            n.coefficient  as coeff_niveau,
            p.pu,
            p.debut as pu_debut,
            p.fin   as pu_fin
    from niveau n
    join type_revetement t on t.id_type_revetement = n.id_type_revetement
    -- join coeff_niveau cn on cn.num_niveau = n.num_niveau
    cross join pu p;

-- insert into type_revetement values ('REV'||seq_revetement.nextval, 'Bois',     0.5);
-- insert into type_revetement values ('REV'||seq_revetement.nextval, 'Brique',   0.7);
-- insert into type_revetement values ('REV'||seq_revetement.nextval, 'Parpaing', 0.8);

-- insert into coeff_niveau values (1, 1.00);
-- insert into coeff_niveau values (2, 0.90);
-- insert into coeff_niveau values (3, 0.80);
-- insert into coeff_niveau values (4, 0.70);

-- insert into pu values ('PU'||seq_pu.nextval, 1000, date '2026-01-01', date '2026-03-31');
-- insert into pu values ('PU'||seq_pu.nextval, 2000, date '2026-04-01', date '2026-07-31');
-- insert into pu values ('PU'||seq_pu.nextval, 4500, date '2026-08-01', date '2026-11-30');
-- insert into pu values ('PU'||seq_pu.nextval, 3700, date '2026-12-01', null);

-- insert into commune values ('C'||seq_commune.nextval, 'Ampitatafika');
-- insert into commune values ('C'||seq_commune.nextval, 'Sabotsy Namehana');
-- insert into commune values ('C'||seq_commune.nextval, 'Tanjombato');
-- insert into commune values ('C'||seq_commune.nextval, 'Antananarivo Renivohitra');

-- insert into quartier values ('Q'||seq_quartier.nextval, 'Mahamasina', 'C4');
-- insert into quartier values ('Q'||seq_quartier.nextval, 'Anosy1', 'C4');
-- insert into quartier values ('Q'||seq_quartier.nextval, 'Anosy2', 'C4');
-- insert into quartier values ('Q'||seq_quartier.nextval, 'Amparibe', 'C4');

-- insert into batiment values ('B'||seq_batiment.nextval, 'Maison'||seq_batiment.nextval, 'Lot A, Rue'||seq_batiment.nextval, 2, 'Q4');
-- insert into batiment values ('B'||seq_batiment.nextval, 'Maison'||seq_batiment.nextval, 'Lot B, Rue'||seq_batiment.nextval, 3, 'Q4');
-- insert into batiment values ('B'||seq_batiment.nextval, 'Maison'||seq_batiment.nextval, 'Lot C, Rue'||seq_batiment.nextval, 1, 'Q4');
-- insert into batiment values ('B'||seq_batiment.nextval, 'Maison'||seq_batiment.nextval, 'Lot D, Rue'||seq_batiment.nextval, 1, 'Q4');
-- insert into batiment values ('B'||seq_batiment.nextval, 'Maison'||seq_batiment.nextval, 'Lot E, Rue'||seq_batiment.nextval, 1, 'Q4');
-- insert into batiment values ('B'||seq_batiment.nextval, 'Maison'||seq_batiment.nextval, 'Lot F, Rue'||seq_batiment.nextval, 1, 'Q4');
-- insert into batiment values ('B'||seq_batiment.nextval, 'Maison'||seq_batiment.nextval, 'Lot G, Rue'||seq_batiment.nextval, 1, 'Q4');
-- insert into batiment values ('B'||seq_batiment.nextval, 'Maison'||seq_batiment.nextval, 'Lot H, Rue'||seq_batiment.nextval, 1, 'Q4');
-- insert into batiment values ('B'||seq_batiment.nextval, 'Maison'||seq_batiment.nextval, 'Lot I, Rue'||seq_batiment.nextval, 1, 'Q4');
-- insert into batiment values ('B'||seq_batiment.nextval, 'Maison'||seq_batiment.nextval, 'Lot J, Rue'||seq_batiment.nextval, 1, 'Q4');

-- insert into niveau values ('N'||seq_niveau.nextval, 'B1', 1, 100, 1.00, 'REV2');
-- insert into niveau values ('N'||seq_niveau.nextval, 'B1', 2, 80, 0.90, 'REV1');
-- insert into niveau values ('N'||seq_niveau.nextval, 'B2', 1, 150, 1.00, 'REV3');
-- insert into niveau values ('N'||seq_niveau.nextval, 'B2', 2, 150, 0.90, 'REV3');
-- insert into niveau values ('N'||seq_niveau.nextval, 'B2', 3, 120, 0.80, 'REV1');
-- insert into niveau values ('N'||seq_niveau.nextval, 'B3', 1, 200, 1.00, 'REV2');
-- insert into niveau values ('N'||seq_niveau.nextval, 'B4', 1, 150, 1.00, 'REV3');
-- insert into niveau values ('N'||seq_niveau.nextval, 'B5', 1, 90, 1.00, 'REV1');
-- insert into niveau values ('N'||seq_niveau.nextval, 'B6', 1, 110, 1.00, 'REV2');
-- insert into niveau values ('N'||seq_niveau.nextval, 'B7', 1, 130, 1.00, 'REV3');
-- insert into niveau values ('N'||seq_niveau.nextval, 'B8', 1, 170, 1.00, 'REV1');
-- insert into niveau values ('N'||seq_niveau.nextval, 'B9', 1, 140, 1.00, 'REV2');
-- insert into niveau values ('N'||seq_niveau.nextval, 'B10', 1, 160, 1.00, 'REV3');

commit; 
commit;