import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CurrentUserService } from "../current-user-service/current-user.service";


// Interface für das Like-Objekt
interface Like {
  id: number;
  username: string;
}

@Component({
  selector: 'app-social-feed',
  templateUrl: './SocialFeed.html',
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

  getSocialFeedEntries(): Observable<any[]> {
    const apiUrl = `http://localhost:8080/socialFeed/${this.userId}`; // Anpassen an dein Backend
    return this.http.get<any[]>(apiUrl);
  }

 /* toggleLike(entry: any): void {
    const userHasLiked = entry.likes.some((like: Like) => like.id === this.userId);
    if (userHasLiked) {
      entry.likes = entry.likes.filter((like: Like) => like.id !== this.userId);
    } else {
      entry.likes.push({ id: this.userId, username: 'currentUser' });
    }
  }*/

  navigateToComments(activityId: number): void {
    window.location.href = `/comments/${activityId}`;
  }

  getVisibilityClass(visibility: string): string {
    switch (visibility) {
      case 'PUBLIC':
        return 'public';
      case 'FRIENDS':
        return 'friends';
      case 'PRIVATE':
        return 'private';
      default:
        return '';
    }
  }

  /*isLiked(entry: any): boolean {
    return entry.likes?.some((like: Like) => like.id === this.userId);
  }*/
}
