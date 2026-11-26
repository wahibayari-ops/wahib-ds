package tn.sesame.driveeasy.location.model;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;
public class CreateLocationRequest {
  @NotNull private UUID clientId;
  @NotNull private UUID vehiculeId;
  @NotNull private LocalDate dateDebut;
  @NotNull private LocalDate dateFinPrevue;
  public UUID getClientId(){return clientId;} public void setClientId(UUID v){clientId=v;}
  public UUID getVehiculeId(){return vehiculeId;} public void setVehiculeId(UUID v){vehiculeId=v;}
  public LocalDate getDateDebut(){return dateDebut;} public void setDateDebut(LocalDate v){dateDebut=v;}
  public LocalDate getDateFinPrevue(){return dateFinPrevue;} public void setDateFinPrevue(LocalDate v){dateFinPrevue=v;}
}
