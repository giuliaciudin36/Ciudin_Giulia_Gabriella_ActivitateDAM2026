package com.example.exercitiusem4;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface GeantaDAO {

    @Insert
    void insertGeanta(Geanta geanta);

    @Query("SELECT * FROM Geanta")
    List<Geanta> getAllGenti();
    @Query("SELECT * FROM Geanta WHERE brand LIKE '%' || :brand || '%'")
    List<Geanta> getGentiDupaBrand(String brand);

    @Update
    void update(Geanta geanta);

    @Delete
    void delete(Geanta geanta);
}
