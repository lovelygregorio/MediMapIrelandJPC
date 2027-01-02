package com.example.medimapirelandjpc.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

// Reusable photo picker for healthcare facility images
@Composable
fun ShowPhotoPicker(
    selectedImageUri: Uri?,
    existingImageUrl: String,
    onPhotoUriChanged: (Uri) -> Unit
) {

    // Launch the Android photo picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->

        uri?.let {
            onPhotoUriChanged(it)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // Display selected or existing image
        if (selectedImageUri != null ||
            existingImageUrl.isNotBlank()
        ) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                )
            ) {

                AsyncImage(
                    model = selectedImageUri ?: existingImageUrl,
                    contentDescription = "Healthcare facility image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
            }
        }

        // Select an image from the gallery
        OutlinedButton(
            onClick = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                if (selectedImageUri != null ||
                    existingImageUrl.isNotBlank()
                )
                    "Change Image"
                else
                    "Choose Image"
            )
        }
    }
}