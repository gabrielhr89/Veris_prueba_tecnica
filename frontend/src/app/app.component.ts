import { Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { cilAccountLogout, cilDescription, cilLockLocked, cilMenu, cilUser } from '@coreui/icons';
import { IconSetService } from '@coreui/icons-angular';
import { MensajesComponent } from './shared/mensajes.component';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, MensajesComponent],
  template: '<router-outlet /><app-mensajes />',
})
export class AppComponent {
  constructor() {
    // Iconos que usa la aplicación.
    inject(IconSetService).icons = { cilAccountLogout, cilDescription, cilLockLocked, cilMenu, cilUser };
  }
}
