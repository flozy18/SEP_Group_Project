import { Component, Input } from '@angular/core';
import { LikeService } from './likes.service';

@Component({
  selector: 'app-like',
  templateUrl: './likes.component.html',
  standalone: true,
  styleUrls: ['./like.component.scss']
})
export class LikesComponent {
  @Input() entryId!: number;
  @Input() userId!: number;
  likes: number = 0;
  liked: boolean = false;

  constructor(private likeService: LikeService) {}

  ngOnInit() {
    this.loadLikes();
  }

  loadLikes() {
    this.likeService.getLikes(this.entryId).subscribe((likes: number[]) => {
      this.likes = likes.length;
      this.liked = likes.includes(this.userId);
    });
  }

  toggleLike() {
    if (this.liked) {
      this.likeService.removeLike(this.entryId, this.userId).subscribe(() => {
        this.liked = false;
        this.likes--;
      });
    } else {
      this.likeService.addLike(this.entryId, this.userId).subscribe(() => {
        this.liked = true;
        this.likes++;
      });
    }
  }
}
