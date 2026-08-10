# Add project specific ProGuard rules here.
# Keep Firebase model classes
-keepclassmembers class com.home.app.feature.electricitybill.data.model.** {
    *;
}

# Keep Google Drive API classes
-keep class com.google.api.services.drive.** { *; }
-keep class com.google.api.client.** { *; }

# Keep ML Kit classes
-keep class com.google.mlkit.** { *; }
