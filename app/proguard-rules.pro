# ===================================================================
# वेद दिनदर्शिका - प्रगत R8 Obfuscation व सुरक्षा नियम
# ===================================================================

# 1. प्रगत कोड ऑब्फस्केशन व पॅकेज फ्लॅटनिंग (Code Obfuscation & Package Flattening)
# सर्व क्लासेसचे पॅकेजेस काढून एकाच रूटमध्ये मिसळून टाकणे, ज्यामुळे रिव्हर्स इंजिनिअरिंग अत्यंत कठीण होते.
-repackageclasses ''
-allowaccessmodification

# फाईलची मूळ नावे लपवून Crashlytics साठी लाईन नंबर्स जतन ठेवणे (Deobfuscated Stack Traces)
-renamesourcefileattribute SourceFile
-keepattributes SourceFile,LineNumberTable,!LocalVariableTable,!LocalVariableTypeTable

# 2. सर्व डीबग व लॉग कॉल्स रिलीझ APK मधून पूर्णपणे काढून टाकणे (Strip all android.util.Log)
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
    public static int wtf(...);
    public static int println(...);
}

# 3. Gson सिरियलायझेशन (केवळ @SerializedName / @Expose फील्ड्स आणि जनरिक सिग्नेचर जतन)
-keepattributes Signature,*Annotation*
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
    @com.google.gson.annotations.Expose <fields>;
}

# 4. Meta Audience Network मधील कंपाईल-ओन्ली Nullsafe अ‍ॅनोटेशन वॉर्निंग टाळणे
-dontwarn com.facebook.infer.annotation.Nullsafe
