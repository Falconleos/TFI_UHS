import { Component, OnDestroy, OnInit, computed, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { AuthService } from '../../core/services/auth-service';
import { ThemeService } from '../../core/services/theme-service';
import { UserService } from '../../core/services/user-service';

@Component({
  imports: [RouterLink, RouterOutlet],
  selector: 'app-staff-dashboard',
  styleUrl: './staff-dashboard.css',
  templateUrl: './staff-dashboard.html',
})
export class StaffDashboard implements OnInit, OnDestroy {
  private readonly authService = inject(AuthService);
  private readonly userService = inject(UserService);
  private readonly themeService = inject(ThemeService);
  private readonly router = inject(Router);

  readonly isDarkTheme = this.themeService.isDark;
  readonly currentUser = this.authService.currentUser;
  readonly avatarUrl = signal<string | null>(null);
  readonly userInitials = computed(() => {
    const user = this.currentUser();
    if (!user) {
      return 'U';
    }
    const first = user.name?.trim().charAt(0) ?? '';
    const last = user.surname?.trim().charAt(0) ?? '';
    const initials = `${first}${last}`.trim() || user.username?.trim().slice(0, 2) || 'U';
    return initials.toUpperCase();
  });

  ngOnInit(): void {
    const current = this.currentUser();
    if (current?.id != null) {
      this.cargarAvatar(current.id);
      return;
    }

    this.authService.cargarUsuarioActual().subscribe({
      next: (user) => this.cargarAvatar(user.id),
      error: () => this.limpiarAvatarUrl(),
    });
  }

  ngOnDestroy(): void {
    this.limpiarAvatarUrl();
  }

  toggleTheme(): void {
    this.themeService.toggleTheme();
  }

  logout(): void {
    this.authService.logout().subscribe({
      next: () => {
        this.limpiarAvatarUrl();
        this.router.navigate(['/']);
      },
      error: () => {
        this.limpiarAvatarUrl();
        this.router.navigate(['/']);
      },
    });
  }

  private cargarAvatar(userId: number): void {
    this.userService.getProfilePicture(userId).subscribe({
      next: (blob) => {
        this.limpiarAvatarUrl();
        this.avatarUrl.set(URL.createObjectURL(blob));
      },
      error: () => {
        this.limpiarAvatarUrl();
      },
    });
  }

  private limpiarAvatarUrl(): void {
    const currentUrl = this.avatarUrl();
    if (currentUrl) {
      URL.revokeObjectURL(currentUrl);
      this.avatarUrl.set(null);
    }
  }
}