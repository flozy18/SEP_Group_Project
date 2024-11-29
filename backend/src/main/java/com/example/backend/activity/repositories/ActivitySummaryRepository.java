package com.example.backend.activity.repositories;

import com.example.backend.activity.entities.ActivitySummary;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivitySummaryRepository extends JpaRepository<ActivitySummary, Long> {

}

