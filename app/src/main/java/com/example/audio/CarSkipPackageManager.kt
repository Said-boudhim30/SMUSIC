package com.example.audio

import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.ChangedPackages
import android.content.pm.FeatureInfo
import android.content.pm.InstrumentationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.content.pm.PermissionGroupInfo
import android.content.pm.PermissionInfo
import android.content.pm.ProviderInfo
import android.content.pm.ResolveInfo
import android.content.pm.ServiceInfo
import android.content.pm.SharedLibraryInfo
import android.content.pm.VersionedPackage
import android.content.res.Resources
import android.content.res.XmlResourceParser
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.UserHandle
import androidx.annotation.RequiresApi

/**
 * Returns a [Context] for `MediaSession.Builder` that skips Media3's
 * `AndroidAutoConnectionStateObserver` content-provider query on devices where
 * `androidx.car.app.connection` is not installed.
 *
 * When Android Auto is installed, the original [Context] is returned untouched so
 * full Android Auto companion detection works normally. When it is absent,
 * wrapping [PackageManager.hasSystemFeature] for [PackageManager.FEATURE_AUTOMOTIVE]
 * prevents `ActivityThread` from logging `Failed to find provider info for androidx.car.app.connection`.
 */
internal fun Context.createMediaSessionSafeContext(): Context {
    val appContext = applicationContext ?: this
    val hasAndroidAutoProvider = runCatching {
        appContext.packageManager.resolveContentProvider("androidx.car.app.connection", 0) != null
    }.getOrDefault(false)

    if (hasAndroidAutoProvider) {
        return this
    }

    val safePm = CarSkipPackageManager(appContext.packageManager)
    return object : ContextWrapper(appContext) {
        override fun getApplicationContext(): Context = this
        override fun getPackageManager(): PackageManager = safePm
    }
}

@Suppress("OVERRIDE_DEPRECATION", "DEPRECATION")
private class CarSkipPackageManager(
    private val base: PackageManager
) : PackageManager() {

    override fun hasSystemFeature(featureName: String): Boolean {
        if (featureName == FEATURE_AUTOMOTIVE) return true
        return base.hasSystemFeature(featureName)
    }

    override fun hasSystemFeature(featureName: String, version: Int): Boolean {
        if (featureName == FEATURE_AUTOMOTIVE) return true
        return base.hasSystemFeature(featureName, version)
    }

    override fun addPackageToPreferred(packageName: String) =
        base.addPackageToPreferred(packageName)

    override fun addPermission(info: PermissionInfo): Boolean =
        base.addPermission(info)

    override fun addPermissionAsync(info: PermissionInfo): Boolean =
        base.addPermissionAsync(info)

    override fun addPreferredActivity(
        filter: IntentFilter,
        match: Int,
        set: Array<ComponentName>?,
        activity: ComponentName
    ) = base.addPreferredActivity(filter, match, set, activity)

    @RequiresApi(Build.VERSION_CODES.O)
    override fun canRequestPackageInstalls(): Boolean =
        base.canRequestPackageInstalls()

    override fun canonicalToCurrentPackageNames(packageNames: Array<String>): Array<String> =
        base.canonicalToCurrentPackageNames(packageNames)

    override fun checkPermission(permName: String, packageName: String): Int =
        base.checkPermission(permName, packageName)

    override fun checkSignatures(uid1: Int, uid2: Int): Int =
        base.checkSignatures(uid1, uid2)

    override fun checkSignatures(packageName1: String, packageName2: String): Int =
        base.checkSignatures(packageName1, packageName2)

    @RequiresApi(Build.VERSION_CODES.O)
    override fun clearInstantAppCookie() =
        base.clearInstantAppCookie()

    override fun clearPackagePreferredActivities(packageName: String) =
        base.clearPackagePreferredActivities(packageName)

    override fun currentToCanonicalPackageNames(packageNames: Array<String>): Array<String> =
        base.currentToCanonicalPackageNames(packageNames)

    override fun extendVerificationTimeout(
        id: Int,
        verificationCodeAtTimeout: Int,
        millisecondsToDelay: Long
    ) = base.extendVerificationTimeout(id, verificationCodeAtTimeout, millisecondsToDelay)

    override fun getActivityBanner(activityName: ComponentName): Drawable? =
        base.getActivityBanner(activityName)

    override fun getActivityBanner(intent: Intent): Drawable? =
        base.getActivityBanner(intent)

    override fun getActivityIcon(activityName: ComponentName): Drawable =
        base.getActivityIcon(activityName)

    override fun getActivityIcon(intent: Intent): Drawable =
        base.getActivityIcon(intent)

    override fun getActivityInfo(component: ComponentName, flags: Int): ActivityInfo =
        base.getActivityInfo(component, flags)

    override fun getActivityLogo(activityName: ComponentName): Drawable? =
        base.getActivityLogo(activityName)

    override fun getActivityLogo(intent: Intent): Drawable? =
        base.getActivityLogo(intent)

    override fun getAllPermissionGroups(flags: Int): MutableList<PermissionGroupInfo> =
        base.getAllPermissionGroups(flags)

    override fun getApplicationBanner(info: ApplicationInfo): Drawable? =
        base.getApplicationBanner(info)

    override fun getApplicationBanner(packageName: String): Drawable? =
        base.getApplicationBanner(packageName)

    override fun getApplicationEnabledSetting(packageName: String): Int =
        base.getApplicationEnabledSetting(packageName)

    override fun getApplicationIcon(info: ApplicationInfo): Drawable =
        base.getApplicationIcon(info)

    override fun getApplicationIcon(packageName: String): Drawable =
        base.getApplicationIcon(packageName)

    override fun getApplicationInfo(packageName: String, flags: Int): ApplicationInfo =
        base.getApplicationInfo(packageName, flags)

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun getApplicationInfo(
        packageName: String,
        flags: ApplicationInfoFlags
    ): ApplicationInfo = base.getApplicationInfo(packageName, flags)

    override fun getApplicationLabel(info: ApplicationInfo): CharSequence =
        base.getApplicationLabel(info)

    override fun getApplicationLogo(info: ApplicationInfo): Drawable? =
        base.getApplicationLogo(info)

    override fun getApplicationLogo(packageName: String): Drawable? =
        base.getApplicationLogo(packageName)

    @RequiresApi(Build.VERSION_CODES.O)
    override fun getChangedPackages(sequenceNumber: Int): ChangedPackages? =
        base.getChangedPackages(sequenceNumber)

    override fun getComponentEnabledSetting(componentName: ComponentName): Int =
        base.getComponentEnabledSetting(componentName)

    override fun getDefaultActivityIcon(): Drawable =
        base.getDefaultActivityIcon()

    override fun getDrawable(
        packageName: String,
        resid: Int,
        appInfo: ApplicationInfo?
    ): Drawable? = base.getDrawable(packageName, resid, appInfo)

    override fun getInstalledApplications(flags: Int): MutableList<ApplicationInfo> =
        base.getInstalledApplications(flags)

    override fun getInstalledPackages(flags: Int): MutableList<PackageInfo> =
        base.getInstalledPackages(flags)

    override fun getInstallerPackageName(packageName: String): String? =
        base.getInstallerPackageName(packageName)

    @RequiresApi(Build.VERSION_CODES.O)
    override fun getInstantAppCookie(): ByteArray =
        base.instantAppCookie

    @RequiresApi(Build.VERSION_CODES.O)
    override fun getInstantAppCookieMaxBytes(): Int =
        base.instantAppCookieMaxBytes

    override fun getInstrumentationInfo(
        className: ComponentName,
        flags: Int
    ): InstrumentationInfo = base.getInstrumentationInfo(className, flags)

    override fun getLaunchIntentForPackage(packageName: String): Intent? =
        base.getLaunchIntentForPackage(packageName)

    override fun getLeanbackLaunchIntentForPackage(packageName: String): Intent? =
        base.getLeanbackLaunchIntentForPackage(packageName)

    override fun getNameForUid(uid: Int): String? =
        base.getNameForUid(uid)

    override fun getPackageGids(packageName: String): IntArray =
        base.getPackageGids(packageName)

    override fun getPackageGids(packageName: String, flags: Int): IntArray =
        base.getPackageGids(packageName, flags)

    @RequiresApi(Build.VERSION_CODES.O)
    override fun getPackageInfo(versionedPackage: VersionedPackage, flags: Int): PackageInfo =
        base.getPackageInfo(versionedPackage, flags)

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun getPackageInfo(
        versionedPackage: VersionedPackage,
        flags: PackageInfoFlags
    ): PackageInfo = base.getPackageInfo(versionedPackage, flags)

    override fun getPackageInfo(packageName: String, flags: Int): PackageInfo =
        base.getPackageInfo(packageName, flags)

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun getPackageInfo(packageName: String, flags: PackageInfoFlags): PackageInfo =
        base.getPackageInfo(packageName, flags)

    override fun getPackageInstaller(): PackageInstaller =
        base.packageInstaller

    override fun getPackageUid(packageName: String, flags: Int): Int =
        base.getPackageUid(packageName, flags)

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun getPackageUid(packageName: String, flags: PackageInfoFlags): Int =
        base.getPackageUid(packageName, flags)

    override fun getPackagesForUid(uid: Int): Array<String>? =
        base.getPackagesForUid(uid)

    override fun getPackagesHoldingPermissions(
        permissions: Array<String>,
        flags: Int
    ): MutableList<PackageInfo> = base.getPackagesHoldingPermissions(permissions, flags)

    override fun getPermissionGroupInfo(groupName: String, flags: Int): PermissionGroupInfo =
        base.getPermissionGroupInfo(groupName, flags)

    override fun getPermissionInfo(permName: String, flags: Int): PermissionInfo =
        base.getPermissionInfo(permName, flags)

    override fun getPreferredActivities(
        outFilters: MutableList<IntentFilter>,
        outActivities: MutableList<ComponentName>,
        packageName: String?
    ): Int = base.getPreferredActivities(outFilters, outActivities, packageName)

    override fun getPreferredPackages(flags: Int): MutableList<PackageInfo> =
        base.getPreferredPackages(flags)

    override fun getProviderInfo(component: ComponentName, flags: Int): ProviderInfo =
        base.getProviderInfo(component, flags)

    override fun getReceiverInfo(component: ComponentName, flags: Int): ActivityInfo =
        base.getReceiverInfo(component, flags)

    override fun getResourcesForActivity(activityName: ComponentName): Resources =
        base.getResourcesForActivity(activityName)

    override fun getResourcesForApplication(app: ApplicationInfo): Resources =
        base.getResourcesForApplication(app)

    override fun getResourcesForApplication(packageName: String): Resources =
        base.getResourcesForApplication(packageName)

    override fun getServiceInfo(component: ComponentName, flags: Int): ServiceInfo =
        base.getServiceInfo(component, flags)

    @RequiresApi(Build.VERSION_CODES.O)
    override fun getSharedLibraries(flags: Int): MutableList<SharedLibraryInfo> =
        base.getSharedLibraries(flags)

    override fun getSystemAvailableFeatures(): Array<FeatureInfo> =
        base.systemAvailableFeatures

    override fun getSystemSharedLibraryNames(): Array<String>? =
        base.systemSharedLibraryNames

    override fun getText(
        packageName: String,
        resid: Int,
        appInfo: ApplicationInfo?
    ): CharSequence? = base.getText(packageName, resid, appInfo)

    override fun getUserBadgedDrawableForDensity(
        drawable: Drawable,
        user: UserHandle,
        badgeLocation: Rect?,
        badgeDensity: Int
    ): Drawable = base.getUserBadgedDrawableForDensity(drawable, user, badgeLocation, badgeDensity)

    override fun getUserBadgedIcon(drawable: Drawable, user: UserHandle): Drawable =
        base.getUserBadgedIcon(drawable, user)

    override fun getUserBadgedLabel(label: CharSequence, user: UserHandle): CharSequence =
        base.getUserBadgedLabel(label, user)

    override fun getXml(
        packageName: String,
        resid: Int,
        appInfo: ApplicationInfo?
    ): XmlResourceParser? = base.getXml(packageName, resid, appInfo)

    @RequiresApi(Build.VERSION_CODES.O)
    override fun isInstantApp(): Boolean =
        base.isInstantApp

    @RequiresApi(Build.VERSION_CODES.O)
    override fun isInstantApp(packageName: String): Boolean =
        base.isInstantApp(packageName)

    override fun isPermissionRevokedByPolicy(permName: String, packageName: String): Boolean =
        base.isPermissionRevokedByPolicy(permName, packageName)

    override fun isSafeMode(): Boolean =
        base.isSafeMode

    override fun queryBroadcastReceivers(intent: Intent, flags: Int): MutableList<ResolveInfo> =
        base.queryBroadcastReceivers(intent, flags)

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun queryBroadcastReceivers(
        intent: Intent,
        flags: ResolveInfoFlags
    ): MutableList<ResolveInfo> = base.queryBroadcastReceivers(intent, flags)

    override fun queryContentProviders(
        processName: String?,
        uid: Int,
        flags: Int
    ): MutableList<ProviderInfo> = base.queryContentProviders(processName, uid, flags)

    override fun queryInstrumentation(
        targetPackage: String,
        flags: Int
    ): MutableList<InstrumentationInfo> = base.queryInstrumentation(targetPackage, flags)

    override fun queryIntentActivities(intent: Intent, flags: Int): MutableList<ResolveInfo> =
        base.queryIntentActivities(intent, flags)

    override fun queryIntentActivityOptions(
        caller: ComponentName?,
        specifics: Array<Intent>?,
        intent: Intent,
        flags: Int
    ): MutableList<ResolveInfo> = base.queryIntentActivityOptions(caller, specifics, intent, flags)

    override fun queryIntentContentProviders(intent: Intent, flags: Int): MutableList<ResolveInfo> =
        base.queryIntentContentProviders(intent, flags)

    override fun queryIntentServices(intent: Intent, flags: Int): MutableList<ResolveInfo> =
        base.queryIntentServices(intent, flags)

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun queryIntentServices(
        intent: Intent,
        flags: ResolveInfoFlags
    ): MutableList<ResolveInfo> = base.queryIntentServices(intent, flags)

    override fun queryPermissionsByGroup(
        groupName: String?,
        flags: Int
    ): MutableList<PermissionInfo> = base.queryPermissionsByGroup(groupName, flags)

    override fun removePackageFromPreferred(packageName: String) =
        base.removePackageFromPreferred(packageName)

    override fun removePermission(permName: String) =
        base.removePermission(permName)

    override fun resolveActivity(intent: Intent, flags: Int): ResolveInfo? =
        base.resolveActivity(intent, flags)

    override fun resolveContentProvider(authority: String, flags: Int): ProviderInfo? =
        base.resolveContentProvider(authority, flags)

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun resolveContentProvider(
        authority: String,
        flags: ComponentInfoFlags
    ): ProviderInfo? = base.resolveContentProvider(authority, flags)

    override fun resolveService(intent: Intent, flags: Int): ResolveInfo? =
        base.resolveService(intent, flags)

    @RequiresApi(Build.VERSION_CODES.O)
    override fun setApplicationCategoryHint(packageName: String, categoryHint: Int) =
        base.setApplicationCategoryHint(packageName, categoryHint)

    override fun setApplicationEnabledSetting(
        packageName: String,
        newState: Int,
        flags: Int
    ) = base.setApplicationEnabledSetting(packageName, newState, flags)

    override fun setComponentEnabledSetting(
        componentName: ComponentName,
        newState: Int,
        flags: Int
    ) = base.setComponentEnabledSetting(componentName, newState, flags)

    override fun setInstallerPackageName(targetPackage: String, installerPackageName: String?) =
        base.setInstallerPackageName(targetPackage, installerPackageName)

    @RequiresApi(Build.VERSION_CODES.O)
    override fun updateInstantAppCookie(cookie: ByteArray?) =
        base.updateInstantAppCookie(cookie)

    override fun verifyPendingInstall(id: Int, verificationCode: Int) =
        base.verifyPendingInstall(id, verificationCode)
}
