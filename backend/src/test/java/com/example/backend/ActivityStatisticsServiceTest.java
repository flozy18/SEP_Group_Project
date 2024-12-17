package com.example.backend;

//imports für die zu testenden Klassen und Mockito
import com.example.backend.activity.entities.GpxPoint;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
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

    //Test der GEsamtdauer
    @Test
    public void testCalculateTotalDuration() {
        // Erstelle die Test-GpxPoints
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

        //Liste von Test-GpxPoints erstelllen
        List<GpxPoint> gpxPoints = Arrays.asList(point1, point2);

        // Mocke findAll von GpxPointRepository wie in getStartDate
        when(gpxPointRepository.findAll()).thenReturn(gpxPoints);

        //Teste die calculateTotalDuration-Methode des Services
        long totalDuration = activityStatisticsService.calculateTotalDuration(gpxPoints);

        //10 Minuten dauer werden erwartet (600 Sekunden)
        assertEquals(600, totalDuration);
    }

    //Test der Gesamtdistanz
    @Test
    public void testCalculateDistance() {
        // Erstelle Test-GpxPoints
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

        // Liste der Test-GpxPoints
        List<GpxPoint> gpxPoints = Arrays.asList(point1, point2);

        //waypoints erstellen
        WayPoint start = WayPoint.of(point1.getLatitude(), point1.getLongitude());
        WayPoint end = WayPoint.of(point2.getLatitude(), point2.getLongitude());

        //normale Berechnung der Distanz (ohne Mocks)
        double totalDistance = activityStatisticsService.calculateDistance(gpxPoints);

        //Berechnete Distanz größer 0?
        assertTrue(totalDistance > 0, "Die berechnete Distanz sollte größer als 0 sein.");
    }
}