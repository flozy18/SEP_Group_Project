import { Component, OnInit } from '@angular/core';
import { KommentareService } from './kommentare.service';

@Component({
  selector: 'app-comments',
  templateUrl: './kommentare.html',
  styleUrls: ['./kommentare.css']
})
export class KommentareComponent implements OnInit {
  activityId!: number;
  comments: any[] = [];
  text: string = '';
  userId!: number;

  constructor(private kommentareService: KommentareService) {}

  ngOnInit() {
    this.loadComments();
  }

  loadComments() {
    this.kommentareService.getCommentsByActivityId(this.activityId)
      .subscribe((data: any) => {
        this.comments = data;
      });
  }

  addComment() {
    if (!this.text.trim()) return;

    this.kommentareService.addComment(this.activityId, this.text.trim())
      .subscribe(() => {
        this.text = '';
        this.loadComments();
      });
  }

  deleteComment(commentId: number) {
    this.kommentareService.removeComment(commentId)
      .subscribe(() => {
        this.loadComments();
      });
  }

  canDeleteComment(comment: any): boolean {
    return comment.authorId === this.userId || this.isAdmin();
  }

  isAdmin(): boolean {
    return true; // Admin-Logik
  }
}
