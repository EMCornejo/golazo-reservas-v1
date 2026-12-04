import { Directive, HostListener } from '@angular/core';

/** Directiva de atributo: solo permite digitos (DNI, celular). */
@Directive({ selector: '[appSoloNumeros]', standalone: true })
export class SoloNumerosDirective {
  @HostListener('keydown', ['$event'])
  onKeyDown(e: KeyboardEvent) {
    const permitidas = ['Backspace', 'Tab', 'ArrowLeft', 'ArrowRight', 'Delete', 'Home', 'End'];
    if (permitidas.includes(e.key) || e.ctrlKey || e.metaKey) return;
    if (!/^\d$/.test(e.key)) e.preventDefault();
  }
}
