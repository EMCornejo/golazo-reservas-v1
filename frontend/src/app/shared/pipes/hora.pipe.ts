import { Pipe, PipeTransform } from '@angular/core';

@Pipe({ name: 'hora', standalone: true })
export class HoraPipe implements PipeTransform {
  transform(v: string | null | undefined): string { return v ? v.substring(0, 5) : ''; }
}
