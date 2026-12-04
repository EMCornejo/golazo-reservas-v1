import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { NavbarComponent } from './layout/navbar.component';
import { FooterComponent } from './layout/footer.component';
import { ToastContainerComponent } from './shared/components/toast-container.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, NavbarComponent, FooterComponent, ToastContainerComponent],
  template: `<div class="d-flex flex-column min-vh-100"><app-navbar /><main class="flex-grow-1"><router-outlet /></main><app-footer /></div><app-toast-container />`
})
export class AppComponent {}
