# ShopZen Production ProGuard & R8 Optimization Rules

# Retain generic signatures, source file line numbers, and annotations for deobfuscated crash traces
-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*, SourceFile, LineNumberTable

# Room Database persistence rules
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class com.barakwebsoft.shopzen.data.local.entity.** { *; }
-keepclassmembers class com.barakwebsoft.shopzen.data.local.dao.** { *; }

# Domain models & billing contracts
-keep class com.barakwebsoft.shopzen.domain.model.** { *; }
-keep class com.barakwebsoft.shopzen.core.billing.** { *; }

# Google Mobile Ads (AdMob) & UMP Consent SDK
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.android.gms.internal.ads.** { *; }
-keep class com.google.android.ump.** { *; }

# Google Play Billing Library
-keep class com.android.billingclient.api.** { *; }

# ViewModel reflection & initialization
-keepclassmembers class * extends androidx.lifecycle.ViewModel { *; }
