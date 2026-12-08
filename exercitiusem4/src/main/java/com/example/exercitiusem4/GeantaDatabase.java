package com.example.exercitiusem4;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {Geanta.class}, version = 1)
public abstract class GeantaDatabase extends RoomDatabase {
    public abstract GeantaDAO geantaDAO();
}

