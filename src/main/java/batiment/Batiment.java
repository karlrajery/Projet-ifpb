package main.java.batiment;

public class Batiment {
    private double longitude;
    private double latitude;
    private Niveau[] niveau;


    public double getLongitude() {
        return longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    public Niveau[] getNiveau() {
        return niveau;
    }
    
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public void setNiveau(Niveau[] niveau) {
        this.niveau = niveau;
    }
}
