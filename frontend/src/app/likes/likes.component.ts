import { Component, Input, OnInit } from '@angular/core';
import { LikeService } from './likes.service';

@Component({
  selector: 'app-likes',
  templateUrl: './likes.component.html',
  standalone: true,
  styleUrls: ['./likes.component.scss']
})
export class LikesComponent implements OnInit {
  @Input() entryId!: number;
  @Input() userId!: number;
  likes: number = 0;
  liked: boolean = false;

  constructor(private likeService: LikeService) {}

  ngOnInit() {
    this.loadLikes();
  }

  loadLikes() {
    this.likeService.getLikes(this.entryId).subscribe({
      next: (likes: number[]) => {
        this.likes = likes.length;
        this.liked = likes.includes(this.userId);
      },
      error: (err) => console.error('Fehler beim Laden der Likes:', err)
    });
  }

  toggleLike() {
    if (this.liked) {
      this.likeService.removeLike(this.entryId, this.userId).subscribe({
        next: () => {
          this.liked = false;
          this.likes--;
        },
        error: (err) => console.error('Fehler beim Entfernen des Likes:', err)
      });
    } else {
      this.likeService.addLike(this.entryId, this.userId).subscribe({
        next: () => {
          this.liked = true;
          this.likes++;
        },
        error: (err) => console.error('Fehler beim Hinzufügen des Likes:', err)
      });
    }
  }
}
