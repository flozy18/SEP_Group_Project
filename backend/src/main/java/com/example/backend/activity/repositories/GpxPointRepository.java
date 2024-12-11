package com.example.backend.activity.repositories;

import com.example.backend.activity.entities.GpxPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GpxPointRepository extends JpaRepository<GpxPoint, Long> {
    List<GpxPoint> findByActivityTrackId(Long activityTrackId);

    @Query("SELECT DISTINCT gp FROM GpxPoint gp " +
            "JOIN gp.activityTrack at " +
            "JOIN at.activity a " +
            "WHERE a.id = :activityId")
    List<GpxPoint> findAllByActivityId(@Param("activityId") Long activityId);
}
