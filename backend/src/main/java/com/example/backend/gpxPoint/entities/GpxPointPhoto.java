package com.example.backend.gpxPoint.entities;

import com.example.backend.activity.entities.GpxPoint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class GpxPointPhoto {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;
    @Column(nullable = false)
    private byte[] photo;
    private String caption;
    @OneToOne(optional = false)
    private GpxPoint gpxPoint;
}
