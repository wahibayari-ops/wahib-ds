import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, Vehicle, VehicleInput } from '../../api.service';
import { apiErrorMessage } from '../../api.service';

@Component({
  standalone: true,
  imports: [FormsModule],
  template: `
  <section class="page-heading">
    <div><p class="eyebrow">FLOTTE DRIVEeasy</p><h1>Catalogue des véhicules</h1>
      <p>{{ vehicles().length }} véhicules dans le parc.</p></div>
    <button class="button primary" type="button" (click)="openNew()">Ajouter un véhicule</button>
  </section>

  @if (error()) { <p class="notice error" role="alert">{{ error() }}</p> }
  @if (success()) { <p class="notice success" role="status">{{ success() }}</p> }
  @if (loading()) { <p class="page-message" role="status">Chargement des véhicules…</p> }

  @if (formOpen()) {
    <section class="form-panel" aria-labelledby="vehicle-form-title">
      <div class="form-panel-heading">
        <div><p class="eyebrow">GESTION DE LA FLOTTE</p>
          <h2 id="vehicle-form-title">{{ editingId() ? 'Modifier le véhicule' : 'Ajouter un véhicule' }}</h2></div>
        <button class="button secondary" type="button" (click)="closeForm()">Fermer</button>
      </div>
      <form class="data-form" (ngSubmit)="save()" #vehicleForm="ngForm">
        <label>Immatriculation<input name="immatriculation" [(ngModel)]="form.immatriculation" required maxlength="30"></label>
        <label>Marque<input name="marque" [(ngModel)]="form.marque" required maxlength="80"></label>
        <label>Modèle<input name="modele" [(ngModel)]="form.modele" required maxlength="80"></label>
        <label>Année<input name="annee" type="number" [(ngModel)]="form.annee" required min="1900" [max]="currentYear"></label>
        <label>Couleur<input name="couleur" [(ngModel)]="form.couleur" maxlength="40"></label>
        <label>Carburant
          <select name="carburant" [(ngModel)]="form.carburant" required>
            <option value="ESSENCE">Essence</option><option value="DIESEL">Diesel</option>
            <option value="ELECTRIQUE">Électrique</option><option value="HYBRIDE">Hybride</option>
          </select>
        </label>
        <label>Boîte de vitesse
          <select name="boite" [(ngModel)]="form.boite" required>
            <option value="MANUELLE">Manuelle</option><option value="AUTOMATIQUE">Automatique</option>
          </select>
        </label>
        <label>Nombre de places<input name="nbPlaces" type="number" [(ngModel)]="form.nbPlaces" required min="1"></label>
        <label>Kilométrage<input name="kilometrage" type="number" [(ngModel)]="form.kilometrage" required min="0"></label>
        <label>Prix journalier (TND)<input name="prixJournalier" type="number" [(ngModel)]="form.prixJournalier" required min="0.01" step="0.01"></label>
        <label>Statut
          <select name="statut" [(ngModel)]="form.statut" required>
            <option value="DISPONIBLE">Disponible</option><option value="LOUE">Loué</option><option value="MAINTENANCE">Maintenance</option>
          </select>
        </label>
        <label class="form-wide">URL de l’image<input name="imageUrl" type="url" [(ngModel)]="form.imageUrl" placeholder="https://…"></label>
        <div class="form-actions form-wide">
          <button class="button secondary" type="button" (click)="closeForm()">Annuler</button>
          <button class="button primary" type="submit" [disabled]="vehicleForm.invalid || saving()">
            {{ saving() ? 'Enregistrement…' : editingId() ? 'Enregistrer les modifications' : 'Créer le véhicule' }}
          </button>
        </div>
      </form>
    </section>
  }

  <section class="grid">
    @for (v of vehicles(); track v.id) {
      <article class="vehicle-card">
        <div class="vehicle-icon" aria-hidden="true">🚗</div>
        <h2>{{ v.marque }} {{ v.modele }}</h2>
        <p>{{ v.immatriculation }} · {{ v.annee }} · {{ v.couleur }}</p>
        <p>{{ v.carburant }} · {{ v.boite }} · {{ v.nbPlaces }} places</p>
        <span class="badge" [class.status-busy]="v.statut !== 'DISPONIBLE'">{{ v.statut }}</span>
        <strong>{{ v.prixJournalier }} TND / jour</strong>
        <div class="card-actions">
          <button class="button secondary" type="button" (click)="openEdit(v)">Modifier</button>
          <button class="button danger" type="button" (click)="remove(v)">Supprimer</button>
        </div>
      </article>
    } @empty { @if (!loading() && !error()) { <p class="page-message">Aucun véhicule enregistré.</p> } }
  </section>`
})
export class Vehicles {
  private api = inject(ApiService);
  vehicles = signal<Vehicle[]>([]);
  loading = signal(true);
  saving = signal(false);
  error = signal('');
  success = signal('');
  formOpen = signal(false);
  editingId = signal<string | null>(null);
  currentYear = new Date().getFullYear();
  form: VehicleInput = this.emptyForm();

  constructor() {
    this.loadVehicles();
  }

  openNew() {
    this.form = this.emptyForm();
    this.editingId.set(null);
    this.formOpen.set(true);
    this.error.set('');
    this.success.set('');
  }

  openEdit(vehicle: Vehicle) {
    this.form = { ...vehicle };
    this.editingId.set(vehicle.id);
    this.formOpen.set(true);
    this.error.set('');
    this.success.set('');
  }

  closeForm() {
    this.formOpen.set(false);
    this.editingId.set(null);
  }

  save() {
    if (this.saving()) return;
    this.saving.set(true);
    this.error.set('');
    const id = this.editingId();
    const request = id
      ? this.api.updateVehicle(id, this.form)
      : this.api.createVehicle(this.form);

    request.subscribe({
      next: () => {
        this.success.set(id ? 'Véhicule modifié.' : 'Véhicule ajouté.');
        this.closeForm();
        this.saving.set(false);
        this.loadVehicles();
      },
      error: error => {
        this.error.set(apiErrorMessage(error, 'Impossible d’enregistrer le véhicule.'));
        this.saving.set(false);
      }
    });
  }

  remove(vehicle: Vehicle) {
    if (!window.confirm(`Supprimer le véhicule ${vehicle.marque} ${vehicle.modele} ?`)) return;
    this.error.set('');
    this.success.set('');
    this.api.deleteVehicle(vehicle.id).subscribe({
      next: () => {
        this.success.set('Véhicule supprimé.');
        this.loadVehicles();
      },
      error: error => this.error.set(apiErrorMessage(error, 'Impossible de supprimer ce véhicule.'))
    });
  }

  private loadVehicles() {
    this.loading.set(true);
    this.api.vehicles().subscribe({
      next: vehicles => {
        this.vehicles.set(vehicles);
        this.loading.set(false);
      },
      error: error => {
        this.error.set(apiErrorMessage(error, 'Impossible de charger le catalogue.'));
        this.loading.set(false);
      }
    });
  }

  private emptyForm(): VehicleInput {
    return {
      immatriculation: '',
      marque: '',
      modele: '',
      annee: this.currentYear,
      couleur: '',
      carburant: 'ESSENCE',
      boite: 'MANUELLE',
      nbPlaces: 5,
      kilometrage: 0,
      prixJournalier: 75,
      statut: 'DISPONIBLE',
      imageUrl: null
    };
  }
}
