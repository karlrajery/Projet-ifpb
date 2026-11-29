<%@ page import="java.sql.* , java.sql.Date,  java.time.LocalDate, java.time.format.DateTimeParseException , main.java.batiment.* , main.java.connexion.Connexion"%>
<% 
    String action = request.getParameter('action');
    String debut = request.getParameter('debut');
    String fin = request.getParameter('fin');
    LocalDate ldd;
    LocalDate ldf;
    Date dateDebut ; 
    Date dateFin ; 
    Connection conn = null;
    PreparedStatement ps = null;
    String sqlCalculer = "insert into imposition(id_imposition,id_batiment,impot,debut,fin) values('IMP'||seq_imposition.nextval,?,?,?,?)";

    if(debut == null || debut.isEmpty()){
        out.print("Date debut obligatoire");
        return ;
    }

    try{
        ldd = LocalDate.parse(debut);
        if( fin == null || fin.isEmpty()){
            ldf = ldd.plusMonths(3);
        }
        else{
            ldf = LocalDate.parse(fin);
        }
    } 
    catch (DateException e){
        out.print("Date invalide");
        return;
    }    

    if(ldf.isBefore(ldd)){
        out.print("La date fin doit etre apres la date debut");
    }

    dateDebut = Date.valueOf(ldd);
    dateFin = Date.valueOf(ldf);

    try(conn = Connexion.getConnexion()){
        Batiment[] batiments = Bariment.getAllBatiments(conn);
        if("calculer".equals(action)){
            conn.setAutoCommit(false);
            try(ps = conn.repareStatement(sqlCalculer)){
                for(Batiment bat : batiments){
                    bat.setString(1,bat.getId());
                    bat.setDouble(2,bat.CalculerImpot());
                    bat.setString(3,dateDebut);
                    bat.setString(4,dateFin);
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            }
            catch(SQLException e){
                conn.rollback();
                throw e;
            }
        }    
    }
%>

<table class="table">
    <tr><th>Bâtiment</th><th>Impôt</th></tr>
    <% for (Batiment b : batiments) { %>
        <tr><td><%= b.getNom() %></td><td><%= b.calculerImpot() %></td></tr>
    <% } %>
</table>
<%
    }
%>