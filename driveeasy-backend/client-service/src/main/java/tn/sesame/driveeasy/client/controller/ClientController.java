package tn.sesame.driveeasy.client.controller;

import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import tn.sesame.driveeasy.client.model.Client;
import tn.sesame.driveeasy.client.repository.ClientRepository;

import java.time.LocalDate;
import java.time.Period;
import java.util.*;

@RestController
@RequestMapping("/clients")
public class ClientController {
    private final ClientRepository repository;
    public ClientController(ClientRepository repository) { this.repository=repository; repository.seed(); }

    @GetMapping
    public List<Client> search(@RequestParam(required=false) String nom,
                               @RequestParam(required=false) String cin,
                               @RequestParam(required=false) String email) {
        return repository.findAll()
          .filter(c -> nom==null || c.getNom().toLowerCase(Locale.ROOT).contains(nom.toLowerCase(Locale.ROOT)))
          .filter(c -> cin==null || c.getCin().equalsIgnoreCase(cin))
          .filter(c -> email==null || c.getEmail().equalsIgnoreCase(email))
          .sorted(Comparator.comparing(Client::getNom)).toList();
    }
    @GetMapping("/{id}") public Client get(@PathVariable UUID id) { return repository.findById(id).orElseThrow(() -> new NotFoundException("Client introuvable")); }

    @PostMapping
    public ResponseEntity<Client> create(@Valid @RequestBody Client c) {
        validateUnique(null,c);
        c.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(c));
    }
    @PutMapping("/{id}") public Client update(@PathVariable UUID id,@Valid @RequestBody Client c) {
        get(id); validateUnique(id,c); c.setId(id); return repository.save(c);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        get(id);
        if(repository.isActive(id)) throw new ConflictException("Impossible de supprimer un client avec une location active");
        repository.delete(id);
    }
    @GetMapping("/{id}/eligibilite")
    public Map<String,Object> eligibility(@PathVariable UUID id) {
        Client c=get(id);
        boolean ageOk=c.getDateNaissance()!=null && Period.between(c.getDateNaissance(),LocalDate.now()).getYears()>=21;
        boolean permisOk=c.getDateExpirationPermis()!=null && c.getDateExpirationPermis().isAfter(LocalDate.now());
        return Map.of("eligible",ageOk && permisOk,"ageOk",ageOk,"permisValide",permisOk);
    }
    @PatchMapping("/{id}/categorie")
    public Client category(@PathVariable UUID id,@RequestBody Map<String,Client.CategorieClient> body) {
        Client c=get(id);
        if(body.get("categorieClient")==null) throw new BadRequestException("categorieClient requise");
        c.setCategorieClient(body.get("categorieClient")); return repository.save(c);
    }
    @PatchMapping("/{id}/active")
    public ResponseEntity<Void> setActive(@PathVariable UUID id,@RequestParam boolean value) {
        get(id); repository.setActive(id,value); return ResponseEntity.noContent().build();
    }
    private void validateUnique(UUID id,Client c) {
        if(c.getDateNaissance()==null) throw new BadRequestException("dateNaissance requise");
        if(repository.existsCin(c.getCin()) && (id==null || !repository.findById(id).get().getCin().equalsIgnoreCase(c.getCin())))
            throw new ConflictException("CIN déjà utilisé");
        if(repository.existsEmail(c.getEmail()) && (id==null || !repository.findById(id).get().getEmail().equalsIgnoreCase(c.getEmail())))
            throw new ConflictException("Email déjà utilisé");
        if(repository.existsPermis(c.getNumeroPermis()) && (id==null || !repository.findById(id).get().getNumeroPermis().equalsIgnoreCase(c.getNumeroPermis())))
            throw new ConflictException("Numéro de permis déjà utilisé");
    }
}
