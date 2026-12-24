package com.Astrology.calender;

import android.app.Application;
import android.content.Intent;
import android.content.IntentFilter;

import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.color.DynamicColors;
import com.rosan.dhizuku.api.Dhizuku;

import com.Astrology.calender.receivers.ScreenStatusReceiver;
import com.Astrology.calender.utils.XHidePrefBridge;
import com.Astrology.calender.widget.ToggleWidget;
import jonathanfinerty.once.Once;

public class AstrologyApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // WARNING: Do not change the order of those initializations.
        XHidePrefBridge.migratePrefsIfNeeded(this);
        PrefMgr.init(this);
        Hider.init();
        QSTileService.init(getApplicationContext());
        ToggleWidget.init(getApplicationContext());

        // Apply dark theme
        AppCompatDelegate.setDefaultNightMode(PrefMgr.getDarkTheme());

        if (PrefMgr.getEnableDynamicColor())
            DynamicColors.applyToActivitiesIfAvailable(this);

        // Register ScreenStatusReceiver
        var screenStatusIntentFilter = new IntentFilter();
        screenStatusIntentFilter.addAction(Intent.ACTION_SCREEN_ON);
        screenStatusIntentFilter.addAction(Intent.ACTION_SCREEN_OFF);
        registerReceiver(new ScreenStatusReceiver(), screenStatusIntentFilter);

        // Initialise XHidePrefBridge
        XHidePrefBridge.init(this);

        // Start PanicButton service
        QuickHideService.startService(this);

        // init Dhizuku
        Dhizuku.init();

        // init Once
        Once.initialise(this);
    }
}
