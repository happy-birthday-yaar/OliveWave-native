package com.olivewave.app.data.local

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.annotation.StyleRes
import com.olivewave.app.R

enum class AppIcon(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
    val componentName: String,
    @DrawableRes val logoRes: Int,
    @ColorRes val backgroundRes: Int,
    @ColorRes val foregroundRes: Int,
    @StyleRes val splashThemeRes: Int,
) {
    DEFAULT(
        id = "default",
        titleRes = R.string.app_icon_default,
        subtitleRes = R.string.app_icon_default_sub,
        componentName = "com.olivewave.app.MainActivity",
        logoRes = R.drawable.ic_launcher_logo,
        backgroundRes = R.color.ic_launcher_background,
        foregroundRes = R.color.splash_logo_foreground,
        splashThemeRes = R.style.Theme_OliveWave_Splash,
    ),
    DESKTOP(
        id = "desktop",
        titleRes = R.string.app_icon_desktop,
        subtitleRes = R.string.app_icon_desktop_sub,
        componentName = "com.olivewave.app.MainActivityDesktop",
        logoRes = R.drawable.ic_launcher_logo_desktop,
        backgroundRes = R.color.ic_launcher_background_desktop,
        foregroundRes = R.color.splash_logo_foreground_desktop,
        splashThemeRes = R.style.Theme_OliveWave_Splash_Desktop,
    ),
    WHITE(
        id = "white",
        titleRes = R.string.app_icon_white,
        subtitleRes = R.string.app_icon_white_sub,
        componentName = "com.olivewave.app.MainActivityWhite",
        logoRes = R.drawable.ic_launcher_logo_white,
        backgroundRes = R.color.ic_launcher_background_white,
        foregroundRes = R.color.splash_logo_foreground_white,
        splashThemeRes = R.style.Theme_OliveWave_Splash_White,
    ),
    BLACK(
        id = "black",
        titleRes = R.string.app_icon_black,
        subtitleRes = R.string.app_icon_black_sub,
        componentName = "com.olivewave.app.MainActivityBlack",
        logoRes = R.drawable.ic_launcher_logo_black,
        backgroundRes = R.color.ic_launcher_background_black,
        foregroundRes = R.color.splash_logo_foreground_black,
        splashThemeRes = R.style.Theme_OliveWave_Splash_Black,
    ),

    // Labels reuse the closest existing colorway strings until dedicated
    // app_icon_olive_mono / _outline / _lime_dark / _cream_olive strings exist.
    OLIVE_MONO(
        id = "olive_mono",
        titleRes = R.string.app_icon_black,
        subtitleRes = R.string.app_icon_black_sub,
        componentName = "com.olivewave.app.MainActivityOliveMono",
        logoRes = R.drawable.ic_app_icon_olive_mono,
        backgroundRes = R.color.ic_launcher_background_olivewave,
        foregroundRes = R.color.splash_logo_foreground,
        splashThemeRes = R.style.Theme_OliveWave_Splash,
    ),
    OLIVE_OUTLINE(
        id = "olive_outline",
        titleRes = R.string.app_icon_default,
        subtitleRes = R.string.app_icon_default_sub,
        componentName = "com.olivewave.app.MainActivityOliveOutline",
        logoRes = R.drawable.ic_app_icon_olive_outline,
        backgroundRes = R.color.ic_launcher_background,
        foregroundRes = R.color.ic_launcher_background_olivewave,
        splashThemeRes = R.style.Theme_OliveWave_Splash,
    ),
    LIME_DARK(
        id = "lime_dark",
        titleRes = R.string.app_icon_black,
        subtitleRes = R.string.app_icon_black_sub,
        componentName = "com.olivewave.app.MainActivityLimeDark",
        logoRes = R.drawable.ic_app_icon_lime_dark,
        backgroundRes = R.color.ic_launcher_background_olivewave,
        foregroundRes = R.color.splash_logo_foreground,
        splashThemeRes = R.style.Theme_OliveWave_Splash,
    ),
    CREAM_OLIVE(
        id = "cream_olive",
        titleRes = R.string.app_icon_desktop,
        subtitleRes = R.string.app_icon_desktop_sub,
        componentName = "com.olivewave.app.MainActivityCreamOlive",
        logoRes = R.drawable.ic_app_icon_cream_olive,
        backgroundRes = R.color.splash_logo_foreground_desktop,
        foregroundRes = R.color.ic_launcher_background_white,
        splashThemeRes = R.style.Theme_OliveWave_Splash,
    );

    companion object {
        fun fromId(id: String?): AppIcon =
            entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}

