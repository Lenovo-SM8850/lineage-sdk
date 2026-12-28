/*
 * SPDX-FileCopyrightText: Evolution X
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.internal.util;

import android.app.ActivityTaskManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.hardware.display.DisplayManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.Display;
import android.window.DesktopModeFlags;

import com.android.internal.view.RotationPolicy;

import org.lineageos.internal.util.DeviceKeysConstants.Action;
import org.lineageos.platform.internal.R;

import java.util.ArrayList;
import java.util.List;

/** The actions users can assign to keys and gestures. */
public final class KeyActions {
    private static final String TAG = "KeyActions";

    private static final Action[] DISPLAY_ORDER = {
        Action.NOTHING,
        Action.HOME,
        Action.BACK,
        Action.APP_SWITCH,
        Action.LAST_APP,
        Action.ALL_APPS,
        Action.APP_SEARCH,
        Action.CLEAR_RECENT_APPS,
        Action.KILL_APP,
        Action.SPLIT_SCREEN,
        Action.FLOATING_WINDOW,
        Action.DESKTOP_WINDOWING,
        Action.NOTIFICATIONS,
        Action.CLEAR_ALL_NOTIFICATIONS,
        Action.QS_PANEL,
        Action.VOLUME_PANEL,
        Action.POWER_MENU,
        Action.SLEEP,
        Action.AUTO_ROTATE,
        Action.TORCH,
        Action.LAUNCH_CAMERA,
        Action.SCREENSHOT,
        Action.PARTIAL_SCREENSHOT,
        Action.PLAY_PAUSE_MUSIC,
        Action.CYCLE_RINGER_MODE,
        Action.SILENCE_CALL,
        Action.SEARCH,
        Action.VOICE_SEARCH,
        Action.CONTEXTUAL_SEARCH,
        Action.IN_APP_SEARCH,
        Action.MENU,
        Action.LAUNCH_APP,
    };

    private KeyActions() {
    }

    /** Actions this device can perform, in display order. NOTHING is first, LAUNCH_APP is last. */
    public static List<Action> getAvailable(Context context) {
        final List<Action> actions = new ArrayList<>();
        for (Action action : DISPLAY_ORDER) {
            if (isAvailable(context, action)) {
                actions.add(action);
            }
        }
        return actions;
    }

    /**
     * Whether the action works on the app in the foreground and so does nothing on the home
     * screen.
     */
    public static boolean needsForegroundApp(Action action) {
        switch (action) {
            case MENU:
            case IN_APP_SEARCH:
            case KILL_APP:
            case SPLIT_SCREEN:
            case FLOATING_WINDOW:
            case DESKTOP_WINDOWING:
            case BACK:
            case HOME:
                return true;
            default:
                return false;
        }
    }

    public static CharSequence getLabel(Context context, Action action) {
        return context.getText(getLabelRes(action));
    }

    private static int getLabelRes(Action action) {
        // No default, so that a new action without a label is noticed.
        switch (action) {
            case NOTHING: return R.string.key_action_nothing;
            case MENU: return R.string.key_action_menu;
            case APP_SWITCH: return R.string.key_action_app_switch;
            case SEARCH: return R.string.key_action_search;
            case VOICE_SEARCH: return R.string.key_action_voice_search;
            case IN_APP_SEARCH: return R.string.key_action_in_app_search;
            case LAUNCH_CAMERA: return R.string.key_action_launch_camera;
            case SLEEP: return R.string.key_action_sleep;
            case LAST_APP: return R.string.key_action_last_app;
            case SPLIT_SCREEN: return R.string.key_action_split_screen;
            case KILL_APP: return R.string.key_action_kill_app;
            case PLAY_PAUSE_MUSIC: return R.string.key_action_play_pause_music;
            case SCREENSHOT: return R.string.key_action_screenshot;
            case PARTIAL_SCREENSHOT: return R.string.key_action_partial_screenshot;
            case CYCLE_RINGER_MODE: return R.string.key_action_cycle_ringer_mode;
            case TORCH: return R.string.key_action_torch;
            case VOLUME_PANEL: return R.string.key_action_volume_panel;
            case CLEAR_ALL_NOTIFICATIONS: return R.string.key_action_clear_all_notifications;
            case NOTIFICATIONS: return R.string.key_action_notifications;
            case QS_PANEL: return R.string.key_action_qs_panel;
            case POWER_MENU: return R.string.key_action_power_menu;
            case CONTEXTUAL_SEARCH: return R.string.key_action_contextual_search;
            case SILENCE_CALL: return R.string.key_action_silence_call;
            case LAUNCH_APP: return R.string.key_action_launch_app;
            case FLOATING_WINDOW: return R.string.key_action_floating_window;
            case HOME: return R.string.key_action_home;
            case BACK: return R.string.key_action_back;
            case ALL_APPS: return R.string.key_action_all_apps;
            case APP_SEARCH: return R.string.key_action_app_search;
            case CLEAR_RECENT_APPS: return R.string.key_action_clear_recent_apps;
            case DESKTOP_WINDOWING: return R.string.key_action_desktop_windowing;
            case AUTO_ROTATE: return R.string.key_action_auto_rotate;
        }
        throw new IllegalArgumentException("No label for " + action);
    }

    private static boolean isAvailable(Context context, Action action) {
        final PackageManager pm = context.getPackageManager();
        switch (action) {
            case TORCH:
                return hasRearFlash(context);
            case LAUNCH_CAMERA:
                return pm.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY);
            case SILENCE_CALL:
                return pm.hasSystemFeature(PackageManager.FEATURE_TELEPHONY_CALLING);
            case CONTEXTUAL_SEARCH:
                // SystemServer starts the service under the same condition.
                return !TextUtils.isEmpty(context.getString(
                        com.android.internal.R.string.config_defaultContextualSearchPackageName));
            case SPLIT_SCREEN:
                return ActivityTaskManager.supportsSplitScreenMultiWindow(
                        context.createDisplayContext(getDefaultDisplay(context)));
            case FLOATING_WINDOW:
                return ActivityTaskManager.supportsMultiWindow(context);
            case DESKTOP_WINDOWING:
                return context.getResources().getBoolean(
                                com.android.internal.R.bool.config_isDesktopModeSupported)
                        && context.getResources().getBoolean(
                                com.android.internal.R.bool.config_canInternalDisplayHostDesktops)
                        && DesktopModeFlags.ENABLE_DESKTOP_WINDOWING_MODE.isTrue();
            case AUTO_ROTATE:
                return RotationPolicy.isRotationSupported(context);
            default:
                return true;
        }
    }

    private static Display getDefaultDisplay(Context context) {
        return context.getSystemService(DisplayManager.class).getDisplay(Display.DEFAULT_DISPLAY);
    }

    private static boolean hasRearFlash(Context context) {
        final CameraManager cameraManager = context.getSystemService(CameraManager.class);
        try {
            for (String id : cameraManager.getCameraIdList()) {
                final CameraCharacteristics c = cameraManager.getCameraCharacteristics(id);
                final Integer facing = c.get(CameraCharacteristics.LENS_FACING);
                if (Boolean.TRUE.equals(c.get(CameraCharacteristics.FLASH_INFO_AVAILABLE))
                        && facing != null && facing == CameraCharacteristics.LENS_FACING_BACK) {
                    return true;
                }
            }
            return false;
        } catch (CameraAccessException e) {
            // The camera service is down for now, which says nothing about the hardware.
            Log.w(TAG, "Could not read the camera characteristics", e);
            return context.getPackageManager().hasSystemFeature(
                    PackageManager.FEATURE_CAMERA_FLASH);
        }
    }
}
