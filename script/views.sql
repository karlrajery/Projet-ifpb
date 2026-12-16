-- PU en vigueur aujourd'hui (début passé, fin vide ou pas encore passée)
create or replace view v_pu_en_cours as
select id_pu, pu, debut, fin
from pu
where debut <= sysdate
and (fin is null or fin >= trunc(sysdate));


-- PU ouvert : celui qui n'a pas de date de fin (c'est lui que Pu.modifier termine)
create or replace view v_pu_ouvert as
select id_pu, pu, debut, fin
from pu
where fin is null;


-- Chaque niveau avec ses coefficients et le PU en cours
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
cross join v_pu_en_cours p;


-- Impôt d'un bâtiment = somme de ses niveaux (revêtement x PU x surface x niveau)
create or replace view v_batiment_impot as
select id_batiment,
        count(*) as nb_niveau,
        sum(coeff_revetement * pu * surface * coeff_niveau) as impot
from v_niveau_complet
group by id_batiment;


-- Bâtiment avec son quartier et sa commune (pour filtrer par zone)
create or replace view v_batiment_zone as
select b.id_batiment, b.nom_batiment, b.adresse_batiment, b.nombre_niveau,
        b.id_quartier, q.id_commune
from batiment b
left join quartier q on q.id_quartier = b.id_quartier;


-- Imposition en cours = pas invalide (soit en attente, soit valide)
create or replace view v_imposition_courante as
select i.id_imposition, i.id_batiment, i.impot, i.debut, i.fin
from imposition i
where not exists
    (select 1 from imposition_invalide x where x.id_imposition = i.id_imposition);


create or replace view v_imposition_en_attente as
select i.id_imposition, 
    i.id_batiment, 
    i.impot, i.debut, i.fin 
from imposition i
where not exists
    (select 1 from imposition_invalide x where x.id_imposition = i.id_imposition) 
and not exists
    (select 1 from imposition_valide v where v.id_imposition = i.id_imposition) ;


create or replace view v_imposition_valide as
select i.id_imposition, 
    i.id_batiment, 
    i.impot, i.debut, i.fin, 
    to_char(v.date_validation, 'DD/MM/YYYY HH24:MI') as date_statut 
from imposition i 
join imposition_valide v on v.id_imposition = i.id_imposition 
and not exists 
    (select 1 from imposition_invalide x where x.id_imposition = i.id_imposition) 
order by i.id_batiment;


create or replace view v_imposition_invalide as
select i.id_imposition, 
    i.id_batiment, i.impot, 
    i.debut, i.fin, 
    to_char(x.date_invalidation, 'DD/MM/YYYY HH24:MI') as date_statut 
from imposition i 
join imposition_invalide x on x.id_imposition = i.id_imposition 
order by i.id_batiment, i.id_imposition;