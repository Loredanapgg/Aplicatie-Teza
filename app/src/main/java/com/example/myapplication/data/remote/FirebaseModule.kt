package com.example.myapplication.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

object FirebaseModule {
    private const val DATABASE_URL = "https://fitai-coach-245af-default-rtdb.europe-west1.firebasedatabase.app"

    val auth: FirebaseAuth = FirebaseAuth.getInstance()
    val database: FirebaseDatabase = FirebaseDatabase.getInstance(DATABASE_URL)
}
