import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-loading',
  standalone: true,
  template: `<div class="d-flex align-items-center justify-content-center gap-2 py-5 text-muted">
    <div class="spinner-border text-primary" role="status"></div><span>{{ texto }}</span></div>`
})
export class LoadingComponent { @Input() texto = 'Cargando...'; }
