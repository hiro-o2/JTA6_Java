package personnages;

public class Animal_Sauvage {
    public String espece;
    public int points_de_vite;
    public int degats;
    public Animal_Sauvage(String espece, int points_de_vite, int degats){
        this.espece = espece;
        this.points_de_vite = points_de_vite;
        this.degats = degats;   
    }

    public String getEspece() {
        return espece;
    }

    public void setEspece(String espece) {
        this.espece = espece;
    }

    public int getPoints_de_vite() {
        return points_de_vite;
    }

    public void setPoints_de_vite(int points_de_vite) {
        this.points_de_vite = points_de_vite;
    }

    public int getDegats() {
        return degats;
    }

    public void setDegats(int degats) {
        this.degats = degats;
    }

    public void attaquer(Personnages cible) {
        cible.points_de_vie -= this.degats;
    }

    public void subirDegat(int degats) {
        this.points_de_vite -= degats;
    }
    @Override 
    public String toString() {
        return "Espece: " + espece + ", Points de vie: " + points_de_vite + ", Degats: " + degats;
    }




}