# Purrsi Lite — R8 rules
#
# Written before the first release rather than after the first crash. Three sections: what R8 must keep because
# the platform looks it up by name, what it must not warn about, and what the lite design lets it delete.

# ── the platform reflects on these ────────────────────────────────────────────────────────────────────────────────
# Activities, services, receivers and providers listed in the manifest are kept by AAPT2's generated rules; keep
# only the names (not the bodies) of anything reached through a string.
-keepnames class * extends android.app.Activity
-keepnames class * extends android.app.Service
-keepnames class * extends android.content.BroadcastReceiver

# ViewBinding classes are generated and referenced directly — nothing to keep. Layout inflation by name
# (LayoutInflater.inflate with a stored R.layout id) is already AAPT2-safe.

# ── coroutines ────────────────────────────────────────────────────────────────────────────────────────────────────
# ServiceLoader-discovered dispatcher providers and any registered exception handler.
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory
-keep class * implements kotlinx.coroutines.CoroutineExceptionHandler { <init>(); }

# ── okhttp / okio ─────────────────────────────────────────────────────────────────────────────────────────────────
# OkHttp reflects on platform TLS providers and warns about the ones we do not ship.
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# ── what this build lets R8 delete ────────────────────────────────────────────────────────────────────────────────
# No reflection over app code (no DI, no serialization library, no annotation processor output), so the default
# rules can shrink and optimize freely. If a future change introduces reflection it must add an explicit -keep
# here — that is a deliberate one-line cost, not a blanket `-keep class com.purrsi.** { *; }`.
-allowaccessmodification
-repackageclasses
