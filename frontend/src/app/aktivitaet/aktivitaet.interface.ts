export enum ActivityType {
  CYCLING = "Radfahren",
  WALKING = "Spazierengehen",
  HIKING = "Wandern",
  RUNNING = "Laufen"
}
export enum ActivityVisibility {
  PUBLIC='PUBLIC',
  PRIVATE='PRIVATE',
  FRIENDS_ONLY='FRIENDS_ONLY'
}

export interface ActivityRequest {
  name: string | null;
  type: string | null;
  visibility: keyof typeof ActivityVisibility;
  userId: number | null;
}

export interface ApiResponse {
  message: string;
  status: string;
  activityId: string ;
}
