package com.example.backend;

//imports für die zu testenden Klassen und Mockito

import com.example.backend.activity.entities.GpxPoint;
import com.example.backend.activity.entities.enums.ActivityType;
import com.example.backend.activity.repositories.ActivityRepository;
import com.example.backend.activity.repositories.GpxPointRepository;
import com.example.backend.activity.services.ActivityStatisticsService;
import io.jenetics.jpx.Length;
import io.jenetics.jpx.WayPoint;
import io.jenetics.jpx.geom.Geoid;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ActivityStatisticsServiceTest {

    private ActivityStatisticsService activityStatisticsService;

    //erstelle Mock-Objekte
    @Mock
    private GpxPointRepository gpxPointRepository;

    @Mock
    private ActivityRepository activityRepository;

    private Geoid geoidMock;

    //vorbereiten vor jedem JUNit Test
    @BeforeEach
    public void setup() {
        // Initialisiere Mocks für die Repositories
        MockitoAnnotations.openMocks(this);

        gpxPointRepository = mock(GpxPointRepository.class);
        activityRepository = mock(ActivityRepository.class);
        geoidMock = mock(Geoid.class);

        // Erstelle die Service-Instanz mit den gemockten Repositories
        activityStatisticsService = new ActivityStatisticsService(gpxPointRepository, activityRepository);

        // Mock die Geoid.distance Methode und gebe ein Length-Objekt zurück
        when(geoidMock.distance(any(), any())).thenReturn(Length.of(1000, Length.Unit.METER)); // Rückgabewert als Length-Objekt (1 km)
    }

    //Test des Datums/Uhrzeit der activity
    @Test
    public void testGetStartDate() {
        // Erstelle einige Test-GpxPoints mit den entsprechenden Daten
        GpxPoint point1 = new GpxPoint();
        point1.setLatitude(52.5200); // Berlin
        point1.setLongitude(13.4050);
        point1.setElevation(1);
        point1.setTimestamp(ZonedDateTime.parse("2024-12-16T10:00:00Z"));

        GpxPoint point2 = new GpxPoint();
        point2.setLatitude(48.8566); // Paris
        point2.setLongitude(2.3522);
        point2.setElevation(2);
        point2.setTimestamp(ZonedDateTime.parse("2024-12-16T10:10:00Z"));

        //Teste eien Liste von GPX-Points
        List<GpxPoint> gpxPoints = Arrays.asList(point1, point2);

        // Mocke findAll von GpxPointRepository
        when(gpxPointRepository.findAll()).thenReturn(gpxPoints);

        //Teste getStartDate von activityStatisticsService
        ZonedDateTime startDate = activityStatisticsService.getStartDate(gpxPoints);

        //Erstelldatum/Startdatum (und Uhrzeit) korrekt?
        assertEquals(ZonedDateTime.parse("2024-12-16T10:00:00Z"), startDate);
    }

    @Test
    public void testCalculateTotalDuration() {
        // Mock-Daten für die  GpxPoints
        GpxPoint point1 = new GpxPoint();
        point1.setLatitude(52.5200); // Berlin
        point1.setLongitude(13.4050);
        point1.setElevation(1);
        point1.setTimestamp(ZonedDateTime.parse("2024-12-16T10:00:00Z"));

        GpxPoint point2 = new GpxPoint();
        point2.setLatitude(48.8566); // Paris
        point2.setLongitude(2.3522);
        point2.setElevation(2);
        point2.setTimestamp(ZonedDateTime.parse("2024-12-16T10:10:00Z"));

        // Erstelle eine Liste von Testdaten
        List<GpxPoint> gpxPoints = Arrays.asList(point1, point2);

        // Mocke das Repository, sodass findAll die Testdaten zurückgibt
        when(gpxPointRepository.findAll()).thenReturn(gpxPoints);

        // Berechne die Gesamtdauer
        long totalDuration = activityStatisticsService.calculateTotalDuration(gpxPoints);

        // Erwartete Gesamtdauer: 10 Minuten (600 Sekunden)
        assertEquals(600, totalDuration);
    }

    @Test
    public void testCalculateDistance() {
        // Erstelle Test-GpxPoints (Mock Daten)
        GpxPoint point1 = new GpxPoint();
        point1.setLatitude(52.5200); // Berlin
        point1.setLongitude(13.4050);
        point1.setElevation(1);
        point1.setTimestamp(ZonedDateTime.parse("2024-12-16T10:00:00Z"));

        GpxPoint point2 = new GpxPoint();
        point2.setLatitude(48.8566); // Paris
        point2.setLongitude(2.3522);
        point2.setElevation(2);
        point2.setTimestamp(ZonedDateTime.parse("2024-12-16T10:10:00Z"));

        // Erstelle eine Liste von Testdaten
        List<GpxPoint> gpxPoints = Arrays.asList(point1, point2);

        // Mocken der Geoid-Distanzberechnung, um immer 1000 Meter zurückzugeben
        WayPoint start = WayPoint.of(point1.getLatitude(), point1.getLongitude());
        WayPoint end = WayPoint.of(point2.getLatitude(), point2.getLongitude());
        when(geoidMock.distance(start, end)).thenReturn(Length.of(1000, Length.Unit.METER)); // 1000 Meter zurückgeben

        // Berechne die Distanz
        double totalDistance = activityStatisticsService.calculateDistance(gpxPoints);

        // Teste, ob die berechnete Distanz den erwarteten Wert hat (Distanz von Berlin nach Paris in Meter)
        assertEquals(879699.3161307422, totalDistance, 0.1); // Toleranz von 0.1 Meter
    }

    @Test
    public void testCalculateElevationDifference() {
        // Mock-Daten für GpxPoints
        GpxPoint point1 = new GpxPoint();
        point1.setLatitude(52.5200); // Berlin
        point1.setLongitude(13.4050);
        point1.setElevation(10); // 10 Meter
        point1.setTimestamp(ZonedDateTime.parse("2024-12-16T10:00:00Z"));

        GpxPoint point2 = new GpxPoint();
        point2.setLatitude(48.8566); // Paris
        point2.setLongitude(2.3522);
        point2.setElevation(50); // 50 Meter
        point2.setTimestamp(ZonedDateTime.parse("2024-12-16T10:10:00Z"));

        // Erstelle eine Liste von Testdaten
        List<GpxPoint> gpxPoints = Arrays.asList(point1, point2);

        // Mocke das Repository, sodass findAll die Testdaten zurückgibt
        when(gpxPointRepository.findAll()).thenReturn(gpxPoints);

        // Berechne den Höherngewinn
        double elevationDifference = activityStatisticsService.calculateElevationDifference(gpxPoints);

        // Erwarteter Höhengewinn: 40 Meter (von 10 meter auf 50 Meter)
        assertEquals(40.0, elevationDifference, 0.1);
    }

    @Test
    public void testCalculateAverageSpeed() {
        // Beispiel für berechnete Gesamtstrecke und -dauer
        double totalDistance = 10000.0; // 10 km
        long totalDuration = 3600; // 1 Stunde in Sekunden

        //mocken von gpx-points bzw. des repositories nicht nötig

        // Teste die Methode calculateAverageSpeed
        double averageSpeed = activityStatisticsService.calculateAverageSpeed(totalDistance, totalDuration);

        // Erwartete durchschnittliche Geschwindigkeit: (10 km / 1 h) = 10 km/h
        assertEquals(10.0, averageSpeed, 0.001);  // Toleranz von 0.001 km/h
    }

    @Test
    public void testCalculateCaloriesBurned() {
        // Erstelle die Test-GpxPoints  (Mock Daten)
        ActivityType activityType = ActivityType.RUNNING;
        long totalDuration = 3600; // 1 Stunde
        double weight = 70.0; // 70 kg

        // da keine GPS daten benötigt werden, bzw die Gesamtdauer genutzt wird, wird kein gemocktes Repository benötigt

        // Berechne die Kalorien
        double caloriesBurned = activityStatisticsService.calculateCaloriesBurned(activityType, totalDuration, weight);

        // Erwartete Kalorien: Laufaktivität mit MET-Wert 8.8
        double expectedCalories = (3600 / 60.0) * (8.8 * 3.5 * 70.0) / 200.0;
        assertEquals(expectedCalories, caloriesBurned, 0.1);
    }

}