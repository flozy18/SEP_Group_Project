package com.example.backend.activity.repositories;

import com.example.backend.activity.entities.GpxPoint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GpxPointRepository extends JpaRepository<GpxPoint, Long> {
    List<GpxPoint> findByActivityTrackId(Long activityTrackId);
}
