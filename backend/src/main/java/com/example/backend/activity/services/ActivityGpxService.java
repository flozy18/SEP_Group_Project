package com.example.backend.activity.services;

import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.entities.ActivityTrack;
import com.example.backend.activity.entities.GpxPoint;
import com.example.backend.activity.gpxParse.GpxParseResult;
import com.example.backend.activity.gpxParse.ParsedGpxPoint;
import com.example.backend.activity.gpxParse.Track;
import com.example.backend.activity.gpxParse.TrackSegment;
import com.example.backend.activity.repositories.ActivityRepository;
import com.example.backend.activity.repositories.ActivityTrackRepository;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.user.repositories.UserAccountRepository;
import jakarta.transaction.Transactional;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;

@Service
@Slf4j
@Transactional
public class ActivityGpxService {

    private final ActivityRepository activityRepository;
    private final ActivityTrackRepository activityTrackRepository;
    private final ActivityStatisticsService activityStatisticsService;
    private final UserAccountRepository userAccountRepository;

    @Autowired
    public ActivityGpxService(ActivityRepository activityRepository, ActivityTrackRepository activityTrackRepository, ActivityStatisticsService activityStatisticsService, UserAccountRepository userAccountRepository) {
        this.activityRepository = activityRepository;
        this.activityTrackRepository = activityTrackRepository;
        this.activityStatisticsService = activityStatisticsService;
        this.userAccountRepository = userAccountRepository;
    }

    // erstelle activityTrack objekte
    @Transactional
    public void createTrackFromGpx(Long userId, Long activityId, MultipartFile gpxTrack) throws Exception {
        log.debug("Start processing GPX upload for activityId: {}", activityId);

        //methode aufrufen für parsen
        InputStream inputStream = gpxTrack.getInputStream();
        GpxParseResult parsedGpx = parseGpxFile(inputStream);
        log.debug("GPX file parsed: {}", parsedGpx);

        //methode aufrufen für activityobjekt
        ActivityTrack activityTrack = convertToActivityTrack(parsedGpx);
        log.debug("ActivityTrack converted: {}", activityTrack);

        //Aktivität mit id suchen und verknüpfen
        Activity activity = activityRepository.findActivityById(activityId);
        log.debug("Found activity: {}", activity);
        activityTrack.setActivity(activity);

        activityTrackRepository.save(activityTrack);
        log.debug("ActivityTrack saved with activity: {}", activityTrack);

        UserAccount userAccount = userAccountRepository.findUserAccountById(userId);
        double userWeight = userAccount.getUserProfile().getWeight();
        activityStatisticsService.calculateAndSaveStatistics(activityId, activityTrack, userWeight);
    }

    // GPX-File parsen mit JAXB

    public GpxParseResult parseGpxFile(InputStream inputStream) throws IOException {
        try {
            log.debug("Parsing GPX file...");
            JAXBContext jaxbContext = JAXBContext.newInstance(GpxParseResult.class);
            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
            // Deserialisiere das XML und erhalte das ActivityTracks-Objekt
            //ActivityTrack activityTrack = (ActivityTrack) unmarshaller.unmarshal(inputStream);

            // Rückgabe der Liste von ActivityTrack-Objekten
            return (GpxParseResult) unmarshaller.unmarshal(inputStream);

        } catch (JAXBException e) {
            log.error("Failed to parse GPX file", e);
            throw new IOException("Fehler beim Parsen der GPX-Datei", e);
        }
    }

    public ActivityTrack convertToActivityTrack(GpxParseResult parsedGpx) {
        // Neue ActivityTrack-Entität erstellen
        ActivityTrack activityTrack = new ActivityTrack();
        activityTrack.setGpxPoints(new ArrayList<>());

        // GPX-Daten in GpxPoint-Datenbank-Objekte konvertieren
        for (Track track : parsedGpx.getTracks()) {
            for (TrackSegment segment : track.getSegments()) {
                for (ParsedGpxPoint parsedPoint : segment.getPoints()) {
                    GpxPoint gpxPoint = new GpxPoint();
                    gpxPoint.setLatitude(parsedPoint.getLatitude());
                    gpxPoint.setLongitude(parsedPoint.getLongitude());
                    gpxPoint.setElevation(parsedPoint.getElevation());
                    gpxPoint.setTimestamp(parsedPoint.getTimestamp());
                    // Setze ActivityTrack auf den GpxPoint
                    gpxPoint.setActivityTrack(activityTrack);
                    /*
                    for (GpxPoint point : gpxPoints) {
                        point.setActivityTrack(activityTrack);
                    }
                    */
                    activityTrack.getGpxPoints().add(gpxPoint);
                    log.debug("Added GpxPoint: {}", gpxPoint);
                }
            }
        }
        return activityTrack;
    }
}
