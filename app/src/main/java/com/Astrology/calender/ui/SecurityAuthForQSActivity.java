package com.Astrology.calender.ui;

import com.Astrology.calender.Hider;

public class SecurityAuthForQSActivity extends SecurityAuthActivity {
    @Override
    protected void onSuccess() {
        Hider.unhide(this);
        super.onSuccess();
    }
}