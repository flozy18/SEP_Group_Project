package com.example.backend.activity.services;

import com.example.backend.activity.entities.ActivityTrack;
import com.example.backend.activity.entities.ActivityTracks;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ActivityGpxService {

    // erstelle activityTrack objekte
    public List<ActivityTrack> createTrackFromGpx(MultipartFile gpxFile) throws IOException {
        InputStream inputStream = gpxFile.getInputStream();
        ActivityTracks activityTracks = parseGpxFile(inputStream);

        //streame activity track objekte in tracksliste
        return activityTracks.getActivityTracks().stream()
                .map(this::convertToActivityTrack)
                .collect(Collectors.toList());
    }

    // GPX-File parsen mit JAXB
    private ActivityTracks parseGpxFile(InputStream inputStream) throws IOException {
        try {
            //Erstelle JAXB-Context für die ActivityTracks-Klasse
            JAXBContext jaxbContext = JAXBContext.newInstance(ActivityTracks.class);

            //Unmarshaller für das Parsen
            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();

            //Parse die GPX-Datei und erhalte das ActivityTracks-Objekt
            return (ActivityTracks) unmarshaller.unmarshal(inputStream);
        } catch (JAXBException e) {
            log.error("Error parsing GPX file", e);
            throw new IOException("Failed to parse GPX file", e);
        }
    }

    //tracks konvertieren
    private ActivityTrack convertToActivityTrack(ActivityTrack activityTrack) {
        return ActivityTrack.builder()
                .latitude(activityTrack.getLatitude())
                .longitude(activityTrack.getLongitude())
                .height(activityTrack.getHeight())
                .timestamp(activityTrack.getTimestamp())
                .build();
    }
}

