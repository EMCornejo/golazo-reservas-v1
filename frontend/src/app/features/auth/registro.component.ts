import { Component, inject, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../core/services/auth.service';
import { NotificacionService } from '../../core/services/notificacion.service';
import { SoloNumerosDirective } from '../../shared/directives/solo-numeros.directive';
import { mensajeError } from '../../shared/utils';

function coincidir(g: AbstractControl): ValidationErrors | null {
  return g.get('password')?.value === g.get('confirmar')?.value ? null : { noCoincide: true };
}

@Component({
  selector: 'app-registro',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, SoloNumerosDirective],
  templateUrl: './registro.component.html'
})
export class RegistroComponent {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);
  private router = inject(Router);
  private notif = inject(NotificacionService);
  enviando = signal(false);
  error = signal('');
  erroresServidor = signal<Record<string, string>>({});

  private letras = Validators.pattern(/^[A-Za-zÁÉÍÓÚáéíóúÑñÜü ]+$/);
  form = this.fb.nonNullable.group({
    nombres: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(80), this.letras]],
    apellidos: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(80), this.letras]],
    dni: ['', [Validators.required, Validators.pattern(/^\d{8}$/)]],
    celular: ['', [Validators.required, Validators.pattern(/^9\d{8}$/)]],
    correo: ['', [Validators.required, Validators.email, Validators.maxLength(120)]],
    password: ['', [Validators.required, Validators.pattern(/^(?=.*[A-Za-z])(?=.*\d).{8,64}$/)]],
    confirmar: ['', Validators.required],
    aceptaTerminos: [false, Validators.requiredTrue]
  }, { validators: coincidir });

  invalido(c: string) { const f = this.form.get(c)!; return (f.invalid && (f.touched || f.dirty)) || !!this.erroresServidor()[c]; }

  enviar() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.enviando.set(true); this.error.set(''); this.erroresServidor.set({});
    const { confirmar, ...datos } = this.form.getRawValue();
    this.auth.registro(datos).subscribe({
      next: () => { this.notif.exito('¡Cuenta creada! Ya puedes reservar tu cancha.'); this.router.navigate(['/reservar']); },
      error: (e: HttpErrorResponse) => {
        this.erroresServidor.set(e.error?.campos ?? {});
        this.error.set(mensajeError(e)); this.enviando.set(false);
      }
    });
  }
}
