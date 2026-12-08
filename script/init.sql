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
    date_validation       date not null,
    constraint uq_valide_imp unique (id_imposition),
    constraint fk_valide_imp
    foreign key (id_imposition)
    references imposition(id_imposition)
);

create sequence seq_imposition_valide minvalue 0 start with 0 increment by 1 nocache;

create table imposition_invalide (
    id_imposition_invalide  varchar2(10) primary key,
    id_imposition           varchar2(10) not null,
    date_invalidation       date not null,
    constraint uq_invalide_imp unique (id_imposition),
    constraint fk_invalide_imp
    foreign key (id_imposition)
    references imposition(id_imposition)
);

create sequence seq_imposition_invalide minvalue 0 start with 0 increment by 1 nocache;

