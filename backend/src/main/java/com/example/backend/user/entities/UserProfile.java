package com.example.backend.user.entities;

import com.example.backend.activity.entities.ActivitySummary;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Entity
@Data
@Getter
@Setter
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(mappedBy = "userProfile")
    private UserAccount userAccount;

    @OneToOne
    @JoinColumn(name = "activity_summary_id", referencedColumnName = "id")
    private ActivitySummary activitySummary; //falls der User ein admin ist, ist das einfach null
}
