package com.example.backend.activity.gpxParse;

import jakarta.xml.bind.annotation.adapters.XmlAdapter;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class ZoneDateTimeAdapter extends XmlAdapter<String, ZonedDateTime> {

    @Override
    public ZonedDateTime unmarshal(String v) throws Exception {
        try {
            return ZonedDateTime.parse(v, DateTimeFormatter.ISO_DATE_TIME);
        } catch (Exception e) {
            throw new Exception("Error unmarshalling ZonedDateTime", e);
        }
    }

    @Override
    public String marshal(ZonedDateTime v) {
        return v.format(DateTimeFormatter.ISO_DATE_TIME);
    }
}
