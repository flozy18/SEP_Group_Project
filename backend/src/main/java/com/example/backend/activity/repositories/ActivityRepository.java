package com.example.backend.activity.repositories;

import com.example.backend.activity.entities.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {

    List<Activity> findActivityByNameContainingIgnoreCase(String activityName);

    Activity findActivityByName(String activityName);

    Activity findActivityById(Long id);

    boolean existsByName(String activityName);

    List<Activity> getActivitiesByRegularUserId(Long userId);
}

