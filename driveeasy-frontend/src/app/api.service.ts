import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export type VehicleStatus = 'DISPONIBLE' | 'LOUE' | 'MAINTENANCE';
export type ClientCategory = 'STANDARD' | 'FIDELE' | 'VIP';
export type RentalStatus = 'RESERVEE' | 'EN_COURS' | 'TERMINEE' | 'ANNULEE';

export interface Vehicle {
  id: string;
  immatriculation: string;
  marque: string;
  modele: string;
  annee: number;
  couleur: string;
  carburant: string;
  boite: string;
  nbPlaces: number;
  kilometrage: number;
  prixJournalier: number;
  statut: VehicleStatus;
  imageUrl: string | null;
}

export type VehicleInput = Omit<Vehicle, 'id'>;

export interface Client {
  id: string;
  cin: string;
  nom: string;
  prenom: string;
  email: string;
  telephone: string;
  adresse: string;
  dateNaissance: string;
  numeroPermis: string;
  dateExpirationPermis: string;
  categorieClient: ClientCategory;
  dateInscription: string;
}

export type ClientInput = Omit<Client, 'id' | 'dateInscription'>;

export interface Rental {
  id: string;
  clientId: string;
  vehiculeId: string;
  dateDebut: string;
  dateFinPrevue: string;
  montantTotal: number;
  statut: RentalStatus;
  kmDepart?: number | null;
  kmRetour?: number | null;
}

export interface CreateRentalRequest {
  clientId: string;
  vehiculeId: string;
  dateDebut: string;
  dateFinPrevue: string;
}

export interface RentalPage {
  content: Rental[];
  totalElements: number;
}

export interface Statistics {
  chiffreAffaires: number;
  locationsEnCours: number;
  tauxOccupation: number;
}

export function apiErrorMessage(error: unknown, fallback: string): string {
  if (error instanceof HttpErrorResponse) {
    const body = error.error;
    if (body && typeof body === 'object' && typeof body.message === 'string') {
      return body.message;
    }
    if (error.status === 0) {
      return 'Le serveur est injoignable. Vérifiez que le backend DriveEasy est démarré.';
    }
  }
  return fallback;
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);
  readonly baseUrl = 'http://localhost:8080/api';

  vehicles() { return this.http.get<Vehicle[]>(`${this.baseUrl}/vehicules`); }
  createVehicle(vehicle: VehicleInput) { return this.http.post<Vehicle>(`${this.baseUrl}/vehicules`, vehicle); }
  updateVehicle(id: string, vehicle: VehicleInput) { return this.http.put<Vehicle>(`${this.baseUrl}/vehicules/${id}`, vehicle); }
  deleteVehicle(id: string) { return this.http.delete<void>(`${this.baseUrl}/vehicules/${id}`); }

  clients() { return this.http.get<Client[]>(`${this.baseUrl}/clients`); }
  createClient(client: ClientInput) { return this.http.post<Client>(`${this.baseUrl}/clients`, client); }
  updateClient(id: string, client: ClientInput) { return this.http.put<Client>(`${this.baseUrl}/clients/${id}`, client); }
  deleteClient(id: string) { return this.http.delete<void>(`${this.baseUrl}/clients/${id}`); }

  locations(params: string = '') { return this.http.get<RentalPage>(`${this.baseUrl}/locations${params}`); }
  createLocation(location: CreateRentalRequest) { return this.http.post<Rental>(`${this.baseUrl}/locations`, location); }
  updateLocation(id: string, location: CreateRentalRequest) { return this.http.put<Rental>(`${this.baseUrl}/locations/${id}`, location); }
  deleteLocation(id: string) { return this.http.delete<void>(`${this.baseUrl}/locations/${id}`); }
  startLocation(id: string, kmDepart: number | null) {
    return this.http.patch<Rental>(`${this.baseUrl}/locations/${id}/depart`, kmDepart === null ? {} : { kmDepart });
  }
  returnLocation(id: string, kmRetour: number) {
    return this.http.patch<Rental>(`${this.baseUrl}/locations/${id}/retour`, { kmRetour });
  }
  cancelLocation(id: string) { return this.http.patch<Rental>(`${this.baseUrl}/locations/${id}/annulation`, {}); }

  statistics() { return this.http.get<Statistics>(`${this.baseUrl}/locations/statistiques`); }
}
