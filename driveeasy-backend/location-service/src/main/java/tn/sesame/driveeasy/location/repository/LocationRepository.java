package tn.sesame.driveeasy.location.repository;
import org.springframework.stereotype.Repository;
import tn.sesame.driveeasy.location.model.Location;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@Repository
public class LocationRepository {
  private final Map<UUID,Location> data=new ConcurrentHashMap<>();
  public Stream<Location> findAll(){return data.values().stream();}
  public Optional<Location> findById(UUID id){return Optional.ofNullable(data.get(id));}
  public Location save(Location l){if(l.getId()==null)l.setId(UUID.randomUUID());data.put(l.getId(),l);return l;}
  public void delete(UUID id){data.remove(id);}
  public void seed(){
    if(!data.isEmpty())return;
    LocalDate today=LocalDate.now();
    save(location("00000000-0000-4000-8000-000000000101",
      "00000000-0000-4000-8000-000000000001","00000000-0000-4000-8000-000000000001",
      today.minusDays(14),today.minusDays(11),today.minusDays(11),18320,300,"TERMINEE",today.minusDays(14)));
    save(location("00000000-0000-4000-8000-000000000102",
      "00000000-0000-4000-8000-000000000002","00000000-0000-4000-8000-000000000002",
      today.minusDays(1),today.plusDays(2),null,null,580,"EN_COURS",today.minusDays(2)));
    save(location("00000000-0000-4000-8000-000000000103",
      "00000000-0000-4000-8000-000000000003","00000000-0000-4000-8000-000000000003",
      today.plusDays(3),today.plusDays(6),null,null,360,"RESERVEE",today.minusDays(1)));
  }
  private Location location(String id,String clientId,String vehicleId,LocalDate start,LocalDate end,
      LocalDate returned,Integer returnMileage,int total,String status,LocalDate created){
    Location location=new Location();
    location.setId(UUID.fromString(id));
    location.setClientId(UUID.fromString(clientId));
    location.setVehiculeId(UUID.fromString(vehicleId));
    location.setDateDebut(start);
    location.setDateFinPrevue(end);
    location.setDateRetourEffectif(returned);
    if(returnMileage!=null)location.setKmDepart(returnMileage-320);
    else if(status.equals("EN_COURS"))location.setKmDepart(9000);
    location.setKmRetour(returnMileage);
    location.setPrixJournalierApplique(vehicleId.endsWith("0001")
      ?new java.math.BigDecimal("75"):vehicleId.endsWith("0002")
      ?new java.math.BigDecimal("145"):new java.math.BigDecimal("90"));
    location.setMontantTotal(java.math.BigDecimal.valueOf(total));
    location.setStatut(Location.Statut.valueOf(status));
    location.setDateCreation(created.atStartOfDay());
    return location;
  }
  public boolean overlaps(UUID vehicleId,LocalDate start,LocalDate end){
    return overlaps(vehicleId,start,end,null);
  }
  public boolean overlaps(UUID vehicleId,LocalDate start,LocalDate end,UUID excludedLocationId){
    return data.values().stream().filter(l->l.getVehiculeId().equals(vehicleId))
      .filter(l->excludedLocationId==null||!l.getId().equals(excludedLocationId))
      .filter(l->l.getStatut()!=Location.Statut.ANNULEE && l.getStatut()!=Location.Statut.TERMINEE)
      .anyMatch(l->!end.isBefore(l.getDateDebut())&&!start.isAfter(l.getDateFinPrevue()));
  }
}
