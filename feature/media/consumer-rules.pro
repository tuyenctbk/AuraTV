# Consumer ProGuard rules for :feature:media
# Media3 bundles its own optimal consumer rules. Keep only reflection-accessed SMBJ auth/crypto classes.
-keep class com.hierynomus.smbj.auth.** { *; }
-keep class com.hierynomus.security.jce.** { *; }
-dontwarn com.hierynomus.**
-dontwarn org.bouncycastle.**
-dontwarn javax.naming.**
-dontwarn javax.el.**
-dontwarn java.lang.management.**
