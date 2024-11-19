export enum ActivityType{
  CYCLING = "Radfahren",
  WALKING = "Spazierengehen",
  HIKING = "Wandern",
  RUNNING = "Laufen"
}

export interface ActivityRequest{
  activityName: string | null;
  activityType: string | null;
  visibility: boolean | null;
  userID: number | null;
}
