export enum ActivityType{
  CYCLING = "Radfahren",
  WALKING = "Spazierengehen",
  HIKING = "Wandern",
  RUNNING = "Laufen"
}

export interface ActivityRequest{
  name: string | null;
  type: string | null;
  visibility: boolean | null;
  userId: number | null;
}

export interface ApiResponse {
  message: string;
  status: string;
  activityId: string | null;
}
