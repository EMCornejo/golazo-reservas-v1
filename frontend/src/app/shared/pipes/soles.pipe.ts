import { Pipe, PipeTransform } from '@angular/core';

@Pipe({ name: 'soles', standalone: true })
export class SolesPipe implements PipeTransform {
  transform(v: number | null | undefined): string {
    return 'S/ ' + Number(v ?? 0).toLocaleString('es-PE', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
  }
}
