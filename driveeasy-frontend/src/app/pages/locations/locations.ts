import { Component, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { ApiService, Client, CreateRentalRequest, Rental, Vehicle, apiErrorMessage } from '../../api.service';

type RentalAction = 'depart' | 'retour';

@Component({
  standalone: true,
  imports: [DecimalPipe, FormsModule],
  template: `
  <section class="page-heading">
    <div><p class="eyebrow">RÉSERVATIONS</p><h1>Locations</h1>
      <p>{{ locations().length }} locations enregistrées.</p></div>
    <button class="button primary" type="button" (click)="openCreate()">Nouvelle location</button>
  </section>

  @if (error()) { <p class="notice error" role="alert">{{ error() }}</p> }
  @if (success()) { <p class="notice success" role="status">{{ success() }}</p> }
  @if (loading()) { <p class="page-message" role="status">Chargement des locations…</p> }

  @if (createOpen()) {
    <section class="form-panel" aria-labelledby="rental-form-title">
      <div class="form-panel-heading">
        <div><p class="eyebrow">NOUVELLE RÉSERVATION</p>
          <h2 id="rental-form-title">{{ editingRentalId() ? 'Modifier la réservation' : 'Créer une location' }}</h2></div>
        <button class="button secondary" type="button" (click)="closePanels()">Fermer</button>
      </div>
      <form class="data-form" (ngSubmit)="saveReservation()" #rentalForm="ngForm">
        <label class="form-wide">Client
          <select name="clientId" [(ngModel)]="createForm.clientId" required>
            <option value="" disabled>Choisir un client</option>
            @for (client of clients(); track client.id) {
              <option [value]="client.id">{{ client.prenom }} {{ client.nom }} — {{ client.categorieClient }}</option>
            }
          </select>
        </label>
        <label class="form-wide">Véhicule disponible
          <select name="vehiculeId" [(ngModel)]="createForm.vehiculeId" required>
            <option value="" disabled>Choisir un véhicule</option>
            @for (vehicle of availableVehicles(); track vehicle.id) {
              <option [value]="vehicle.id">{{ vehicle.marque }} {{ vehicle.modele }} — {{ vehicle.prixJournalier }} TND/jour</option>
            }
          </select>
        </label>
        <label>Date de début<input name="dateDebut" type="date" [(ngModel)]="createForm.dateDebut" required [min]="today"></label>
        <label>Date de fin prévue<input name="dateFinPrevue" type="date" [(ngModel)]="createForm.dateFinPrevue" required [min]="createForm.dateDebut"></label>
        @if (availableVehicles().length === 0) { <p class="form-hint form-wide">Aucun véhicule n’est actuellement disponible.</p> }
        <div class="form-actions form-wide">
          <button class="button secondary" type="button" (click)="closePanels()">Annuler</button>
          <button class="button primary" type="submit" [disabled]="rentalForm.invalid || saving() || availableVehicles().length === 0">
            {{ saving() ? 'Enregistrement…' : editingRentalId() ? 'Enregistrer les modifications' : 'Créer la réservation' }}
          </button>
        </div>
      </form>
    </section>
  }

  @if (actionRental(); as rental) {
    <section class="form-panel compact-panel" aria-labelledby="rental-action-title">
      <div class="form-panel-heading">
        <div><p class="eyebrow">SUIVI DE LOCATION</p>
          <h2 id="rental-action-title">{{ actionMode() === 'depart' ? 'Enregistrer le départ' : 'Enregistrer le retour' }}</h2></div>
        <button class="button secondary" type="button" (click)="closePanels()">Fermer</button>
      </div>
      <form class="data-form" (ngSubmit)="submitAction()" #actionForm="ngForm">
        <p class="form-hint form-wide">{{ clientName(rental.clientId) }} · {{ vehicleName(rental.vehiculeId) }}</p>
        @if (actionMode() === 'depart') {
          <label class="form-wide">Kilométrage au départ (facultatif)
            <input name="kmDepart" type="number" [(ngModel)]="kmDepart" min="0">
          </label>
        } @else {
          <label class="form-wide">Kilométrage au retour
            <input name="kmRetour" type="number" [(ngModel)]="kmRetour" required min="0">
          </label>
        }
        <div class="form-actions form-wide">
          <button class="button secondary" type="button" (click)="closePanels()">Annuler</button>
          <button class="button primary" type="submit" [disabled]="actionForm.invalid || saving()">
            {{ saving() ? 'Enregistrement…' : actionMode() === 'depart' ? 'Confirmer le départ' : 'Confirmer le retour' }}
          </button>
        </div>
      </form>
    </section>
  }

  <div class="table-wrap">
    <table class="wide-table"><thead><tr><th>Client</th><th>Véhicule</th><th>Début</th><th>Fin prévue</th><th>Statut</th><th>Montant</th><th>Actions</th></tr></thead>
    <tbody>
      @for (rental of locations(); track rental.id) {
        <tr>
          <td>{{ clientName(rental.clientId) }}</td><td>{{ vehicleName(rental.vehiculeId) }}</td>
          <td>{{ rental.dateDebut }}</td><td>{{ rental.dateFinPrevue }}</td>
          <td><span class="badge" [class.status-busy]="rental.statut === 'EN_COURS'">{{ rental.statut }}</span></td>
          <td>{{ rental.montantTotal | number:'1.0-2' }} TND</td>
          <td><div class="table-actions">
            @if (rental.statut === 'RESERVEE') {
              <button class="button secondary small" type="button" (click)="openEdit(rental)">Modifier</button>
              <button class="button primary small" type="button" (click)="openAction('depart', rental)">Départ</button>
              <button class="button danger small" type="button" (click)="cancel(rental)">Annuler</button>
              <button class="button danger small" type="button" (click)="remove(rental)">Supprimer</button>
            } @else if (rental.statut === 'EN_COURS') {
              <button class="button primary small" type="button" (click)="openAction('retour', rental)">Retour</button>
            } @else { <span class="muted-text">—</span> }
          </div></td>
        </tr>
      } @empty { @if (!loading() && !error()) { <tr><td colspan="7">Aucune location enregistrée.</td></tr> } }
    </tbody></table>
  </div>`
})
export class Locations {
  private api = inject(ApiService);
  locations = signal<Rental[]>([]);
  clients = signal<Client[]>([]);
  vehicles = signal<Vehicle[]>([]);
  loading = signal(true);
  saving = signal(false);
  error = signal('');
  success = signal('');
  createOpen = signal(false);
  editingRentalId = signal<string | null>(null);
  actionRental = signal<Rental | null>(null);
  actionMode = signal<RentalAction | null>(null);
  today = this.toLocalDate(new Date());
  createForm: CreateRentalRequest = this.emptyRentalForm();
  kmDepart: number | null = null;
  kmRetour: number | null = null;

  constructor() {
    this.loadData();
  }

  availableVehicles() {
    return this.vehicles().filter(vehicle => vehicle.statut === 'DISPONIBLE');
  }

  openCreate() {
    this.createForm = this.emptyRentalForm();
    this.editingRentalId.set(null);
    this.createOpen.set(true);
    this.actionRental.set(null);
    this.error.set('');
    this.success.set('');
  }

  openEdit(rental: Rental) {
    this.createForm = {
      clientId: rental.clientId,
      vehiculeId: rental.vehiculeId,
      dateDebut: rental.dateDebut,
      dateFinPrevue: rental.dateFinPrevue
    };
    this.editingRentalId.set(rental.id);
    this.createOpen.set(true);
    this.actionRental.set(null);
    this.error.set('');
    this.success.set('');
  }

  openAction(mode: RentalAction, rental: Rental) {
    this.actionMode.set(mode);
    this.actionRental.set(rental);
    this.createOpen.set(false);
    this.kmDepart = null;
    this.kmRetour = null;
    this.error.set('');
    this.success.set('');
  }

  closePanels() {
    this.createOpen.set(false);
    this.editingRentalId.set(null);
    this.actionRental.set(null);
    this.actionMode.set(null);
  }

  saveReservation() {
    if (this.saving()) return;
    this.saving.set(true);
    this.error.set('');
    const id = this.editingRentalId();
    const request = id
      ? this.api.updateLocation(id, this.createForm)
      : this.api.createLocation(this.createForm);
    request.subscribe({
      next: () => {
        this.success.set(id ? 'Réservation modifiée.' : 'Réservation créée.');
        this.closePanels();
        this.saving.set(false);
        this.loadData();
      },
      error: error => {
        this.error.set(apiErrorMessage(error, 'Impossible de créer la réservation.'));
        this.saving.set(false);
      }
    });
  }

  remove(rental: Rental) {
    if (!window.confirm(`Supprimer définitivement la réservation de ${this.clientName(rental.clientId)} ?`)) return;
    this.error.set('');
    this.success.set('');
    this.api.deleteLocation(rental.id).subscribe({
      next: () => {
        this.success.set('Réservation supprimée.');
        this.loadData();
      },
      error: error => this.error.set(apiErrorMessage(error, 'Impossible de supprimer cette réservation.'))
    });
  }

  submitAction() {
    const rental = this.actionRental();
    const mode = this.actionMode();
    if (!rental || !mode || this.saving()) return;
    if (mode === 'retour' && this.kmRetour === null) return;

    this.saving.set(true);
    this.error.set('');
    const request = mode === 'depart'
      ? this.api.startLocation(rental.id, this.kmDepart)
      : this.api.returnLocation(rental.id, this.kmRetour!);

    request.subscribe({
      next: () => {
        this.success.set(mode === 'depart' ? 'Départ enregistré.' : 'Retour enregistré.');
        this.closePanels();
        this.saving.set(false);
        this.loadData();
      },
      error: error => {
        this.error.set(apiErrorMessage(error, 'Impossible de mettre à jour la location.'));
        this.saving.set(false);
      }
    });
  }

  cancel(rental: Rental) {
    if (!window.confirm(`Annuler la réservation de ${this.clientName(rental.clientId)} ?`)) return;
    this.error.set('');
    this.success.set('');
    this.api.cancelLocation(rental.id).subscribe({
      next: () => {
        this.success.set('Réservation annulée.');
        this.loadData();
      },
      error: error => this.error.set(apiErrorMessage(error, 'Impossible d’annuler cette réservation.'))
    });
  }

  clientName(id: string) {
    const client = this.clients().find(item => item.id === id);
    return client ? `${client.prenom} ${client.nom}` : 'Client inconnu';
  }

  vehicleName(id: string) {
    const vehicle = this.vehicles().find(item => item.id === id);
    return vehicle ? `${vehicle.marque} ${vehicle.modele}` : 'Véhicule inconnu';
  }

  private loadData() {
    this.loading.set(true);
    forkJoin({
      locations: this.api.locations(),
      clients: this.api.clients(),
      vehicles: this.api.vehicles()
    }).subscribe({
      next: data => {
        this.locations.set(data.locations.content);
        this.clients.set(data.clients);
        this.vehicles.set(data.vehicles);
        this.loading.set(false);
      },
      error: error => {
        this.error.set(apiErrorMessage(error, 'Impossible de charger les locations et leurs références.'));
        this.loading.set(false);
      }
    });
  }

  private emptyRentalForm(): CreateRentalRequest {
    return { clientId: '', vehiculeId: '', dateDebut: this.today, dateFinPrevue: this.today };
  }

  private toLocalDate(date: Date): string {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }
}
