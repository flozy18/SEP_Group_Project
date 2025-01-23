package com.example.backend.activity.repositories;

import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.entities.enums.ActivityType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {
    List<Activity> findActivityByNameContainingIgnoreCase(String activityName);
    Activity findActivityByName(String activityName);
    Activity findActivityById(Long id);
    boolean existsByName(String activityName);
    List<Activity> getActivitiesByRegularUserId(Long userId);

    //query um zu einem user die activitäten mit bestimmten namen zu filtern
    @Query("SELECT a FROM Activity a " +
            "JOIN a.regularUser ru " +
            "WHERE ru.id = :userId " +
            "AND (:activityName IS NULL OR :activityName = '' OR LOWER(a.name) " +
            "LIKE LOWER(CONCAT('%', :activityName, '%')))")
    List<Activity> findActivityByUserProfileAndNameContainingIgnoreCase(
            @Param("userId") String userId,
            @Param("activityName") String activityName
    );

    //query um die einzeldistanzen für die aktivitäten zu bekommen (achievements)
    @Query("SELECT a FROM Activity a " +
            "JOIN a.regularUser ru " +
            "WHERE ru.id = :userId " +
            "AND a.type = :activityType")
    List<Activity> findActivitiesByUserIdAndType(
            @Param("userId") Long userId,
            @Param("activityType") ActivityType activityType
    );

    //query um die gesamtdistanz zu berechnen pro Aktivitätstyp (achievements)
    @Query("SELECT SUM(a.totalDistance) FROM Activity a " +
            "JOIN a.regularUser ru " +
            "WHERE ru.id = :userId " +
            "AND a.type = :activityType")
    Double getTotalDistanceByUserIdAndType(
            @Param("userId") Long userId,
            @Param("activityType") ActivityType activityType
    );

    //query um die aktivitäten für das jahr zu bekommen (aktivitätsprotokoll)
    @Query("SELECT a FROM Activity a " +
            "WHERE a.userProfile.id = :userProfileId " +
            "AND YEAR(a.date) = :year " )
    List<Activity> findActivitiesByUserProfileAndYear(
            @Param("userProfileId") Long userProfileId,
            @Param("year") int year
    );
}
