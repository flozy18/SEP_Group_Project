import {Component, Input, OnInit} from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CurrentUserService } from "../current-user-service/current-user.service";
import {NgClass, NgForOf, NgIf} from "@angular/common";
import {LikesComponent} from "../likes/likes.component";


export enum ActivityVisibility {
  PUBLIC='PUBLIC',
  PRIVATE='PRIVATE',
  FRIENDS_ONLY='FRIENDS_ONLY'
}

export enum ActivityType {
  CYCLING = 'CYCLING',
  WALKING = 'WALKING',
  HIKING = 'HIKING',
  RUNNING = 'RUNNING'
}

// Interface für das Like-Objekt
// interface Like {
//   id: number;
//   username: string;
// }

interface SocialFeedEntry {
  socialFeedEntryId: number;
  likes: { id: number }[];
  username: string;
  activityId: number;
  activityName: string;
  activityType: ActivityType;
  visibility: ActivityVisibility;
  date: Date;
  totalDuration: number;
  totalDistance: number;
  totalHeightGain: number;
  avgSpeed: number;
  caloriesBurned: number;
}

@Component({
  selector: 'app-social-feed',
  templateUrl: './SocialFeed.html',
  standalone: true,
  imports: [
    NgForOf,
    NgClass,
    LikesComponent,
    NgIf
  ],
  styleUrls: ['./SocialFeed.css']
})
export class SocialFeedComponent implements OnInit {

  feedEntries: any[] = [];
  userId: number | undefined = undefined;

  constructor(
    private currentUserService: CurrentUserService,
    private http: HttpClient
  ) {}
  ngOnInit(): void {
    this.userId = this.currentUserService.getUserId();
    if (this.userId) {
      this.getSocialFeedEntries().subscribe(
        (entries) => {
          this.feedEntries = entries.map(entry => ({
            ...entry,
            date: new Date(entry.date).toISOString()
          }));
        },
        error => {
          console.error('Fehler beim Laden der Social Feed-Daten:', error);
        }
      );
    }
  }

  getSocialFeedEntries(): Observable<any[]> {
    const apiUrl = `http://localhost:8080/socialFeed/${this.userId}`; // Anpassen an dein Backend
    return this.http.get<SocialFeedEntry[]>(apiUrl);
  }

 /* toggleLike(entry: any): void {
    const userHasLiked = entry.likes.some((like: Like) => like.id === this.userId);
    if (userHasLiked) {
      entry.likes = entry.likes.filter((like: Like) => like.id !== this.userId);
    } else {
      entry.likes.push({ id: this.userId, username: 'currentUser' });
    }
  }*/

  navigateToComments(activityId: number, socialFeedEntryId:number): void {
    window.location.href = `/comments/${activityId}/${socialFeedEntryId}`;
  }

  getVisibilityClass(visibility: ActivityVisibility): string {
    switch (visibility) {
      case ActivityVisibility.PUBLIC:
        return 'public';
      case ActivityVisibility.FRIENDS_ONLY:
        return 'friends-only';
      case ActivityVisibility.PRIVATE:
        return 'private';
      default:
        return '';
    }
  }

  /*isLiked(entry: any): boolean {
    return entry.likes?.some((like: Like) => like.id === this.userId);
  }*/
}
