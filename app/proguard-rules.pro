# BIT101-Android release 混淆/压缩保留规则（R8 full mode）
#
# 原则：只保留「靠字符串/反射/注解按名字访问」的入口，普通业务类一律交给 R8 压缩混淆。
# 每次改动后必须真机冒烟（启动、课表、DDL、一卡通/图书馆、座位、设置、小组件）+ 保留 mapping.txt。

# ── 通用属性 ───────────────────────────────────────────────────────────────
# Retrofit/Gson 需要泛型签名与运行时注解；异常栈保留行号。
-keepattributes Signature,InnerClasses,EnclosingMethod
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations
-keepattributes AnnotationDefault,Exceptions,SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ── 项目 API/模型层（Retrofit + Gson 按字段名反射映射）──────────────────────
# cn.bit101.api 下是 Retrofit 接口与 Gson 模型（@SerializedName / 服务端字段名），
# 字段名被改名会导致 JSON 解析静默变 null。
-keep class cn.bit101.api.** { *; }

# ── Gson TypeToken 匿名子类（所有库通用）────────────────────────────────────
# cookie-store 的 SharedPreferencesCookieStore 内部用 `object : TypeToken<List<Cookie>>() {}`
# 读写 cookie；R8 抹掉匿名子类的泛型父类签名后，Gson 会抛
# 「TypeToken must be created with a type argument ... make sure that generic signatures are preserved」。
# 真机已踩：漏这条时座位/一卡通/空教室/动态/自习全挂。
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken { *; }

# ── cookie-store（内部 Gson + SharedPreferences 持久化，按类反射）──────────
-keep class net.gotev.cookiestore.** { *; }
-dontwarn net.gotev.cookiestore.**

# ── @Keep / Room 实体 ───────────────────────────────────────────────────────
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers,allowobfuscation class * {
    @androidx.annotation.Keep <fields>;
    @androidx.annotation.Keep <methods>;
}
# Room 的 consumer 规则已保 @Entity/@Dao/@Database，这里对实体字段再兜底一层。
-keep @androidx.room.Entity class * { *; }

# ── 枚举 / Parcelable（AGP 默认规则已含，显式保留防止 full mode 差异）───────
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

# ── 友盟 SDK（内含 JNI spy / 反射初始化，APM 自带 proguard.txt 只保了部分包）──
# 包：com.umeng.* / com.efs.*（APM 原生崩溃）/ org.repackage.*（内部 repackage）
-keep class com.umeng.** { *; }
-keep class com.efs.** { *; }
-keep class org.repackage.** { *; }
-dontwarn com.umeng.**
-dontwarn com.efs.**
-dontwarn org.repackage.**
-dontwarn com.uc.**

# ── Conscrypt（JCA Provider，按类名注册）────────────────────────────────────
-keep class org.conscrypt.** { *; }
-dontwarn org.conscrypt.**

# ── Tink（androidx.security-crypto 内部）编译期注解/可选后端，运行时不存在 ────
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
