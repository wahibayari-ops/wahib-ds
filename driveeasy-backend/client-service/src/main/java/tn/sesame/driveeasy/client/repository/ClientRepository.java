package tn.sesame.driveeasy.client.repository;

import org.springframework.stereotype.Repository;
import tn.sesame.driveeasy.client.model.Client;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@Repository
public class ClientRepository {
    private final Map<UUID, Client> data = new ConcurrentHashMap<>();
    private final Set<UUID> activeLocations = ConcurrentHashMap.newKeySet();
    public Stream<Client> findAll() { return data.values().stream(); }
    public Optional<Client> findById(UUID id) { return Optional.ofNullable(data.get(id)); }
    public boolean existsCin(String v) { return data.values().stream().anyMatch(c -> c.getCin().equalsIgnoreCase(v)); }
    public boolean existsEmail(String v) { return data.values().stream().anyMatch(c -> c.getEmail().equalsIgnoreCase(v)); }
    public boolean existsPermis(String v) { return data.values().stream().anyMatch(c -> c.getNumeroPermis().equalsIgnoreCase(v)); }
    public Client save(Client c) { if(c.getId()==null)c.setId(UUID.randomUUID()); data.put(c.getId(),c); return c; }
    public void delete(UUID id) { data.remove(id); }
    public boolean isActive(UUID id) { return activeLocations.contains(id); }
    public void setActive(UUID id, boolean active) { if(active) activeLocations.add(id); else activeLocations.remove(id); }
    public void seed() {
        if(!data.isEmpty()) return;
        save(client("00000000-0000-4000-8000-000000000001", "12345678", "Ben Ali", "Amine",
                "amine@example.tn", "22111222", "P123456", 30, Client.CategorieClient.STANDARD));
        save(client("00000000-0000-4000-8000-000000000002", "12345679", "Trabelsi", "Yasmine",
                "yasmine@example.tn", "22111333", "P123457", 28, Client.CategorieClient.FIDELE));
        save(client("00000000-0000-4000-8000-000000000003", "12345680", "Gharbi", "Sami",
                "sami@example.tn", "22111444", "P123458", 35, Client.CategorieClient.STANDARD));
        save(client("00000000-0000-4000-8000-000000000004", "12345681", "Mansour", "Leila",
                "leila@example.tn", "22111555", "P123459", 31, Client.CategorieClient.VIP));
        activeLocations.add(UUID.fromString("00000000-0000-4000-8000-000000000002"));
    }

    private Client client(String id, String cin, String lastName, String firstName, String email,
                          String phone, String license, int age, Client.CategorieClient category) {
        Client client = new Client();
        client.setId(UUID.fromString(id));
        client.setCin(cin);
        client.setNom(lastName);
        client.setPrenom(firstName);
        client.setDateNaissance(LocalDate.now().minusYears(age));
        client.setEmail(email);
        client.setTelephone(phone);
        client.setAdresse("Tunis");
        client.setNumeroPermis(license);
        client.setDateExpirationPermis(LocalDate.now().plusYears(3));
        client.setCategorieClient(category);
        return client;
    }
}
