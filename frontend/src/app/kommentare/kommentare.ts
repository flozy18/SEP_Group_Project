import { Component, OnInit } from '@angular/core';
import { KommentarService } from './kommentare.service';
import {CurrentUserService} from "../current-user-service/current-user.service";
import {ActivatedRoute} from "@angular/router";

@Component({
  selector: 'app-kommentare',
  templateUrl: './kommentare.html',
  styleUrls: ['./kommentare.css'],
})
export class KommentareComponent implements OnInit {
  activityId!: number;
  entryId!: number;
  commentId!: number;
  comments: any[] = [];
  newCommentContent: string = '';

  constructor(private kommentarService: KommentarService, private currentUserService: CurrentUserService, private route: ActivatedRoute) {}

  ngOnInit(): void {
    // Extrahiere die activityId aus der URL
    this.activityId = Number(this.route.snapshot.paramMap.get('activityId'));
    this.entryId = Number(this.route.snapshot.paramMap.get('socialFeedEntryId'));
    this.loadComments();
  }

  loadComments(): void {
    if (this.activityId) {
      this.kommentarService.getCommentsByActivityId(this.activityId).subscribe(
          (data) => {
            this.comments = data;
          },
          (error) => {
            console.error('Fehler beim Laden der Kommentare:', error);
          }
      );
    } else {
      console.error('Keine gültige Activity ID gefunden.');
    }
  }


  addComment(): void {
    if (this.newCommentContent.trim()) {
      const newComment = {
        content: this.newCommentContent,
        authorName: this.currentUserService.getUserName(), // Ersetzen Sie dies durch den tatsächlichen Benutzernamen
        status: 'ACTIVE', // Standardstatus für einen neuen Kommentar
      };
      this.comments.push(newComment);
      this.loadComments();

      const entryId = Number(this.route.snapshot.paramMap.get('socialFeedEntryId'));
      this.kommentarService.addCommentbySocialFeedEntry(entryId, this.newCommentContent).subscribe(() => {
        this.newCommentContent = ''; // Clear input
      });
    }
  }

  canDeleteComment(comment: any): boolean {
    // Check if the user is the author or an admin
    const currentUserId = <number> this.currentUserService.getUserId()
    return (
        comment.authorId === currentUserId || this.isAdmin(currentUserId)
    );
  }

  deleteComment(commentId: number): void {
    console.log('Zu löschende Kommentar-ID:', commentId); // Debugging

    if (!commentId) {
      console.error('commentId ist undefined');
      return;
    }

    this.kommentarService.removeComment(commentId).subscribe(
        () => {
          console.log('Kommentar erfolgreich vom Backend entfernt.');
          // Kommentar lokal entfernen
          this.comments = this.comments.filter(comment => comment.id !== commentId);
        },
        (error) => {
          console.error('Fehler beim Entfernen des Kommentars vom Backend:', error);
        }
    );
  }



  isAdmin(userId: number): boolean {
    // Stub to check admin role (replace with actual logic)
    return userId === 1; // Replace with actual admin check
  }
}
