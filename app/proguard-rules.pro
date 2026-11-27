# ===================================================================
# वेद दिनदर्शिका - प्रगत R8 / ProGuard Obfuscation व सुरक्षा नियम
# ===================================================================

# 1. प्रगत कोड ऑब्फस्केशन व पॅकेज फ्लॅटनिंग (Code Obfuscation & Package Flattening)
# सर्व क्लासेसचे पॅकेजेस काढून एकाच रूटमध्ये (उदा. a.a, a.b) मिसळून टाकणे, ज्यामुळे रिव्हर्स इंजिनिअरिंग अशक्य होते
-repackageclasses ''
-allowaccessmodification

# फाईलची मूळ नावे (SourceFile names) आणि लाईन नंबर्स काढून टाकणे
-renamesourcefileattribute ""
-keepattributes !SourceFile,!LineNumberTable,!LocalVariableTable,!LocalVariableTypeTable

# डीबग / लॉग कॉल्स स्वयंचलित काढून टाकणे (Strip android.util.Log)
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}

# 2. रूम डेटाबेस (Room Database & Entities)
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keep class * extends androidx.room.migration.Migration
-dontwarn androidx.room.paging.**

# 3. Gson मॉडेल सिरियलायझेशन (Gson Model Classes)
-keepattributes Signature
-keepattributes *Annotation*
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
    @com.google.gson.annotations.Expose <fields>;
}
-keep class com.marathi.vedcalendar.data.model.** { *; }
-keep class com.marathi.vedcalendar.data.local.entity.** { *; }
-keep class com.marathi.vedcalendar.data.datasource.*Item { *; }
-keep class com.marathi.vedcalendar.data.datasource.*Detail { *; }
-keep class com.marathi.vedcalendar.data.datasource.*Rates { *; }
-keep class com.marathi.vedcalendar.data.datasource.*Extras { *; }
-keep class com.marathi.vedcalendar.data.remote.CalendarSyncWorker { *; }

# 4. अँड्रॉइड मूळ घटक (Android Core Components)
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.appwidget.AppWidgetProvider

# 5. गुगल प्ले ॲप अपडेट (In-App Update)
-keep class com.google.android.play.core.** { *; }
-dontwarn com.google.android.play.core.**

# 6. AdMob व Meta Audience Network Mediation Rules
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.ads.mediation.** { *; }
-keep class com.facebook.ads.** { *; }
-dontwarn com.facebook.ads.**
