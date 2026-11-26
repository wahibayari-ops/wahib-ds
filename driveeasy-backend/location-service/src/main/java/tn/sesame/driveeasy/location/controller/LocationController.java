package tn.sesame.driveeasy.location.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.*;
import tn.sesame.driveeasy.location.model.*;
import tn.sesame.driveeasy.location.repository.LocationRepository;

import java.math.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/locations")
public class LocationController {
  private final LocationRepository repository;
  private final RestTemplate rest;

  public LocationController(LocationRepository repository,RestTemplate rest){this.repository=repository;this.rest=rest;repository.seed();}

  @GetMapping
  public Map<String,Object> list(@RequestParam(required=false) Location.Statut statut,
      @RequestParam(required=false) UUID client,@RequestParam(required=false) UUID vehicule,
      @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate dateDebut,
      @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate dateFin,
      @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){
    List<Location> items=repository.findAll()
      .filter(l->statut==null||l.getStatut()==statut)
      .filter(l->client==null||l.getClientId().equals(client))
      .filter(l->vehicule==null||l.getVehiculeId().equals(vehicule))
      .filter(l->dateDebut==null||!l.getDateDebut().isBefore(dateDebut))
      .filter(l->dateFin==null||!l.getDateFinPrevue().isAfter(dateFin))
      .sorted(Comparator.comparing(Location::getDateCreation).reversed()).toList();
    int from=Math.min(page*Math.max(size,1),items.size()),to=Math.min(from+Math.max(size,1),items.size());
    return Map.of("content",items.subList(from,to),"page",page,"size",size,"totalElements",items.size());
  }

  @GetMapping("/{id}")
  public Map<String,Object> detail(@PathVariable UUID id){
    Location l=get(id);
    Map<String,Object> result=new LinkedHashMap<>();
    result.put("location",l);
    result.put("client",safeGet("lb://client-service/clients/"+l.getClientId()));
    result.put("vehicule",safeGet("lb://vehicule-service/vehicules/"+l.getVehiculeId()));
    return result;
  }

  @PostMapping
  public ResponseEntity<Location> create(@Valid @RequestBody CreateLocationRequest r){
    validatePeriod(r.getDateDebut(),r.getDateFinPrevue());
    Map eligibility=getObject("lb://client-service/clients/"+r.getClientId()+"/eligibilite",Map.class);
    if(!Boolean.TRUE.equals(eligibility.get("eligible"))) throw new ConflictException("Client non éligible");
    Map vehicle=getObject("lb://vehicule-service/vehicules/"+r.getVehiculeId(),Map.class);
    if(!"DISPONIBLE".equals(String.valueOf(vehicle.get("statut")))) throw new ConflictException("Véhicule indisponible");
    if(repository.overlaps(r.getVehiculeId(),r.getDateDebut(),r.getDateFinPrevue()))
      throw new ConflictException("Véhicule déjà réservé sur cette période");
    Map client=getObject("lb://client-service/clients/"+r.getClientId(),Map.class);
    BigDecimal price=calculate(r.getDateDebut(),r.getDateFinPrevue(),new BigDecimal(String.valueOf(vehicle.get("prixJournalier"))),String.valueOf(client.get("categorieClient")));
    Location l=new Location();
    l.setClientId(r.getClientId());l.setVehiculeId(r.getVehiculeId());
    l.setDateDebut(r.getDateDebut());l.setDateFinPrevue(r.getDateFinPrevue());
    l.setPrixJournalierApplique(new BigDecimal(String.valueOf(vehicle.get("prixJournalier"))));
    l.setMontantTotal(price);
    try { repository.save(l); return ResponseEntity.status(HttpStatus.CREATED).body(l); }
    catch(RuntimeException ex){ throw new InternalException("Erreur lors de la création de la réservation"); }
  }

  @PutMapping("/{id}")
  public Location update(@PathVariable UUID id,@Valid @RequestBody CreateLocationRequest r){
    Location l=get(id);
    if(l.getStatut()!=Location.Statut.RESERVEE)throw new ConflictException("Seule une réservation peut être modifiée");
    validatePeriod(r.getDateDebut(),r.getDateFinPrevue());
    Map eligibility=getObject("lb://client-service/clients/"+r.getClientId()+"/eligibilite",Map.class);
    if(!Boolean.TRUE.equals(eligibility.get("eligible")))throw new ConflictException("Client non éligible");
    Map vehicle=getObject("lb://vehicule-service/vehicules/"+r.getVehiculeId(),Map.class);
    if(!"DISPONIBLE".equals(String.valueOf(vehicle.get("statut"))))throw new ConflictException("Véhicule indisponible");
    if(repository.overlaps(r.getVehiculeId(),r.getDateDebut(),r.getDateFinPrevue(),id))
      throw new ConflictException("Véhicule déjà réservé sur cette période");
    Map client=getObject("lb://client-service/clients/"+r.getClientId(),Map.class);
    BigDecimal dailyPrice=new BigDecimal(String.valueOf(vehicle.get("prixJournalier")));
    l.setClientId(r.getClientId());
    l.setVehiculeId(r.getVehiculeId());
    l.setDateDebut(r.getDateDebut());
    l.setDateFinPrevue(r.getDateFinPrevue());
    l.setPrixJournalierApplique(dailyPrice);
    l.setMontantTotal(calculate(r.getDateDebut(),r.getDateFinPrevue(),dailyPrice,String.valueOf(client.get("categorieClient"))));
    return repository.save(l);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable UUID id){
    Location l=get(id);
    if(l.getStatut()!=Location.Statut.RESERVEE)throw new ConflictException("Seule une réservation peut être supprimée");
    repository.delete(id);
  }

  @PostMapping("/simulation")
  public Map<String,Object> simulation(@Valid @RequestBody CreateLocationRequest r){
    validatePeriod(r.getDateDebut(),r.getDateFinPrevue());
    Map eligibility=getObject("lb://client-service/clients/"+r.getClientId()+"/eligibilite",Map.class);
    if(!Boolean.TRUE.equals(eligibility.get("eligible"))) throw new ConflictException("Client non éligible");
    Map vehicle=getObject("lb://vehicule-service/vehicules/"+r.getVehiculeId(),Map.class);
    Map client=getObject("lb://client-service/clients/"+r.getClientId(),Map.class);
    BigDecimal price=calculate(r.getDateDebut(),r.getDateFinPrevue(),new BigDecimal(String.valueOf(vehicle.get("prixJournalier"))),String.valueOf(client.get("categorieClient")));
    return Map.of("montantEstime",price,"jours",days(r.getDateDebut(),r.getDateFinPrevue()),"prixJournalier",vehicle.get("prixJournalier"));
  }

  @PatchMapping("/{id}/depart")
  public Location departure(@PathVariable UUID id,@RequestBody(required=false) Map<String,Integer> body){
    Location l=get(id); if(l.getStatut()!=Location.Statut.RESERVEE) throw new ConflictException("Le départ n'est disponible que pour une réservation");
    if(body!=null&&body.get("kmDepart")!=null)l.setKmDepart(body.get("kmDepart"));
    try{
      patchStatus(l.getVehiculeId(),"LOUE");
      patch("lb://client-service/clients/"+l.getClientId()+"/active?value=true");
      l.setStatut(Location.Statut.EN_COURS);return repository.save(l);
    }catch(RuntimeException ex){
      l.setStatut(Location.Statut.RESERVEE);repository.save(l);patchStatus(l.getVehiculeId(),"DISPONIBLE");
      throw new InternalException("Échec du démarrage: compensation effectuée");
    }
  }

  @PatchMapping("/{id}/retour")
  public Location returnVehicle(@PathVariable UUID id,@RequestBody Map<String,Object> body){
    Location l=get(id);if(l.getStatut()!=Location.Statut.EN_COURS)throw new ConflictException("Le véhicule n'est pas en cours de location");
    Integer kmRetour=body.get("kmRetour")==null?null:Integer.valueOf(String.valueOf(body.get("kmRetour")));
    if(kmRetour==null||(l.getKmDepart()!=null&&kmRetour<l.getKmDepart()))throw new BadRequestException("Kilométrage de retour invalide");
    l.setKmRetour(kmRetour);l.setDateRetourEffectif(LocalDate.now());
    long late=Math.max(0,ChronoUnit.DAYS.between(l.getDateFinPrevue(),l.getDateRetourEffectif()));
    BigDecimal penalty=l.getPrixJournalierApplique().multiply(new BigDecimal("1.5")).multiply(BigDecimal.valueOf(late)).setScale(2,RoundingMode.HALF_UP);
    l.setPenalite(penalty);l.setMontantTotal(l.getMontantTotal().add(penalty));l.setStatut(Location.Statut.TERMINEE);
    try{
      patchStatus(l.getVehiculeId(),"DISPONIBLE");
      patch("lb://client-service/clients/"+l.getClientId()+"/active?value=false");
      repository.save(l);updateCategory(l.getClientId());return l;
    }catch(RuntimeException ex){
      l.setStatut(Location.Statut.EN_COURS);l.setDateRetourEffectif(null);l.setPenalite(BigDecimal.ZERO);
      repository.save(l);throw new InternalException("Échec du retour: la location reste en cours");
    }
  }

  @PatchMapping("/{id}/annulation")
  public Location cancel(@PathVariable UUID id){
    Location l=get(id);if(l.getStatut()!=Location.Statut.RESERVEE)throw new ConflictException("Seule une réservation peut être annulée");
    l.setStatut(Location.Statut.ANNULEE);return repository.save(l);
  }

  @GetMapping("/statistiques")
  public Map<String,Object> statistics(){
    List<Location> all=repository.findAll().toList();
    BigDecimal ca=all.stream().filter(l->l.getStatut()==Location.Statut.TERMINEE)
      .map(Location::getMontantTotal).reduce(BigDecimal.ZERO,BigDecimal::add);
    long active=all.stream().filter(l->l.getStatut()==Location.Statut.EN_COURS).count();
    Set<UUID> vehicles=all.stream().map(Location::getVehiculeId).collect(Collectors.toSet());
    double occupation=vehicles.isEmpty()?0:(double)all.stream().filter(l->l.getStatut()==Location.Statut.EN_COURS).count()/vehicles.size();
    Map<UUID,Long> top=all.stream().collect(Collectors.groupingBy(Location::getVehiculeId,Collectors.counting()));
    return Map.of("chiffreAffaires",ca,"locationsEnCours",active,"tauxOccupation",occupation,"topVehicules",top);
  }

  private Location get(UUID id){return repository.findById(id).orElseThrow(()->new NotFoundException("Location introuvable"));}
  private void validatePeriod(LocalDate start,LocalDate end){
    if(start==null||end==null||end.isBefore(start)||start.isBefore(LocalDate.now()))throw new BadRequestException("Période de location invalide");
  }
  private long days(LocalDate start,LocalDate end){return Math.max(1,ChronoUnit.DAYS.between(start,end)+1);}
  private BigDecimal calculate(LocalDate start,LocalDate end,BigDecimal daily,String category){
    BigDecimal coefficient=category.toUpperCase(Locale.ROOT).contains("VIP")?new BigDecimal("0.90"):category.toUpperCase(Locale.ROOT).contains("FIDELE")?new BigDecimal("0.95"):BigDecimal.ONE;
    return daily.multiply(BigDecimal.valueOf(days(start,end))).multiply(coefficient).setScale(2,RoundingMode.HALF_UP);
  }
  private Map getObject(String url,Class<? extends Map> type){
    try{return rest.getForObject(url,type);}catch(RestClientException ex){throw new InternalException("Service distant indisponible");}
  }
  private Object safeGet(String url){try{return rest.getForObject(url,Object.class);}catch(RestClientException ex){return null;}}
  private void patchStatus(UUID vehicleId,String status){
    rest.exchange("lb://vehicule-service/vehicules/"+vehicleId+"/statut",HttpMethod.PATCH,new HttpEntity<>(Map.of("statut",status)),Map.class);
  }
  private void patch(String url){rest.exchange(url,HttpMethod.PATCH,HttpEntity.EMPTY,Void.class);}
  private void updateCategory(UUID clientId){
    long count=repository.findAll().filter(l->l.getClientId().equals(clientId)&&l.getStatut()==Location.Statut.TERMINEE).count();
    String category=count>=15?"VIP":count>=5?"FIDELE":"STANDARD";
    rest.exchange(
      "lb://client-service/clients/"+clientId+"/categorie",
      HttpMethod.PATCH,
      new HttpEntity<>(Map.of("categorieClient",category)),
      Map.class);
  }
}
