package com.example.labmidexam_smartgeo.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import kotlinx.coroutines.flow.Flow;
import java.util.List;

@Dao
public interface LandmarkDao {

    @Query("SELECT * FROM landmarks WHERE isDeletedLocally = 0 AND isActive = 1 ORDER BY score DESC")
    Flow<List<LandmarkEntity>> getActiveLandmarksFlow();

    @Query("SELECT * FROM landmarks WHERE id = :id")
    LandmarkEntity getLandmarkById(int id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdateLandmarks(List<LandmarkEntity> landmarks);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdate(LandmarkEntity landmark);

    @Query("UPDATE landmarks SET isDeletedLocally = 1 WHERE id = :id")
    int markAsDeletedLocally(int id);

    @Query("DELETE FROM landmarks")
    int clearAll();
}
