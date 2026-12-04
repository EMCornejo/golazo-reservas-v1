import { Component } from '@angular/core';

@Component({
  selector: 'app-footer',
  standalone: true,
  template: `<footer class="bg-dark text-white-50 py-4 mt-auto"><div class="container d-flex flex-wrap justify-content-between gap-2 small">
    <span>© {{ anio }} Complejo Deportivo El Golazo · Atención 8:00 a. m. – 11:00 p. m.</span>
    <span>GolazoReservas · Grupo 7 · Soluciones Web y Aplicaciones Distribuidas</span></div></footer>`
})
export class FooterComponent { anio = new Date().getFullYear(); }
