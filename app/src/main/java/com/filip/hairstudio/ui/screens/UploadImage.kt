package com.filip.hairstudio.utils

import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

fun uploadProfilePhoto(
    uri: Uri,
    userId: String,
    storage: FirebaseStorage,
    db: FirebaseFirestore,
    onDone: (String) -> Unit
) {
    val ref = storage.reference.child("profile_photos/$userId.jpg")

    ref.putFile(uri)
        .addOnSuccessListener {
            ref.downloadUrl.addOnSuccessListener { downloadUrl ->
                val url = downloadUrl.toString()

                db.collection("users")
                    .document(userId)
                    .update("photoUrl", url)
                    .addOnSuccessListener {
                        onDone(url)
                    }
            }
        }
}
