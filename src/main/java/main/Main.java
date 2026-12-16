package main;

// import batiment.*;
import batiment.Batiment;
import connexion.Connexion;
import exception.ImpotException;
import mapping.Mapping;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        try (Connection conn = Connexion.getConnection()) {
            conn.setAutoCommit(false);

            System.out.println("--- find avec tableau ---");
            Batiment b = new Batiment();
            b.setId("B1");
            b.find(conn, true);
            System.out.println(b.toString() );
            for (Mapping n : b.getFilles()) {
                System.out.println(n);
            }
            System.out.println("Impot : " + b.calculerImpot(conn, Date.valueOf("2026-12-09")));

            // System.out.println("--- getAllAvecFind ---");
            // for (Commune c : Commune.getAllAvecFind(conn)) {
            //     System.out.println(c);
            // }

            // System.out.println("--- inserer ---");
            // Quartier q = new Quartier();
            // q.setNom("Quartier Test");
            // q.setIdCommune("C4");
            // q.inserer(conn);
            // System.out.println("Insere : " + q.getId());

            // System.out.println("--- update ---");
            // q.setNom("Quartier Modifie");
            // q.update(conn);
            // Quartier lu = new Quartier();
            // lu.setId(q.getId());
            // lu.find(conn);
            // System.out.println("Apres update : " + lu.getNom());

            // System.out.println("--- remove ---");
            // lu.remove(conn);
            // System.out.println("Supprime : " + lu.getId());

            conn.rollback();
        } catch (ImpotException e) {
            e.afficher();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}