package com.example.backend.gpxPoint.services;

import com.example.backend.activity.entities.GpxPoint;
import com.example.backend.activity.repositories.GpxPointRepository;
import com.example.backend.gpxPoint.dtos.GpxPointPhotoResponse;
import com.example.backend.gpxPoint.dtos.SelectGpxPointResponse;
import com.example.backend.gpxPoint.entities.GpxPointPhoto;
import com.example.backend.gpxPoint.repositories.GpxPointPhotoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GpxPointPhotoService {

    private final GpxPointPhotoRepository gpxPointPhotoRepository;
    private final GpxPointRepository gpxPointRepository;

    @Autowired
    public GpxPointPhotoService(GpxPointPhotoRepository gpxPointPhotoRepository, GpxPointRepository gpxPointRepository) {
        this.gpxPointPhotoRepository = gpxPointPhotoRepository;
        this.gpxPointRepository = gpxPointRepository;
    }

    public GpxPointPhotoResponse getGpxPointPhoto(long gpxPointId) {
        GpxPointPhoto gpxPointPhoto = gpxPointPhotoRepository.findByGpxPointId(gpxPointId);

        if (gpxPointPhoto == null) {
            return null;
        }

        String photoBase64 = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(gpxPointPhoto.getPhoto());

        GpxPointPhotoResponse gpxPointPhotoResponse = GpxPointPhotoResponse.builder()
                        .id(gpxPointPhoto.getId())
                        .photo(photoBase64)
                        .caption(gpxPointPhoto.getCaption())
                        .gpxPointId(gpxPointId)
                        .build();

        return gpxPointPhotoResponse;
    }

    @Transactional
    public void deleteGpxPointPhoto(long gpxPointId) {
        gpxPointPhotoRepository.deleteByGpxPointId(gpxPointId);
    }

    @Transactional
    public void deleteGpxPointPhotoCaption(long gpxPointId) {
        GpxPointPhoto gpxPointPhoto = gpxPointPhotoRepository.findByGpxPointId(gpxPointId);
        gpxPointPhoto.setCaption(null);
        gpxPointPhotoRepository.save(gpxPointPhoto);
    }

    public void uploadGpxPointPhoto(long gpxPointId, byte[] photo, String caption) {
        GpxPoint gpxPoint = gpxPointRepository.findById(gpxPointId).get();

        GpxPointPhoto gpxPointPhoto = new GpxPointPhoto();
        gpxPointPhoto.setGpxPoint(gpxPoint);
        gpxPointPhoto.setPhoto(photo);
        gpxPointPhoto.setCaption(caption);

        gpxPointPhotoRepository.save(gpxPointPhoto);
    }

    public List<SelectGpxPointResponse> getGpxPoints(long activityId) {
        List<GpxPoint> gpxPoints = gpxPointRepository.findAllByActivityId(activityId);
        List<Long> gpxPointIdsWithPhotos = gpxPointPhotoRepository.findAllGpxPointIds();
        List<Long> gpxPointIdsWithCaptions = gpxPointPhotoRepository.findIdsWithCaption();

        List<SelectGpxPointResponse> selectGpxPointResponses = gpxPoints.stream()
                .map(gpxPoint -> SelectGpxPointResponse.builder()
                        .id(gpxPoint.getId())
                        .latitude(gpxPoint.getLatitude())
                        .longitude(gpxPoint.getLongitude())
                        .hasPhoto(gpxPointIdsWithPhotos.contains(gpxPoint.getId()))
                        .hasCaption(gpxPointIdsWithCaptions.contains(gpxPoint.getId()))
                        .build())
                .collect(Collectors.toList());

        return selectGpxPointResponses;
    }

    public List<GpxPointPhotoResponse> getGpxPointPhotos(long activityId) {
        List<GpxPointPhoto> gpxPointPhotos = gpxPointPhotoRepository.findAllByActivityId(activityId);
        List<GpxPointPhotoResponse> gpxPointPhotoResponses = new ArrayList<>();

        for(GpxPointPhoto gpxPointPhoto : gpxPointPhotos) {
            GpxPointPhotoResponse gpxPointPhotoResponse = this.getGpxPointPhoto(gpxPointPhoto.getGpxPoint().getId());
            if(gpxPointPhotoResponse != null) {
                gpxPointPhotoResponses.add(gpxPointPhotoResponse);
            }
        }

        return gpxPointPhotoResponses;
    }
}
