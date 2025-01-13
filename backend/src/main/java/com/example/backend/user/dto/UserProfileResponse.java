package com.example.backend.user.dto;

import com.example.backend.activity.dto.ActivityStatsResponse;
import com.example.backend.activity.dto.ActivitySummaryResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {

    @JsonProperty("userInfo")
    private UserInfoResponse userInfoResponse;
    @JsonProperty("activitySummary")
    private ActivitySummaryResponse activitySummaryResponse;
    @JsonProperty("activityStatistics")
    private List<ActivityStatsResponse> activityStatisticsResponse;
    @JsonProperty("achievements")
    private List<AchievementsResponse> achievementsResponse;

}
