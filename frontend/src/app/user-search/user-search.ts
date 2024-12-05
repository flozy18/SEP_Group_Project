import { Component, OnInit, ElementRef, ViewChild, ViewChildren, Renderer2 } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NgOptimizedImage } from "@angular/common";
import { HttpClient } from '@angular/common/http';
import { FormsModule } from "@angular/forms";
import { Router } from "@angular/router";

export interface UserProfileSimpleResponse {
  id: number;
  username: string;
}

export interface Activity {
  id: number;
  name: string;
  type: string;
  date: Date;
  duration: number;
  distance: number;
  averageSpeed: number;
  elevation: number;
  calories: number;
}

export interface ActivitySummary {
  totalActivities: number;
  totalDuration: number;
  totalDistance: number;
  totalCalories: number;
  totalElevation: number;
  averageSpeed: number;
  maxAverageSpeed: number;
}

export interface User {
  id: number;
  profile_picture: string;
  username: string;
  mail: string;
  activitySummary?: ActivitySummary;
  activities?: Activity[];
}

@Component({
  selector: 'app-user-search',
  templateUrl: './user-search.html',
  standalone: true,
  imports: [CommonModule, NgOptimizedImage, FormsModule],
  styleUrls: ['./user-search.scss'],
})

export class UserSearchComponent implements OnInit {
  listURL = 'http://localhost:8080/user/profile/search';
  searchTerm = '';
  liste: UserProfileSimpleResponse[] = [];
  user: User | null = null;

  @ViewChild('searchInput', { static: true }) searchInput: ElementRef | undefined;
  @ViewChild('searchButton', { static: true }) searchButton: ElementRef | undefined;
  @ViewChildren('listItem') listItems: any;

  constructor(
    private renderer: Renderer2,
    private http: HttpClient,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.addSearchButtonEventListener();
    this.addUserListEventListener();
  }

  addSearchButtonEventListener(): void {
    if (this.searchButton) {
      this.http.get<UserProfileSimpleResponse[]>(this.listURL).subscribe((data) => {
        this.liste = data;
      });

      this.renderer.listen(this.searchButton.nativeElement, 'click', () => {
        if (this.searchInput) {
          this.filteredList();
        } else {
          this.searchTerm = '';
          console.error('Searchinput nicht vorhanden');
        }
      });
    }
  }

  filteredList(): void {
    if (!this.searchTerm) return; // Falls kein Suchbegriff vorhanden ist serve --open

    this.http.get<UserProfileSimpleResponse[]>(this.listURL+`/${this.searchTerm}`).subscribe((data) => {
      this.liste = data;
    });
  }

  addUserListEventListener(): void {
    if (this.listItems) {
      this.listItems.forEach((itemElement: ElementRef) => {
        this.renderer.listen(itemElement.nativeElement, 'click', () => {
          this.onItemClick(itemElement.nativeElement.id);
        });
      });
    }
  }

  onItemClick(userId: number): void {
    this.router.navigate([`/user-details/${userId}`]);
  }
}
