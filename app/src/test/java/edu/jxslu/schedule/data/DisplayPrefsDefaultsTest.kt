package edu.jxslu.schedule.data

import edu.jxslu.schedule.data.prefs.DisplayPrefs
import edu.jxslu.schedule.domain.MiuixAppearance
import edu.jxslu.schedule.domain.MiuixColorStyle
import edu.jxslu.schedule.domain.MiuixKeyColor
import edu.jxslu.schedule.domain.StartPage
import edu.jxslu.schedule.domain.ThemePalette
import edu.jxslu.schedule.domain.UiStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 显示偏好默认值契约（新装用户第一眼看到的形态；改默认值必须是有意的需求变更）。
 */
class DisplayPrefsDefaultsTest {

    @Test
    fun miuixAppearanceDefaultsPreserveExistingTheme() {
        val miuix = DisplayPrefs().miuixAppearance
        assertEquals(1f, miuix.pageScale, 0f)
        assertFalse(miuix.monet)
        assertFalse(miuix.blur)
        assertFalse(miuix.glass)
        assertFalse(miuix.pureBlack)
        assertEquals(MiuixKeyColor.Wallpaper, MiuixKeyColor.fromId("unknown"))
        assertEquals(MiuixColorStyle.TonalSpot, MiuixColorStyle.fromId(null))
        assertEquals(MiuixKeyColor.Sakura, MiuixKeyColor.fromId(MiuixKeyColor.Sakura.name))
        assertEquals(MiuixColorStyle.Vibrant, MiuixColorStyle.fromId(MiuixColorStyle.Vibrant.name))
        assertEquals(0.8f, MiuixAppearance(pageScalePercent = 0).pageScale, 0f)
        assertEquals(1.1f, MiuixAppearance(pageScalePercent = 200).pageScale, 0f)
    }

    @Test
    fun existingSwitchesKeepTheirDefaults() {
        val prefs = DisplayPrefs()
        assertFalse("悬浮导航栏默认关", prefs.floatingNavBar)
        assertFalse("一卡通付款码默认关（涉及凭证）", prefs.campusCardEnabled)
        assertTrue("触感反馈默认开", prefs.hapticsEnabled)
        assertTrue("百宝箱默认开（DESIGN §4.47）", prefs.toolboxEnabled)
    }

    @Test
    fun fontScaleIsLockedByDefault() {
        assertTrue(
            "字体缩放默认锁定（「固定字体大小」默认开，不随系统「字体大小」缩放）",
            DisplayPrefs().fontScaleLocked,
        )
    }

    @Test
    fun startPageDefaultsToToday() {
        assertEquals("启动页默认今日（DESIGN §3.3）", StartPage.Today, DisplayPrefs().startPage)
    }

    @Test
    fun themeDefaultsToSkyBlueWithoutDynamicColor() {
        val prefs = DisplayPrefs()
        assertFalse("动态取色默认关（默认观感固定晴空蓝）", prefs.dynamicColor)
        assertEquals("默认配色晴空蓝（DESIGN §3.3）", ThemePalette.SkyBlue, prefs.themePalette)
    }

    @Test
    fun missingOrUnknownUiStyleDefaultsToMaterial3() {
        assertEquals(UiStyle.Material3, DisplayPrefs().uiStyle)
        assertEquals(UiStyle.Material3, UiStyle.fromId(null))
        assertEquals(UiStyle.Material3, UiStyle.fromId(""))
        assertEquals(UiStyle.Material3, UiStyle.fromId("unknown"))
    }

    @Test
    fun storedUiStylesRoundTrip() {
        assertEquals(UiStyle.Material3, UiStyle.fromId("material3"))
        assertEquals(UiStyle.Miuix, UiStyle.fromId("miuix"))
        UiStyle.entries.forEach { style ->
            assertEquals(style, UiStyle.fromId(style.id))
        }
    }
}
