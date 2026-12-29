# ProGuard / R8 rules for RAKINMOBILE
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class com.rakin.rakinmobile.data.** { *; }
-dontwarn okhttp3.**
-dontwarn javax.annotation.**
