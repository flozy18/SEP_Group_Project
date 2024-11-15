package com.example.backend.activity.services;

import com.example.backend.activity.dto.ActivityTrackRequest;
import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.entities.ActivityTrack;
import com.example.backend.activity.entities.GpxPoint;
import com.example.backend.activity.repositories.ActivityRepository;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ActivityGpxService {

    private final ActivityRepository activityRepository;

    @Autowired
    public ActivityGpxService(ActivityRepository ActivityRepository) {
        this.activityRepository = ActivityRepository;
    }

    // erstelle activityTrack objekte
    public void createTrackFromGpx(ActivityTrackRequest activityTrackRequest) throws IOException {
        MultipartFile gpxFile = activityTrackRequest.getGpxActivityTrack();
        Long activityId = activityTrackRequest.getActivityId();
        InputStream inputStream = gpxFile.getInputStream();
        ActivityTrack activityTrack = parseGpxFile(inputStream);

        // activität mit id matchen
        Activity activity = getActivityById(activityId);

        //Erstelle die Liste von ActivityTrack-Objekten
        List<GpxPoint> trackList = activityTrack.getGpxPoints().stream()
                .map(this::convertToGpxPoint)// Du kannst hier nach Bedarf umwandeln
                .collect(Collectors.toList());

        // Füge die Liste der Activity hinzu
        activity.getActivityTrack().setGpxPoints(trackList);
        // Die Tracks in das Activity-Objekt setzen

        // Speichere die Activity, die nun auch den activityTrack enthält
        activityRepository.save(activity);
    }

    // GPX-File parsen mit JAXB
    private ActivityTrack parseGpxFile(InputStream inputStream) throws IOException {
        try {
            //Erstelle JAXB-Context für die ActivityTrack-Klasse
            JAXBContext jaxbContext = JAXBContext.newInstance(ActivityTrack.class);
            //Unmarshaller für das Parsen
            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
            //Parse die GPX-Datei und erhalte das ActivityTrack-Objekt

            //methode 1:
            //return (ActivityTrack) unmarshaller.unmarshal(inputStream);

            //alternativ:
            // Deserialisiere das XML und erhalte das ActivityTracks-Objekt
            ActivityTrack activityTrack = (ActivityTrack) unmarshaller.unmarshal(inputStream);
            // Rückgabe der Liste von ActivityTrack-Objekten
            return (ActivityTrack) activityTrack.getGpxPoints();

        } catch (JAXBException e) {
            log.error("Failed to parse GPX file", e);
            throw new IOException("Fehler beim Parsen der GPX-Datei", e);
        }
    }

    // activity anhand von id aufrufen
    private Activity getActivityById(Long activityId) {
        // Verwendet das Repository, um die Activity aus der Datenbank zu holen
        return activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("Activity not found with ID: " + activityId));
    }

    //tracks konvertieren
    private GpxPoint convertToGpxPoint(GpxPoint gpxPoint) {
        return GpxPoint.builder()
                .latitude(gpxPoint.getLatitude())
                .longitude(gpxPoint.getLongitude())
                .elevation(gpxPoint.getElevation())
                .timestamp(gpxPoint.getTimestamp())
                .build();
    }
}
