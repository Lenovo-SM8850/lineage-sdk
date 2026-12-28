/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.internal.util;

import android.content.ContentResolver;
import android.os.UserHandle;

import lineageos.providers.LineageSettings;

public class DeviceKeysConstants {
    // Available custom actions to perform on a key press.
    // Must match values for KEY_HOME_LONG_PRESS_ACTION in:
    //   sdk/src/java/lineageos/providers/LineageSettings.java
    // The values are stored in settings, so they must never change or be used again.
    public enum Action {
        NOTHING(0),
        MENU(1),
        APP_SWITCH(2),
        SEARCH(3),
        VOICE_SEARCH(4),
        IN_APP_SEARCH(5),
        LAUNCH_CAMERA(6),
        SLEEP(7),
        LAST_APP(8),
        SPLIT_SCREEN(9),
        KILL_APP(10),
        PLAY_PAUSE_MUSIC(11),
        SCREENSHOT(12),
        PARTIAL_SCREENSHOT(13),
        CYCLE_RINGER_MODE(14),
        TORCH(15),
        VOLUME_PANEL(16),
        CLEAR_ALL_NOTIFICATIONS(17),
        NOTIFICATIONS(18),
        QS_PANEL(19),
        POWER_MENU(20),
        CONTEXTUAL_SEARCH(21),
        SILENCE_CALL(22),
        LAUNCH_APP(23),

        // Our own. 1000 and up stays clear of the values that upstream adds.
        FLOATING_WINDOW(1000),
        HOME(1001),
        BACK(1002),
        ALL_APPS(1003),
        APP_SEARCH(1004),
        CLEAR_RECENT_APPS(1005),
        DESKTOP_WINDOWING(1006),
        AUTO_ROTATE(1007);

        private final int mValue;

        Action(int value) {
            mValue = value;
        }

        /** The value for settings. The ordinal changes when an action is added in between. */
        public int getValue() {
            return mValue;
        }

        public static Action fromIntSafe(int id) {
            for (Action action : values()) {
                if (action.mValue == id) {
                    return action;
                }
            }
            return NOTHING;
        }

        public static Action fromSettings(ContentResolver cr, String setting, Action def) {
            return fromIntSafe(LineageSettings.System.getIntForUser(cr,
                    setting, def.getValue(), UserHandle.USER_CURRENT));
        }
    }

    /** Action of the Quick Tap gesture when KEY_QUICK_TAP_ACTION is unset. */
    public static final Action QUICK_TAP_DEFAULT_ACTION = Action.SCREENSHOT;

    /**
     * Whether the Quick Tap gesture can perform {@code action} while the screen is off.
     */
    public static boolean canQuickTapRunWithScreenOff(Action action) {
        switch (action) {
            case PLAY_PAUSE_MUSIC:
            case CYCLE_RINGER_MODE:
            case TORCH:
            case SILENCE_CALL:
            case SLEEP:
            case LAUNCH_CAMERA:
            case POWER_MENU:
                return true;
            default:
                return false;
        }
    }

    /**
     * Whether the Quick Tap gesture wakes the screen before performing {@code action}
     * while the screen is off.
     */
    public static boolean doesQuickTapWakeForAction(Action action) {
        return action == Action.LAUNCH_CAMERA || action == Action.POWER_MENU;
    }

    /**
     * Setting holding the app (flattened ComponentName) opened when the action stored in
     * {@code actionSetting} is {@link Action#LAUNCH_APP}.
     */
    public static String getLaunchAppSetting(String actionSetting) {
        return actionSetting + LineageSettings.System.KEY_ACTION_LAUNCH_APP_SUFFIX;
    }

    /**
     * Setting holding the shortcut id opened when the action stored in {@code actionSetting}
     * is {@link Action#LAUNCH_APP}. Empty or unset opens the app itself.
     */
    public static String getLaunchShortcutSetting(String actionSetting) {
        return actionSetting + LineageSettings.System.KEY_ACTION_LAUNCH_SHORTCUT_SUFFIX;
    }

    // Masks for checking presence of hardware keys.
    // Must match values in:
    //   lineage/res/res/values/config.xml
    public static final int KEY_MASK_HOME = 0x01;
    public static final int KEY_MASK_BACK = 0x02;
    public static final int KEY_MASK_MENU = 0x04;
    public static final int KEY_MASK_ASSIST = 0x08;
    public static final int KEY_MASK_APP_SWITCH = 0x10;
    public static final int KEY_MASK_CAMERA = 0x20;
    public static final int KEY_MASK_VOLUME = 0x40;
}

