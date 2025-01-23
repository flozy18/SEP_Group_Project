import { ActivityType } from "../user-details/user-details";

export interface ActivityElevationResponse {
  activityName: string;
  activityType: ActivityType;
  totalDuration: number;
  totalDistance: number;
  totalHeightGain: number;
  avgSpeed: number;
  caloriesBurned: number;
  elevationPoints: ElevationPointResponse[];
  totalLikes: number;
}

export interface ElevationPointResponse {
  timestamp: Date;
  elevation: number;
}
