package tn.sesame.driveeasy.vehicule.repository;

import org.springframework.stereotype.Repository;
import tn.sesame.driveeasy.vehicule.model.Vehicule;

import java.time.Year;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@Repository
public class VehiculeRepository {
    private final Map<UUID, Vehicule> data = new ConcurrentHashMap<>();

    public Stream<Vehicule> findAll() { return data.values().stream(); }
    public Optional<Vehicule> findById(UUID id) { return Optional.ofNullable(data.get(id)); }
    public boolean existsByImmatriculation(String value) {
        return data.values().stream().anyMatch(v -> v.getImmatriculation().equalsIgnoreCase(value));
    }
    public Vehicule save(Vehicule vehicle) {
        if (vehicle.getId() == null) vehicle.setId(UUID.randomUUID());
        data.put(vehicle.getId(), vehicle);
        return vehicle;
    }
    public void delete(UUID id) { data.remove(id); }

    public void seed() {
        if (!data.isEmpty()) return;
        save(vehicle("00000000-0000-4000-8000-000000000001", "TN-1001", "Peugeot", "208",
                Year.now().getValue()-2, "Bleu", Vehicule.Carburant.ESSENCE, Vehicule.Boite.MANUELLE,
                18000, "75", Vehicule.Statut.DISPONIBLE));
        save(vehicle("00000000-0000-4000-8000-000000000002", "TN-1002", "Hyundai", "Tucson",
                Year.now().getValue()-1, "Noir", Vehicule.Carburant.DIESEL, Vehicule.Boite.AUTOMATIQUE,
                9000, "145", Vehicule.Statut.LOUE));
        save(vehicle("00000000-0000-4000-8000-000000000003", "TN-1003", "Kia", "Rio",
                Year.now().getValue()-3, "Blanc", Vehicule.Carburant.ESSENCE, Vehicule.Boite.MANUELLE,
                32000, "90", Vehicule.Statut.DISPONIBLE));
        save(vehicle("00000000-0000-4000-8000-000000000004", "TN-1004", "Fiat", "Tipo",
                Year.now().getValue()-2, "Gris", Vehicule.Carburant.DIESEL, Vehicule.Boite.MANUELLE,
                24500, "110", Vehicule.Statut.DISPONIBLE));
        save(vehicle("00000000-0000-4000-8000-000000000005", "TN-1005", "Mercedes", "Classe C",
                Year.now().getValue()-1, "Argent", Vehicule.Carburant.HYBRIDE, Vehicule.Boite.AUTOMATIQUE,
                12000, "220", Vehicule.Statut.DISPONIBLE));
    }

    private Vehicule vehicle(String id, String registration, String brand, String model, int year,
                             String color, Vehicule.Carburant fuel, Vehicule.Boite gearbox,
                             int mileage, String dailyPrice, Vehicule.Statut status) {
        Vehicule vehicle = new Vehicule();
        vehicle.setId(UUID.fromString(id));
        vehicle.setImmatriculation(registration);
        vehicle.setMarque(brand);
        vehicle.setModele(model);
        vehicle.setAnnee(year);
        vehicle.setCouleur(color);
        vehicle.setCarburant(fuel);
        vehicle.setBoite(gearbox);
        vehicle.setNbPlaces(5);
        vehicle.setKilometrage(mileage);
        vehicle.setPrixJournalier(new java.math.BigDecimal(dailyPrice));
        vehicle.setStatut(status);
        return vehicle;
    }
}
