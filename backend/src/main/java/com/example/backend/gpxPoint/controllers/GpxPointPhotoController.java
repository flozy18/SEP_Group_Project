package com.example.backend.gpxPoint.controllers;

import com.example.backend.gpxPoint.dtos.GpxPointPhotoResponse;
import com.example.backend.gpxPoint.dtos.SelectGpxPointResponse;
import com.example.backend.gpxPoint.services.GpxPointPhotoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/gpxPointPhoto")
@CrossOrigin(origins = "http://localhost:4200")
public class GpxPointPhotoController {

    private final GpxPointPhotoService gpxPointPhotoService;

    @Autowired
    public GpxPointPhotoController(GpxPointPhotoService gpxPointPhotoService) {
        this.gpxPointPhotoService = gpxPointPhotoService;
    }

    @GetMapping("/{gpxPointId}/photo")
    public ResponseEntity<GpxPointPhotoResponse> getGpxPointPhoto(@PathVariable long gpxPointId) {
        try {
            GpxPointPhotoResponse response = gpxPointPhotoService.getGpxPointPhoto(gpxPointId);
            return ResponseEntity.ok(response);
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }


    @GetMapping("/{activityId}/photos")
    public ResponseEntity<List<GpxPointPhotoResponse>> getGpxPointPhotos(@PathVariable long activityId) {
        try {
            List<GpxPointPhotoResponse> response = gpxPointPhotoService.getGpxPointPhotos(activityId);
            return ResponseEntity.ok(response);
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/activityTrack/{activityId}/gpxPoints")
    public ResponseEntity<List<SelectGpxPointResponse>> getGpxPoints(@PathVariable long activityId) {
        try {
            List<SelectGpxPointResponse> response = gpxPointPhotoService.getGpxPoints(activityId);
            return ResponseEntity.ok(response);
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{gpxPointId}/photo")
    public ResponseEntity<String> deleteGpxPointPhoto(@PathVariable long gpxPointId) {
        try {
            gpxPointPhotoService.deleteGpxPointPhoto(gpxPointId);
            return ResponseEntity.noContent().build();
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{gpxPointId}/photo/caption")
    public ResponseEntity<String> deleteGpxPointPhotoCaption(@PathVariable long gpxPointId) {
        try {
            gpxPointPhotoService.deleteGpxPointPhotoCaption(gpxPointId);
            return ResponseEntity.noContent().build();
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{gpxPointId}/photo")
    public ResponseEntity<String> uploadGpxPointPhoto(@PathVariable long gpxPointId,
                                                      @RequestParam MultipartFile photo,
                                                      @RequestParam(required = false) String caption) {
        try {
            gpxPointPhotoService.uploadGpxPointPhoto(gpxPointId, photo.getBytes(), caption);
            return ResponseEntity.ok().build();
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }
}
