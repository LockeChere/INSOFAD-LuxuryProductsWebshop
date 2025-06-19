import {Component, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {UserService} from '../../services/user.service';
import {User} from '../../models/User';
import {TranslateModule} from '@ngx-translate/core';
import {Router} from '@angular/router';

@Component({
  selector: 'app-admin-users',
  standalone: true,
  imports: [CommonModule, FormsModule, TranslateModule],
  templateUrl: './admin-users.component.html',
  styleUrls: ['./admin-users.component.scss']
})
export class AdminUsersComponent implements OnInit {
  users: User[] = [];
  selectedUser: User | null = null;
  currentUserId: number | null = null;
  errorMessage: string | null = null;

  constructor(private userService: UserService, private router: Router) {
    // Check admin status
    const role = localStorage.getItem('role');
    if (role !== 'ROLE_ADMIN') {
      this.router.navigate(['/']);
    }
  }

  ngOnInit(): void {
    // Check token
    const token = this.userService.getToken();
    
    // Check admin status again
    this.userService.getIsAdmin().subscribe(isAdmin => {
      if (!isAdmin) {
        this.router.navigate(['/']);
        return;
      }
      this.loadUsers();
    });
  }

  loadUsers(): void {
    this.errorMessage = null;
    
    // Log the current auth token
    const token = this.userService.getToken();
    
    this.userService.getAllUsers().subscribe({
      next: (users) => {
        this.users = users;
      },
      error: (error) => {
        this.errorMessage = 'Er is een fout opgetreden bij het laden van de gebruikers.';
        if (error.status === 401) {
          this.errorMessage = 'Je bent niet ingelogd of je sessie is verlopen.';
          this.userService.logout();
          this.router.navigate(['/login']);
        } else if (error.status === 403) {
          this.errorMessage = 'Je hebt geen toegang tot deze pagina. Controleer of je bent ingelogd als admin.';
        }
      }
    });
  }

  onRoleChange(user: User): void {
    this.userService.updateUserRole(user.id, user.role).subscribe({
      next: (updatedUser) => {
        // Update the user in the local array
        const index = this.users.findIndex(u => u.id === updatedUser.id);
        if (index !== -1) {
          this.users[index] = updatedUser;
        }
      },
      error: (error) => {
        // Revert the role change in the UI
        this.loadUsers();
      }
    });
  }

  onViewDetails(user: User): void {
    this.selectedUser = user;
  }

  onDeleteUser(userId: number): void {
    if (confirm('Are you sure you want to delete this user?')) {
      this.userService.deleteUser(userId).subscribe({
        next: () => {
          // Remove the user from the local array
          this.users = this.users.filter(user => user.id !== userId);
        },
        error: (error) => {
          console.error('Error deleting user:', error);
        }
      });
    }
  }
} 