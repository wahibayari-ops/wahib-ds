package tn.sesame.driveeasy.client.model;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.UUID;

public class Client {
    public enum CategorieClient { STANDARD, FIDELE, VIP }
    private UUID id;
    @NotBlank private String cin;
    @NotBlank private String nom;
    @NotBlank private String prenom;
    @Past private LocalDate dateNaissance;
    @Email @NotBlank private String email;
    private String telephone;
    private String adresse;
    @NotBlank private String numeroPermis;
    private LocalDate dateExpirationPermis;
    private CategorieClient categorieClient = CategorieClient.STANDARD;
    private LocalDate dateInscription = LocalDate.now();

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public String getCin() { return cin; } public void setCin(String cin) { this.cin = cin; }
    public String getNom() { return nom; } public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; } public void setPrenom(String prenom) { this.prenom = prenom; }
    public LocalDate getDateNaissance() { return dateNaissance; } public void setDateNaissance(LocalDate v) { dateNaissance = v; }
    public String getEmail() { return email; } public void setEmail(String email) { this.email = email; }
    public String getTelephone() { return telephone; } public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getAdresse() { return adresse; } public void setAdresse(String adresse) { this.adresse = adresse; }
    public String getNumeroPermis() { return numeroPermis; } public void setNumeroPermis(String v) { numeroPermis = v; }
    public LocalDate getDateExpirationPermis() { return dateExpirationPermis; } public void setDateExpirationPermis(LocalDate v) { dateExpirationPermis = v; }
    public CategorieClient getCategorieClient() { return categorieClient; } public void setCategorieClient(CategorieClient v) { categorieClient = v; }
    public LocalDate getDateInscription() { return dateInscription; } public void setDateInscription(LocalDate v) { dateInscription = v; }
}
