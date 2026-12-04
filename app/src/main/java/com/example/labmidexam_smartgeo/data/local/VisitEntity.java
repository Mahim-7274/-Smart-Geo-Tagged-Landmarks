package com.example.labmidexam_smartgeo.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "visits")
public class VisitEntity {
    @PrimaryKey(autoGenerate = true)
    public long localId;
    public Integer jobId;
    public int landmarkId;
    public String landmarkTitle;
    public double userLat;
    public double userLon;
    public long timestamp;
    public Double distance;
    public String status;
    public String errorMessage;

    public VisitEntity(long localId, Integer jobId, int landmarkId, String landmarkTitle, double userLat, double userLon, long timestamp, Double distance, String status, String errorMessage) {
        this.localId = localId;
        this.jobId = jobId;
        this.landmarkId = landmarkId;
        this.landmarkTitle = landmarkTitle;
        this.userLat = userLat;
        this.userLon = userLon;
        this.timestamp = timestamp;
        this.distance = distance;
        this.status = status;
        this.errorMessage = errorMessage;
    }
}
