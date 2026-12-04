package com.example.labmidexam_smartgeo.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "landmarks")
public class LandmarkEntity {
    @PrimaryKey
    public int id;

    @NonNull
    public String title;

    public double lat;
    public double lon;
    public String image;
    public int isActive;
    public int visitCount;
    public double avgDistance;
    public double score;
    public boolean isDeletedLocally;

    public LandmarkEntity(int id, String title, double lat, double lon, String image, int isActive, int visitCount, double avgDistance, double score, boolean isDeletedLocally) {
        this.id = id;
        this.title = title != null ? title : "Untitled Landmark";
        this.lat = lat;
        this.lon = lon;
        this.image = image;
        this.isActive = isActive;
        this.visitCount = visitCount;
        this.avgDistance = avgDistance;
        this.score = score;
        this.isDeletedLocally = isDeletedLocally;
    }
}
