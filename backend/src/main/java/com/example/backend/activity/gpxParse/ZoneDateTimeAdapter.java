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
    public String marshal(ZonedDateTime v) throws Exception {
        return v.format(DateTimeFormatter.ISO_DATE_TIME);
    }

    /*
// ISO 8601 Format (Standard von ZonedDateTime)
private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE_TIME;

@Override
public ZonedDateTime unmarshal(String v) throws Exception {
    return ZonedDateTime.parse(v, formatter);
}

@Override
public String marshal(ZonedDateTime v) throws Exception {
    return v != null ? v.format(formatter) : null;
}

     */
}
