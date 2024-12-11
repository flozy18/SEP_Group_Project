package com.example.backend.gpxPoint.repositories;

import com.example.backend.gpxPoint.entities.GpxPointPhoto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface GpxPointPhotoRepository extends JpaRepository<GpxPointPhoto, Long> {
    
    @Query("SELECT p FROM GpxPointPhoto p WHERE p.gpxPoint.id = :gpxPointId")
    GpxPointPhoto findByGpxPointId(@Param("gpxPointId") long gpxPointId);

    @Modifying
    @Transactional
    @Query("DELETE FROM GpxPointPhoto p WHERE p.gpxPoint.id = :gpxPointId")
    void deleteByGpxPointId(@Param("gpxPointId") long gpxPointId);

    @Query("SELECT p.gpxPoint.id FROM GpxPointPhoto p")
    List<Long> findAllGpxPointIds();

    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN TRUE ELSE FALSE END " +
            "FROM GpxPointPhoto p " +
            "WHERE p.gpxPoint.id = :gpxPointId")
    boolean existsByGpxPointId(@Param("gpxPointId") Long gpxPointId);

    @Query("SELECT DISTINCT p.gpxPoint.id " +
            "FROM GpxPointPhoto p " +
            "WHERE p.caption IS NOT NULL")
    List<Long> findIdsWithCaption();

    @Query("SELECT DISTINCT p FROM GpxPointPhoto p " +
            "JOIN p.gpxPoint gp " +
            "JOIN gp.activityTrack at " +
            "JOIN at.activity a " +
            "WHERE a.id = :activityId")
    List<GpxPointPhoto> findAllByActivityId(@Param("activityId") Long activityId);
}
