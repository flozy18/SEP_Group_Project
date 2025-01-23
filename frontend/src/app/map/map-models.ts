import { ActivityType } from "../user-details/user-details";

export interface ActivityMapResponse {
  coordinates: GpxPointResponse[];
  photos: GpxPointPhotoResponse[];
  activityName: string;
  activityType: ActivityType;
  totalDuration: number;
  totalDistance: number;
  totalHeightGain: number;
  avgSpeed: number;
  caloriesBurned: number;
  totalLikes: number;
}

export interface GpxPointResponse {
  gpxPointId: number;
  latitude: number;
  longitude: number;
}

export interface GpxPointPhotoResponse {
  id: number;
  photo: string;
  caption: string;
  gpxPointId: number;
}
