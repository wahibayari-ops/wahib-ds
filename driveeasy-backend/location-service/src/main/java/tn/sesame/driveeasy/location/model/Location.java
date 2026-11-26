package tn.sesame.driveeasy.location.model;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class Location {
  public enum Statut { RESERVEE, EN_COURS, TERMINEE, ANNULEE }
  private UUID id;
  private UUID clientId;
  private UUID vehiculeId;
  private LocalDate dateDebut;
  private LocalDate dateFinPrevue;
  private LocalDate dateRetourEffectif;
  private Integer kmDepart;
  private Integer kmRetour;
  private BigDecimal prixJournalierApplique;
  private BigDecimal montantTotal = BigDecimal.ZERO;
  private BigDecimal penalite = BigDecimal.ZERO;
  private Statut statut = Statut.RESERVEE;
  private LocalDateTime dateCreation = LocalDateTime.now();

  public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
  public UUID getClientId(){return clientId;} public void setClientId(UUID v){clientId=v;}
  public UUID getVehiculeId(){return vehiculeId;} public void setVehiculeId(UUID v){vehiculeId=v;}
  public LocalDate getDateDebut(){return dateDebut;} public void setDateDebut(LocalDate v){dateDebut=v;}
  public LocalDate getDateFinPrevue(){return dateFinPrevue;} public void setDateFinPrevue(LocalDate v){dateFinPrevue=v;}
  public LocalDate getDateRetourEffectif(){return dateRetourEffectif;} public void setDateRetourEffectif(LocalDate v){dateRetourEffectif=v;}
  public Integer getKmDepart(){return kmDepart;} public void setKmDepart(Integer v){kmDepart=v;}
  public Integer getKmRetour(){return kmRetour;} public void setKmRetour(Integer v){kmRetour=v;}
  public BigDecimal getPrixJournalierApplique(){return prixJournalierApplique;} public void setPrixJournalierApplique(BigDecimal v){prixJournalierApplique=v;}
  public BigDecimal getMontantTotal(){return montantTotal;} public void setMontantTotal(BigDecimal v){montantTotal=v;}
  public BigDecimal getPenalite(){return penalite;} public void setPenalite(BigDecimal v){penalite=v;}
  public Statut getStatut(){return statut;} public void setStatut(Statut v){statut=v;}
  public LocalDateTime getDateCreation(){return dateCreation;} public void setDateCreation(LocalDateTime v){dateCreation=v;}
}
