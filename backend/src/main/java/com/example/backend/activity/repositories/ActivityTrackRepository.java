package com.example.backend.activity.repositories;

import com.example.backend.activity.entities.ActivityTrack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ActivityTrackRepository extends JpaRepository<ActivityTrack, Long> {

}
