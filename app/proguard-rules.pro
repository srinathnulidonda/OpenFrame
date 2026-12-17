# app/proguard-rules.pro
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-keep @kotlinx.serialization.Serializable class app.openframe.** { *; }