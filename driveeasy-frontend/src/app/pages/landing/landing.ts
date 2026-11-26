import { Component, inject, signal } from '@angular/core';
import { ApiService } from '../../api.service';

@Component({
  standalone: true,
  selector: 'app-landing',
  templateUrl: './landing.html'
})
export class Landing {
  private api = inject(ApiService);
  vehicles = signal<any[]>([
    { marque:'Peugeot', modele:'208', categorie:'Citadine', carburant:'Essence', boite:'Manuelle', prixJournalier:75, statut:'DISPONIBLE', image:'https://images.unsplash.com/photo-1619767886558-efdc259cde1a?auto=format&fit=crop&w=900&q=85' },
    { marque:'Hyundai', modele:'Tucson', categorie:'SUV', carburant:'Diesel', boite:'Automatique', prixJournalier:145, statut:'DISPONIBLE', image:'https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?auto=format&fit=crop&w=900&q=85' },
    { marque:'Mercedes', modele:'Classe C', categorie:'Berline', carburant:'Hybride', boite:'Automatique', prixJournalier:220, statut:'DISPONIBLE', image:'https://images.unsplash.com/photo-1618843479313-40f8afb4b4d8?auto=format&fit=crop&w=900&q=85' }
  ]);

  constructor() {
    this.api.vehicles().subscribe({
      next: list => {
        if (list?.length) {
          this.vehicles.set(list.map((v: any, i: number) => ({
            ...v,
            categorie: i === 0 ? 'Citadine' : i === 1 ? 'SUV' : 'Berline',
            image: i === 0
              ? 'https://images.unsplash.com/photo-1619767886558-efdc259cde1a?auto=format&fit=crop&w=900&q=85'
              : i === 1
                ? 'https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?auto=format&fit=crop&w=900&q=85'
                : 'https://images.unsplash.com/photo-1618843479313-40f8afb4b4d8?auto=format&fit=crop&w=900&q=85'
          })));
        }
      },
      error: () => {}
    });
  }
}
