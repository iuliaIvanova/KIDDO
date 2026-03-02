package com.example.parentingsupport

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

object LoginLogger {

    fun logLoginEvent() {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val db = FirebaseFirestore.getInstance()


        val event = hashMapOf(
            "uid" to user.uid,
            "email" to (user.email ?: ""),
            "timestamp" to FieldValue.serverTimestamp(),
            "platform" to "android"
        )

        db.collection("login_events")
            .add(event)
            .addOnSuccessListener {
                println("Login event saved")
            }
            .addOnFailureListener { e ->
                println("Error saving login event: ${e.message}")
            }
    }
}