import { Component, inject } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { NgScrollbar } from 'ngx-scrollbar';
import {
  AvatarComponent, BreadcrumbRouterComponent, ContainerComponent, DropdownComponent,
  DropdownHeaderDirective, DropdownItemDirective, DropdownMenuDirective, DropdownToggleDirective,
  HeaderComponent, HeaderNavComponent, HeaderTogglerDirective, ShadowOnScrollDirective,
  SidebarBrandComponent, SidebarComponent, SidebarFooterComponent, SidebarHeaderComponent,
  SidebarNavComponent, SidebarToggleDirective, SidebarTogglerDirective,
} from '@coreui/angular';
import { IconDirective } from '@coreui/icons-angular';
import { AuthService } from '../core/auth/auth.service';
import { navItems } from './_nav';

/** Diseño de la plantilla CoreUI: menú lateral, encabezado, contenido y pie. */
@Component({
  selector: 'app-layout',
  templateUrl: './layout.component.html',
  styleUrl: './layout.component.scss',
  imports: [
    RouterOutlet, RouterLink, NgScrollbar, IconDirective, AvatarComponent, BreadcrumbRouterComponent,
    ContainerComponent, DropdownComponent, DropdownHeaderDirective, DropdownItemDirective,
    DropdownMenuDirective, DropdownToggleDirective, HeaderComponent, HeaderNavComponent,
    HeaderTogglerDirective, ShadowOnScrollDirective, SidebarBrandComponent, SidebarComponent,
    SidebarFooterComponent, SidebarHeaderComponent, SidebarNavComponent, SidebarToggleDirective,
    SidebarTogglerDirective,
  ],
})
export class LayoutComponent {
  readonly auth = inject(AuthService);
  readonly navItems = [...navItems];

  inicial(): string {
    return this.auth.sesion()?.usuario.charAt(0).toUpperCase() ?? '';
  }
}
