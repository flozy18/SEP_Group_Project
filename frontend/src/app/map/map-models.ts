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
}

export interface GpxPointResponse {
  gpxPointId: number;
  latitude: number;
  longitude: number;
}

export interface GpxPointPhotoResponse {
  id: number;
  photo: string; //base64-codiert
  caption: string;
  gpxPointId: number;
}
