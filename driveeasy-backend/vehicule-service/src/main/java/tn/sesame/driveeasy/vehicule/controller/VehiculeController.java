package tn.sesame.driveeasy.vehicule.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.sesame.driveeasy.vehicule.model.Vehicule;
import tn.sesame.driveeasy.vehicule.repository.VehiculeRepository;

import java.time.LocalDate;
import java.time.Year;
import java.util.*;

@RestController
@RequestMapping("/vehicules")
public class VehiculeController {
    private final VehiculeRepository repository;

    public VehiculeController(VehiculeRepository repository) {
        this.repository = repository;
        repository.seed();
    }

    @GetMapping
    public List<Vehicule> list(
            @RequestParam(required=false) String categorie,
            @RequestParam(required=false) Vehicule.Carburant carburant,
            @RequestParam(required=false) Vehicule.Statut statut,
            @RequestParam(required=false) java.math.BigDecimal prixMax) {
        return repository.findAll()
                .filter(v -> carburant == null || v.getCarburant() == carburant)
                .filter(v -> statut == null || v.getStatut() == statut)
                .filter(v -> prixMax == null || v.getPrixJournalier().compareTo(prixMax) <= 0)
                .filter(v -> categorie == null || v.getModele().toLowerCase(Locale.ROOT).contains(categorie.toLowerCase(Locale.ROOT)))
                .sorted(Comparator.comparing(Vehicule::getMarque)).toList();
    }

    @GetMapping("/{id}")
    public Vehicule get(@PathVariable UUID id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Vehicule introuvable"));
    }

    @PostMapping
    public ResponseEntity<Vehicule> create(@Valid @RequestBody Vehicule vehicle) {
        validate(vehicle);
        if (repository.existsByImmatriculation(vehicle.getImmatriculation()))
            throw new ConflictException("Immatriculation déjà utilisée");
        vehicle.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(vehicle));
    }

    @PutMapping("/{id}")
    public Vehicule update(@PathVariable UUID id, @Valid @RequestBody Vehicule vehicle) {
        Vehicule existing = get(id);
        validate(vehicle);
        if (!existing.getImmatriculation().equalsIgnoreCase(vehicle.getImmatriculation())
                && repository.existsByImmatriculation(vehicle.getImmatriculation()))
            throw new ConflictException("Immatriculation déjà utilisée");
        vehicle.setId(id);
        return repository.save(vehicle);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        Vehicule vehicle = get(id);
        if (vehicle.getStatut() == Vehicule.Statut.LOUE)
            throw new ConflictException("Impossible de supprimer un véhicule loué");
        repository.delete(id);
    }

    @PatchMapping("/{id}/statut")
    public Vehicule changeStatus(@PathVariable UUID id, @RequestBody Map<String, Vehicule.Statut> body) {
        Vehicule vehicle = get(id);
        Vehicule.Statut status = body.get("statut");
        if (status == null) throw new BadRequestException("Champ statut requis");
        vehicle.setStatut(status);
        return repository.save(vehicle);
    }

    @GetMapping("/disponibles")
    public List<Vehicule> available(
            @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        if (dateFin.isBefore(dateDebut)) throw new BadRequestException("dateFin doit être après dateDebut");
        return repository.findAll().filter(v -> v.getStatut() == Vehicule.Statut.DISPONIBLE).toList();
    }

    private void validate(Vehicule vehicle) {
        if (vehicle.getPrixJournalier() == null || vehicle.getPrixJournalier().signum() <= 0)
            throw new BadRequestException("Le prix journalier doit être strictement positif");
        if (vehicle.getAnnee() > Year.now().getValue())
            throw new BadRequestException("L'année du véhicule est invalide");
    }
}
