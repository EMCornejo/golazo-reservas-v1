import { Component, EventEmitter, Input, Output } from '@angular/core';

/** Paginador reutilizable: emite @Output (comunicacion hijo -> padre). */
@Component({
  selector: 'app-paginador',
  standalone: true,
  template: `
  @if (totalPages > 1) {
  <nav class="d-flex justify-content-between align-items-center mt-3">
    <small class="text-muted">{{ totalElements }} registros</small>
    <ul class="pagination mb-0">
      <li class="page-item" [class.disabled]="page === 0"><button class="page-link" (click)="ir(page - 1)">‹</button></li>
      @for (p of paginas; track p) {
        <li class="page-item" [class.active]="p === page"><button class="page-link" (click)="ir(p)">{{ p + 1 }}</button></li>
      }
      <li class="page-item" [class.disabled]="page >= totalPages - 1"><button class="page-link" (click)="ir(page + 1)">›</button></li>
    </ul>
  </nav>}`
})
export class PaginadorComponent {
  @Input() page = 0;
  @Input() totalPages = 0;
  @Input() totalElements = 0;
  @Output() cambiar = new EventEmitter<number>();
  get paginas(): number[] { return Array.from({ length: this.totalPages }, (_, i) => i); }
  ir(p: number) { if (p >= 0 && p < this.totalPages && p !== this.page) this.cambiar.emit(p); }
}
