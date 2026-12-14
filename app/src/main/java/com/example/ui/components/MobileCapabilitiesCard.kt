package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.platform.DeepLinkRouter
import com.example.platform.DeepLinkTarget
import com.example.platform.MediaFileHelper
import com.example.platform.NotificationHelper
import com.example.platform.PickedMediaPayload
import com.example.ui.AppUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MobileCapabilitiesCard(
    state: AppUiState,
    onMediaPicked: (PickedMediaPayload) -> Unit,
    onMediaError: (String) -> Unit,
    onDeepLinkTrigger: (DeepLinkTarget) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var notificationStatus by remember {
        mutableStateOf(
            if (NotificationHelper.hasNotificationPermission(context)) "Notifications enabled"
            else "Notification permission not granted"
        )
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val capturedUri = pendingCameraUri
        if (success && capturedUri != null) {
            MediaFileHelper.readValidatedMedia(context, capturedUri)
                .onSuccess(onMediaPicked)
                .onFailure { onMediaError(it.localizedMessage ?: "Failed to read captured photo.") }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            val uri = MediaFileHelper.createCameraCaptureUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            onMediaError("Camera permission was denied. You can still pick photos with Photo Picker.")
        }
    }

    // Play Policy compliant zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            MediaFileHelper.readValidatedMedia(context, uri)
                .onSuccess(onMediaPicked)
                .onFailure { onMediaError(it.localizedMessage ?: "Failed to read selected photo.") }
        }
    }

    // Play Policy compliant zero-permission Storage Access Framework document picker
    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            MediaFileHelper.readValidatedMedia(context, uri)
                .onSuccess(onMediaPicked)
                .onFailure { onMediaError(it.localizedMessage ?: "Failed to read selected document.") }
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            val sent = NotificationHelper.showNotification(
                context = context,
                title = "${state.branding.brandName} Reminder",
                body = "Your daily study streak is waiting! Tap to open your AI Tutor.",
                deepLinkUri = "bharatiyashiksha://tutor",
            )
            notificationStatus = if (sent) "Study alert sent to notification shade" else "Enabled"
        } else {
            notificationStatus = "Notification permission denied"
        }
    }

    AppleCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Native Mobile Capabilities",
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Camera capture, zero-permission Photo & PDF uploads to Supabase Storage, native notifications, and deep links.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(14.dp))

        // Camera + Photo Picker + PDF Document Upload
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AppleSecondaryButton(
                text = "Camera",
                leadingIcon = Icons.Rounded.CameraAlt,
                onClick = {
                    val hasCam = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA,
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasCam) {
                        val uri = MediaFileHelper.createCameraCaptureUri(context)
                        pendingCameraUri = uri
                        takePictureLauncher.launch(uri)
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                modifier = Modifier.weight(1f),
                testTagName = "native_camera_button",
            )
            AppleSecondaryButton(
                text = "Photo",
                leadingIcon = Icons.Rounded.PhotoLibrary,
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.weight(1f),
                testTagName = "native_photo_picker_button",
            )
        }

        Spacer(Modifier.height(10.dp))

        AppleSecondaryButton(
            text = if (state.isUploadingMedia) "Uploading to Supabase..." else "Upload Assignment PDF / File",
            leadingIcon = Icons.Rounded.UploadFile,
            enabled = !state.isUploadingMedia,
            onClick = {
                documentPickerLauncher.launch(arrayOf("application/pdf", "image/*"))
            },
            modifier = Modifier.fillMaxWidth(),
            testTagName = "native_file_upload_button",
        )

        if (state.lastPickedMediaUri != null) {
            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AsyncImage(
                    model = state.lastPickedMediaUri,
                    contentDescription = "Selected media preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp)),
                )
                Text(
                    text = "Latest local capture/file attached",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (!state.mediaUploadMessage.isNullOrBlank()) {
            Spacer(Modifier.height(10.dp))
            InlineMessageBanner(
                message = state.mediaUploadMessage,
                isError = state.mediaUploadIsError,
            )
        }

        Spacer(Modifier.height(16.dp))

        // Native Push / Local Study Reminder Notification
        ApplePrimaryButton(
            text = "Send Study Reminder Notification",
            leadingIcon = Icons.Rounded.NotificationsActive,
            useSecondaryInk = true,
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !NotificationHelper.hasNotificationPermission(context)
                ) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    val sent = NotificationHelper.showNotification(
                        context = context,
                        title = "${state.branding.brandName} Live Alert",
                        body = "Tap to jump straight into your AI Study Tutor via deep link.",
                        deepLinkUri = "bharatiyashiksha://tutor",
                    )
                    notificationStatus = if (sent) "Notification posted!" else "Check device notification settings"
                }
            },
            modifier = Modifier.fillMaxWidth(),
            testTagName = "native_notification_button",
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = notificationStatus,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(14.dp))

        // Deep Link Quick Verification Chips
        Text(
            text = "Deep Links (bharatiyashiksha:// & https://)",
            style = MaterialTheme.typography.labelMedium,
        )
        Spacer(Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(
                onClick = {
                    DeepLinkRouter.parseUrl("bharatiyashiksha://tutor")?.let(onDeepLinkTrigger)
                },
                label = { Text("bharatiyashiksha://tutor") },
                leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("deeplink_tutor_chip"),
            )
            AssistChip(
                onClick = {
                    DeepLinkRouter.parseUrl("https://bharatiyashiksha.in/explore")?.let(onDeepLinkTrigger)
                },
                label = { Text("Catalog Link") },
                leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(16.dp)) },
            )
        }
    }
}
