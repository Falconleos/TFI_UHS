import { Component, DestroyRef, computed, effect, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth-service';
import { ThemeService } from '../../core/services/theme-service';
import { UserService } from '../../core/services/user-service';

@Component({
  imports: [RouterLink],
  selector: 'app-landing-page',
  styleUrl: './landing-page.css',
  templateUrl: './landing-page.html',
})
export class LandingPage {
  private readonly authService = inject(AuthService);
  private readonly userService = inject(UserService);
  private readonly themeService = inject(ThemeService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly currentUser = this.authService.currentUser;
  readonly isAuthenticated = this.authService.isAuthenticated;
  readonly isStaff = this.authService.isStaff;
  readonly isDarkTheme = this.themeService.isDark;
  readonly avatarUrl = signal<string | null>(null);

  readonly userInitials = computed(() => {
    const user = this.currentUser();
    if (!user) {
      return 'U';
    }
    const initials = `${user.name?.slice(0, 1) ?? ''}${user.surname?.slice(0, 1) ?? ''}`.trim();
    return (initials || user.username.slice(0, 2) || 'U').toUpperCase();
  });

  private lastLoadedUserId: number | null = null;

  constructor() {
    effect(() => {
      const authenticated = this.isAuthenticated();
      const user = this.currentUser();

      if (!authenticated || !user) {
        this.lastLoadedUserId = null;
        this.clearAvatarUrl();
        return;
      }

      if (this.lastLoadedUserId === user.id) {
        return;
      }

      this.lastLoadedUserId = user.id;
      this.loadAvatar(user.id);
    });

    this.destroyRef.onDestroy(() => {
      this.clearAvatarUrl();
    });
  }

  toggleTheme(): void {
    this.themeService.toggleTheme();
  }

  logout(): void {
    this.authService.logout().subscribe({
      next: () => {
        this.clearAvatarUrl();
        void this.router.navigate(['/']);
      },
      error: () => {
        this.clearAvatarUrl();
        void this.router.navigate(['/']);
      },
    });
  }

  private loadAvatar(userId: number): void {
    this.userService.getProfilePicture(userId).subscribe({
      next: (blob) => {
        this.clearAvatarUrl();
        if (blob && blob.size > 0 && (!blob.type || blob.type.startsWith('image/'))) {
          this.avatarUrl.set(URL.createObjectURL(blob));
        }
      },
      error: () => {
        this.clearAvatarUrl();
      },
    });
  }

  private clearAvatarUrl(): void {
    const currentUrl = this.avatarUrl();
    if (currentUrl) {
      URL.revokeObjectURL(currentUrl);
      this.avatarUrl.set(null);
    }
  }
}