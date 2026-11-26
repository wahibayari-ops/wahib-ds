import { Component, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ApiService, Client, Rental, Statistics, Vehicle } from '../../api.service';

@Component({
  standalone: true,
  template: `
  <section class="dashboard-heading">
    <div><p class="eyebrow">ESPACE AGENT</p><h1>Tableau de bord</h1>
      <p>Vue d’ensemble de votre activité DriveEasy.</p></div>
  </section>
  @if (error()) { <p class="notice error" role="alert">{{ error() }}</p> }
  @if (loading()) { <p role="status">Chargement des données…</p> }
  @if (stats()) {
    <section class="cards dashboard-stats">
      <article><span>Véhicules au parc</span><strong>{{ vehicles().length }}</strong><small>{{ availableVehicles() }} disponibles</small></article>
      <article><span>Clients enregistrés</span><strong>{{ clients().length }}</strong><small>Profils actifs dans le portefeuille</small></article>
      <article><span>Locations en cours</span><strong>{{ stats()!.locationsEnCours }}</strong><small>{{ rentals().length }} réservations au total</small></article>
      <article><span>Chiffre d'affaires</span><strong>{{ stats()!.chiffreAffaires | number:'1.0-2' }} TND</strong><small>Locations terminées</small></article>
    </section>
    <section class="dashboard-section">
      <div class="section-heading"><div><p class="eyebrow">SUIVI DU PARC</p><h2>Occupation</h2></div>
        <strong>{{ stats()!.tauxOccupation * 100 | number:'1.0-0' }}%</strong></div>
      <div class="occupancy-track"><span [style.width.%]="stats()!.tauxOccupation * 100"></span></div>
    </section>
    <section class="dashboard-section">
      <div class="section-heading"><div><p class="eyebrow">ACTIVITÉ RÉCENTE</p><h2>Dernières locations</h2></div>
        <a routerLink="/locations">Voir tout →</a></div>
      <div class="table-wrap"><table><thead><tr><th>Client</th><th>Véhicule</th><th>Période</th><th>Statut</th><th>Montant</th></tr></thead>
      <tbody>
        @for (rental of rentals(); track rental.id) {
          <tr><td>{{ clientName(rental.clientId) }}</td><td>{{ vehicleName(rental.vehiculeId) }}</td>
          <td>{{ rental.dateDebut }} — {{ rental.dateFinPrevue }}</td><td><span class="badge">{{ rental.statut }}</span></td>
          <td>{{ rental.montantTotal | number:'1.0-2' }} TND</td></tr>
        } @empty { <tr><td colspan="5">Aucune location enregistrée.</td></tr> }
      </tbody></table></div>
    </section>
    <nav class="management-links" aria-label="Gestion">
      <a routerLink="/vehicules">Gérer les véhicules <span>→</span></a>
      <a routerLink="/clients">Gérer les clients <span>→</span></a>
      <a routerLink="/locations">Gérer les locations <span>→</span></a>
    </nav>
  }
  `,
  imports: [DecimalPipe, RouterLink]
})
export class Dashboard {
  private api = inject(ApiService);
  stats = signal<Statistics | null>(null);
  vehicles = signal<Vehicle[]>([]);
  clients = signal<Client[]>([]);
  rentals = signal<Rental[]>([]);
  loading = signal(true);
  error = signal('');

  constructor() {
    forkJoin({
      stats: this.api.statistics(),
      vehicles: this.api.vehicles(),
      clients: this.api.clients(),
      rentals: this.api.locations()
    }).subscribe({
      next: data => {
        this.stats.set(data.stats);
        this.vehicles.set(data.vehicles);
        this.clients.set(data.clients);
        this.rentals.set(data.rentals.content);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Impossible de charger le tableau de bord. Vérifiez que les services DriveEasy sont démarrés.');
        this.loading.set(false);
      }
    });
  }

  availableVehicles() {
    return this.vehicles().filter(vehicle => vehicle.statut === 'DISPONIBLE').length;
  }

  clientName(id: string) {
    const client = this.clients().find(item => item.id === id);
    return client ? `${client.prenom} ${client.nom}` : 'Client inconnu';
  }

  vehicleName(id: string) {
    const vehicle = this.vehicles().find(item => item.id === id);
    return vehicle ? `${vehicle.marque} ${vehicle.modele}` : 'Véhicule inconnu';
  }
}
