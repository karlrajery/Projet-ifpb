create user impot identified by impot;

grant dba to impot;

create table batiment (
    id_batiment         varchar2(10) primary key,
    nom_batiment        varchar2(50) not null,
    adresse_batiment    varchar2(100) not null,
    nombre_niveau       number(2) not null
);

create sequence seq_batiment minvalue 0 start with 0 increment by 1 nocache;

create table type_revetement(
    id_type_revetement  varchar2(10) primary key,
    revetement          varchar2(20) not null,
    coefficient         number (4,2) not null
);

create sequence seq_revetement minvalue 0 start with 0 increment by 1 nocache;

create table pu(
    id_pu   varchar2(10) primary key,        
    pu      number (10,2) not null,
    debut   date ,
    fin     date 
)

create table niveau(
    id_niveau           varchar2(10) primary key,
    id_batiment         varchar2(10) not null,
    num_niveau          number(2) not null,
    coeff_niveau        number(4,2) not null,
    surface             number(10,2) not null,
    id_type_revetement  varchar2(10) not null,
    constraint fk_niv_bat
    foreign key (id_batiment)
    references batiment(id_batiment),
    constraint fk_niv_rev
    foreign key (id_type_revetement)
    references type_revetement(id_type_revetement)
);

create sequence seq_pu minvalue 0 start with 0 increment by 1 nocache;

create table coeff_niveau(
    num_niveau  number(2) primary key,
    coefficient number(4,2)  not null
);

create sequence seq_coeff_niveau minvalue 0 start with 0 increment by 1 nocache;

create table imposition(
    id_imposition   varchar2(10) primary key,
    id_batiment     varchar2(10) ,
    impot           number (10,2),
    debut           date,
    fin             date,
    constraint fk_imp_bat 
    foreign key (id_batiment)
    references batiment(id_batiment)
);

create sequence seq_imposition minvalue 0 start with 0 increment by 1 nocache;

create table imposition_valide(
    id_imposition   varchar2(10) primary key,
    id_batiment     varchar2(10) ,
    impot           number (10,2),
    constraint fk_imp_bat_valide 
    foreign key (id_batiment)
    references batiment(id_batiment)
);

create sequence seq_imposition minvalue 0 start with 0 increment by 1 nocache;


create table imposition_invalide(
    id_imposition   varchar2(10) primary key,
    id_batiment     varchar2(10) ,
    impot           number (10,2),
    constraint fk_imp_bat_invalide
    foreign key (id_batiment)
    references batiment(id_batiment)
);

create sequence seq_imposition minvalue 0 start with 0 increment by 1 nocache;


create or replace view v_niveau_impot as
select 
    n.id_batiment , n.num_niveau , n.surface ,
    n.id_type_revetement ,t.revetement, 
    t.coefficient as coeff_revetement,
    cn.coefficient as coeff_niveau ,
    p.pu,
    t.coefficient * p.pu * n.surface * cn.coefficient as impot
from niveau n
join type_revetement t 
on t.id_type_revetement = n.id_type_revetement
join coeff_niveau cn on cn.num_niveau = n.num_niveau
left join pu p
on p.debut <= sysdate and nvl(p.fin , sysdate) >= sysdate