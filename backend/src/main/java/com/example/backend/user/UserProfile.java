package sepmove.user;

import jakarta.persistence.*;
import org.hibernate.mapping.Join;
import sepmove.activity.ActivitySummary;
import sepmove.activity.ActivityTrack;

import java.util.ArrayList;
import java.util.List;

public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "activity_summary_id")
    private ActivitySummary activitySummary;

    @OneToMany(mappedBy = "userProfile", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ActivityTrack> activityTrack = new ArrayList<>();

}
