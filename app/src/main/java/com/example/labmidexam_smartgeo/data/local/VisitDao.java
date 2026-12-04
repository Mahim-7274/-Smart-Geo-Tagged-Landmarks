package com.example.labmidexam_smartgeo.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import kotlinx.coroutines.flow.Flow;
import java.util.List;

@Dao
public interface VisitDao {

    @Query("SELECT * FROM visits ORDER BY timestamp DESC")
    Flow<List<VisitEntity>> getAllVisitsFlow();

    @Query("SELECT * FROM visits WHERE status IN ('QUEUED_OFFLINE', 'PENDING')")
    List<VisitEntity> getPendingOrQueuedVisits();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertVisit(VisitEntity visit);

    @Update
    int updateVisit(VisitEntity visit);

    @Query("SELECT * FROM visits WHERE localId = :localId")
    VisitEntity getVisitByLocalId(long localId);
}
