import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', loadComponent: () => import('./pages/landing/landing').then(m => m.Landing) },
  { path: 'a-propos', loadComponent: () => import('./pages/landing/landing').then(m => m.Landing) },
  { path: 'dashboard', loadComponent: () => import('./pages/dashboard/dashboard').then(m => m.Dashboard) },
  { path: 'vehicules', loadComponent: () => import('./pages/vehicles/vehicles').then(m => m.Vehicles) },
  { path: 'clients', loadComponent: () => import('./pages/clients/clients').then(m => m.Clients) },
  { path: 'locations', loadComponent: () => import('./pages/locations/locations').then(m => m.Locations) },
  { path: '**', redirectTo: 'dashboard' }
];
