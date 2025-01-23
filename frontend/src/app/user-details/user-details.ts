export enum ActivityType {
  CYCLING = 'CYCLING',
  WALKING = 'WALKING',
  HIKING = 'HIKING',
  RUNNING = 'RUNNING'
}

export enum ActivityVisibility {
  PUBLIC='PUBLIC',
  PRIVATE='PRIVATE',
  FRIENDS_ONLY='FRIENDS_ONLY'
}

export interface User {
  id: number | undefined;
  profile_picture: string | undefined;
  username: string | undefined;
  role: 'admin' | 'user';
  firstname: string | undefined;
  lastname: string | undefined;
  email: string | undefined;
  height?: number; // Neu hinzugefügt
  weight?: number; // Neu hinzugefügt
  gender?: string; // Neu hinzugefügt, z.B. 'Male' oder 'Female'
  birthday?: Date; // Neu hinzugefügt
  activitySummary?: ActivitySummary | undefined;
  activities?: Activity[];
}

export interface ActivitySummary {
  totalActivities: number | undefined;
  totalDuration: number | undefined; // in Stunden
  totalDistance: number | undefined; // in km
  totalCalories: number | undefined; // in kcal
  totalElevation: number | undefined; // in Metern
  averageSpeed: number | undefined; // in km/h
  maxAverageSpeed: number | undefined; // in km/h
}

export interface Activity {
  id: number | undefined;
  name: string | undefined;
  visibility: keyof typeof ActivityVisibility;
  type: keyof typeof ActivityType; // Hier wird der Typ auf den Enumwert von ActivityType begrenzt
  timestamp: Date | undefined;
  duration: number | undefined; // in Minuten
  distance: number | undefined; // in Metern
  averageSpeed: number | undefined; // in km/h
  elevation: number | undefined; // in Metern
  calories: number | undefined; // in kcal
  totalLikes: number | undefined;
}

export interface UserProfileResponse {
  userInfo: User;
  activitySummary: ActivitySummary;
  activityStatistics: Activity[];
}
