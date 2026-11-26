package tn.sesame.driveeasy.vehicule.model;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

public class Vehicule {
    public enum Carburant { ESSENCE, DIESEL, ELECTRIQUE, HYBRIDE }
    public enum Boite { MANUELLE, AUTOMATIQUE }
    public enum Statut { DISPONIBLE, LOUE, MAINTENANCE }

    private UUID id;
    @NotBlank private String immatriculation;
    @NotBlank private String marque;
    @NotBlank private String modele;
    private int annee;
    private String couleur;
    private Carburant carburant;
    private Boite boite;
    @Min(1) private int nbPlaces;
    @Min(0) private int kilometrage;
    @DecimalMin(value = "0.01", inclusive = false) private BigDecimal prixJournalier;
    private Statut statut = Statut.DISPONIBLE;
    private String imageUrl;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }
    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }
    public int getAnnee() { return annee; }
    public void setAnnee(int annee) { this.annee = annee; }
    public String getCouleur() { return couleur; }
    public void setCouleur(String couleur) { this.couleur = couleur; }
    public Carburant getCarburant() { return carburant; }
    public void setCarburant(Carburant carburant) { this.carburant = carburant; }
    public Boite getBoite() { return boite; }
    public void setBoite(Boite boite) { this.boite = boite; }
    public int getNbPlaces() { return nbPlaces; }
    public void setNbPlaces(int nbPlaces) { this.nbPlaces = nbPlaces; }
    public int getKilometrage() { return kilometrage; }
    public void setKilometrage(int kilometrage) { this.kilometrage = kilometrage; }
    public BigDecimal getPrixJournalier() { return prixJournalier; }
    public void setPrixJournalier(BigDecimal prixJournalier) { this.prixJournalier = prixJournalier; }
    public Statut getStatut() { return statut; }
    public void setStatut(Statut statut) { this.statut = statut; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
