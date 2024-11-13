export enum ActivityType{
  CYCLING = "Radfahren",
  WALKING = "Spazierengehen",
  HIKING = "Wandern",
  RUNNING = "Laufen"
}

export interface ActivityRequest{
  activityName: string,
  activityType: string
  visibility: boolean
}
