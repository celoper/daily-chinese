# Glance builds an ActionCallback from its class name with getDeclaredConstructor().newInstance(),
# so R8 must not strip the no-argument constructor: without this the release widget draws but
# every tap fails with NoSuchMethodException and nothing happens (found on the emulator, not by
# the build).
-keep class * implements androidx.glance.appwidget.action.ActionCallback {
    <init>();
}

# Keep the kotlinx.serialization generated serializers for the vocabulary model.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.dailychineseword.data.**$$serializer { *; }
-keepclassmembers class com.dailychineseword.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.dailychineseword.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}