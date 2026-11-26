import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, Client, ClientInput, apiErrorMessage } from '../../api.service';

@Component({
  standalone: true,
  imports: [FormsModule],
  template: `
  <section class="page-heading">
    <div><p class="eyebrow">RELATION CLIENT</p><h1>Clients</h1>
      <p>{{ clients().length }} profils enregistrés.</p></div>
    <button class="button primary" type="button" (click)="openNew()">Ajouter un client</button>
  </section>

  @if (error()) { <p class="notice error" role="alert">{{ error() }}</p> }
  @if (success()) { <p class="notice success" role="status">{{ success() }}</p> }
  @if (loading()) { <p class="page-message" role="status">Chargement des clients…</p> }

  @if (formOpen()) {
    <section class="form-panel" aria-labelledby="client-form-title">
      <div class="form-panel-heading">
        <div><p class="eyebrow">FICHE CLIENT</p>
          <h2 id="client-form-title">{{ editingId() ? 'Modifier le client' : 'Ajouter un client' }}</h2></div>
        <button class="button secondary" type="button" (click)="closeForm()">Fermer</button>
      </div>
      <form class="data-form" (ngSubmit)="save()" #clientForm="ngForm">
        <label>Prénom<input name="prenom" [(ngModel)]="form.prenom" required maxlength="80"></label>
        <label>Nom<input name="nom" [(ngModel)]="form.nom" required maxlength="80"></label>
        <label>CIN<input name="cin" [(ngModel)]="form.cin" required maxlength="30"></label>
        <label>Email<input name="email" type="email" [(ngModel)]="form.email" required maxlength="150"></label>
        <label>Téléphone<input name="telephone" type="tel" [(ngModel)]="form.telephone" maxlength="30"></label>
        <label>Adresse<input name="adresse" [(ngModel)]="form.adresse" maxlength="200"></label>
        <label>Date de naissance<input name="dateNaissance" type="date" [(ngModel)]="form.dateNaissance" required [max]="today"></label>
        <label>Numéro de permis<input name="numeroPermis" [(ngModel)]="form.numeroPermis" required maxlength="50"></label>
        <label>Date d’expiration du permis<input name="dateExpirationPermis" type="date" [(ngModel)]="form.dateExpirationPermis" required></label>
        <label>Catégorie
          <select name="categorieClient" [(ngModel)]="form.categorieClient" required>
            <option value="STANDARD">Standard</option><option value="FIDELE">Fidèle</option><option value="VIP">VIP</option>
          </select>
        </label>
        <div class="form-actions form-wide">
          <button class="button secondary" type="button" (click)="closeForm()">Annuler</button>
          <button class="button primary" type="submit" [disabled]="clientForm.invalid || saving()">
            {{ saving() ? 'Enregistrement…' : editingId() ? 'Enregistrer les modifications' : 'Créer le client' }}
          </button>
        </div>
      </form>
    </section>
  }

  <div class="table-wrap">
    <table><thead><tr><th>Nom</th><th>CIN</th><th>Email</th><th>Téléphone</th><th>Catégorie</th><th>Actions</th></tr></thead>
    <tbody>
      @for (client of clients(); track client.id) {
        <tr>
          <td>{{ client.prenom }} {{ client.nom }}</td><td>{{ client.cin }}</td><td>{{ client.email }}</td>
          <td>{{ client.telephone || '—' }}</td><td><span class="badge">{{ client.categorieClient }}</span></td>
          <td><div class="table-actions">
            <button class="button secondary small" type="button" (click)="openEdit(client)">Modifier</button>
            <button class="button danger small" type="button" (click)="remove(client)">Supprimer</button>
          </div></td>
        </tr>
      } @empty { @if (!loading() && !error()) { <tr><td colspan="6">Aucun client enregistré.</td></tr> } }
    </tbody></table>
  </div>`
})
export class Clients {
  private api = inject(ApiService);
  clients = signal<Client[]>([]);
  loading = signal(true);
  saving = signal(false);
  error = signal('');
  success = signal('');
  formOpen = signal(false);
  editingId = signal<string | null>(null);
  today = this.toLocalDate(new Date());
  form: ClientInput = this.emptyForm();

  constructor() {
    this.loadClients();
  }

  openNew() {
    this.form = this.emptyForm();
    this.editingId.set(null);
    this.formOpen.set(true);
    this.error.set('');
    this.success.set('');
  }

  openEdit(client: Client) {
    this.form = {
      cin: client.cin,
      nom: client.nom,
      prenom: client.prenom,
      email: client.email,
      telephone: client.telephone || '',
      adresse: client.adresse || '',
      dateNaissance: client.dateNaissance,
      numeroPermis: client.numeroPermis,
      dateExpirationPermis: client.dateExpirationPermis,
      categorieClient: client.categorieClient
    };
    this.editingId.set(client.id);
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
      ? this.api.updateClient(id, this.form)
      : this.api.createClient(this.form);

    request.subscribe({
      next: () => {
        this.success.set(id ? 'Client modifié.' : 'Client ajouté.');
        this.closeForm();
        this.saving.set(false);
        this.loadClients();
      },
      error: error => {
        this.error.set(apiErrorMessage(error, 'Impossible d’enregistrer le client.'));
        this.saving.set(false);
      }
    });
  }

  remove(client: Client) {
    if (!window.confirm(`Supprimer le client ${client.prenom} ${client.nom} ?`)) return;
    this.error.set('');
    this.success.set('');
    this.api.deleteClient(client.id).subscribe({
      next: () => {
        this.success.set('Client supprimé.');
        this.loadClients();
      },
      error: error => this.error.set(apiErrorMessage(error, 'Impossible de supprimer ce client.'))
    });
  }

  private loadClients() {
    this.loading.set(true);
    this.api.clients().subscribe({
      next: clients => {
        this.clients.set(clients);
        this.loading.set(false);
      },
      error: error => {
        this.error.set(apiErrorMessage(error, 'Impossible de charger les clients.'));
        this.loading.set(false);
      }
    });
  }

  private emptyForm(): ClientInput {
    const birthDate = new Date();
    birthDate.setFullYear(birthDate.getFullYear() - 25);
    const licenseExpiry = new Date();
    licenseExpiry.setFullYear(licenseExpiry.getFullYear() + 3);
    return {
      cin: '',
      nom: '',
      prenom: '',
      email: '',
      telephone: '',
      adresse: '',
      dateNaissance: this.toLocalDate(birthDate),
      numeroPermis: '',
      dateExpirationPermis: this.toLocalDate(licenseExpiry),
      categorieClient: 'STANDARD'
    };
  }

  private toLocalDate(date: Date): string {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }
}
