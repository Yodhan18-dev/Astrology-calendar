package com.Astrology.calender.ui;

import static com.Astrology.calender.utils.SwitchLocaleUtil.getActiveLocale;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.Astrology.calender.R;
import com.Astrology.calender.utils.Panchang;
import com.Astrology.calender.utils.SecurityUtil;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.kizitonwose.calendar.core.CalendarDay;
import com.kizitonwose.calendar.core.CalendarMonth;
import com.kizitonwose.calendar.core.DayPosition;
import com.kizitonwose.calendar.view.CalendarView;
import com.kizitonwose.calendar.view.MonthDayBinder;
import com.kizitonwose.calendar.view.ViewContainer;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.HashMap;
import java.util.Map;

public class CalendarActivity extends AppCompatActivity {

    private static final String[] RASHI_TRAITS = {"Bold, energetic, direct", "Patient, grounded, loyal",
            "Curious, quick, expressive", "Caring, intuitive, protective", "Confident, warm, generous",
            "Precise, practical, helpful", "Balanced, fair, sociable", "Intense, focused, private",
            "Optimistic, free, philosophical", "Disciplined, steady, ambitious", "Original, humane, independent",
            "Imaginative, gentle, empathetic"};

    private final Map<LocalDate, Panchang.Day> cache = new HashMap<>();
    private CalendarView calendarView;
    private LocalDate selected = LocalDate.now();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0);
        else
            overridePendingTransition(0, 0);

        super.onCreate(savedInstanceState);
        MainActivity.openHideAppsRequested = false;
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_calendar);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.cal_root), (v, insets) -> {
            var bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        setupCalendar();
        setupActions();
        showSelected();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finishAffinity();
            }
        });
    }

    private Panchang.Day panchang(LocalDate date) {
        return cache.computeIfAbsent(date, Panchang::of);
    }

    private void setupCalendar() {
        calendarView = findViewById(R.id.calendar_view);
        YearMonth now = YearMonth.now();

        calendarView.setDayBinder(new MonthDayBinder<DayHolder>() {
            @NonNull
            @Override
            public DayHolder create(@NonNull View view) {
                return new DayHolder(view);
            }

            @Override
            public void bind(@NonNull DayHolder holder, CalendarDay day) {
                holder.day = day;
                LocalDate date = day.getDate();
                Panchang.Day p = panchang(date);
                boolean isSelected = date.equals(selected);

                holder.number.setText(String.valueOf(date.getDayOfMonth()));
                holder.getView().setBackgroundResource(isSelected ? R.drawable.astro_day_selected
                        : date.equals(LocalDate.now()) ? R.drawable.astro_day_today : R.drawable.astro_day);
                holder.getView().setAlpha(day.getPosition() == DayPosition.MonthDate ? 1f : 0.4f);

                // Om marks the selected day, a star marks Ekadashi, otherwise the Moon phase
                String mark = isSelected ? "ॐ" : (p.tithi == 10 || p.tithi == 25) ? "★" : null;
                holder.mark.setText(mark);
                holder.mark.setVisibility(mark != null ? View.VISIBLE : View.GONE);
                holder.moon.setVisibility(mark != null ? View.GONE : View.VISIBLE);
                holder.moon.setElongation(p.tithi == 14 ? 180 : p.elongation);
            }
        });

        calendarView.setMonthScrollListener(month -> {
            updateMonthTitle(month);
            return null;
        });
        calendarView.setup(now.minusMonths(100), now.plusMonths(100), DayOfWeek.SUNDAY);
        calendarView.scrollToMonth(now);
    }

    private void updateMonthTitle(CalendarMonth month) {
        YearMonth ym = month.getYearMonth();
        text(R.id.cal_month, ym.getMonth().getDisplayName(TextStyle.FULL, getActiveLocale(this)) + " " + ym.getYear());
    }

    private void showSelected() {
        Panchang.Day p = panchang(selected);
        var locale = getActiveLocale(this);
        text(R.id.cal_weekday, selected.getDayOfWeek().getDisplayName(TextStyle.SHORT, locale));
        text(R.id.cal_date, String.valueOf(selected.getDayOfMonth()));
        text(R.id.cal_month_year, selected.format(DateTimeFormatter.ofPattern("MMM yyyy", locale)));
        text(R.id.cal_paksha, Panchang.MONTH[p.month] + " " + p.paksha() + " Paksha");
        text(R.id.cal_tithi, "◐  " + p.tithiName());
        text(R.id.cal_nakshatra, "✦  Nakshatra: " + Panchang.NAKSHATRA[p.nakshatra]);
        text(R.id.cal_yoga, "❀  Yoga: " + Panchang.YOGA[p.yoga]);
        text(R.id.cal_sunrise, time(p.sunrise));
        text(R.id.cal_sunset, time(p.sunset));
        text(R.id.cal_moonrise, time(p.moonrise));
        text(R.id.cal_moonset, time(p.moonset));
    }

    private void select(LocalDate date) {
        LocalDate old = selected;
        selected = date;
        calendarView.notifyDateChanged(old);
        calendarView.notifyDateChanged(date);
        showSelected();
    }

    private void goToToday() {
        select(LocalDate.now());
        calendarView.smoothScrollToMonth(YearMonth.now());
    }

    private void setupActions() {
        // Long press "Sat": leave the disguise and open Hide apps (password still applies)
        findViewById(R.id.cal_sat).setOnLongClickListener(v -> {
            MainActivity.openHideAppsRequested = true;
            SecurityUtil.dismissDisguise();
            startActivity(new Intent(this, MainActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
            finish();
            return true;
        });
        // Long press the title: leave the disguise (the former "year number" gesture)
        findViewById(R.id.cal_title).setOnLongClickListener(v -> {
            SecurityUtil.dismissDisguise();
            finish();
            return true;
        });

        click(R.id.cal_prev, () -> {
            CalendarMonth m = calendarView.findFirstVisibleMonth();
            if (m != null) calendarView.smoothScrollToMonth(m.getYearMonth().minusMonths(1));
        });
        click(R.id.cal_next, () -> {
            CalendarMonth m = calendarView.findFirstVisibleMonth();
            if (m != null) calendarView.smoothScrollToMonth(m.getYearMonth().plusMonths(1));
        });

        click(R.id.cal_details, this::showPanchang);
        click(R.id.cal_btn_panchang, this::showPanchang);
        click(R.id.cal_bell, this::showPanchang);
        click(R.id.cal_btn_muhurat, this::showMuhurat);
        click(R.id.cal_btn_rashi, this::showRashi);
        click(R.id.cal_nav_horoscope, this::showRashi);
        click(R.id.cal_nav_home, this::goToToday);
        click(R.id.cal_nav_calendar, this::goToToday);
        click(R.id.cal_btn_settings, this::showAbout);
        click(R.id.cal_nav_more, this::showAbout);
        click(R.id.cal_menu, this::showAbout);
    }

    private void showPanchang() {
        Panchang.Day p = panchang(selected);
        dialog("Panchang · " + selected.format(DateTimeFormatter.ofPattern("d MMM yyyy", getActiveLocale(this))),
                "Month: " + Panchang.MONTH[p.month] + " (Amanta)\nPaksha: " + p.paksha()
                        + "\nTithi: " + p.tithiName() + "\nNakshatra: " + Panchang.NAKSHATRA[p.nakshatra]
                        + "\nYoga: " + Panchang.YOGA[p.yoga] + "\nMoon sign: " + Panchang.RASHI[p.moonRashi]
                        + "\nSunrise: " + time(p.sunrise) + "\nSunset: " + time(p.sunset));
    }

    private void showMuhurat() {
        Panchang.Day p = panchang(selected);
        if (p.sunrise == null || p.sunset == null) return;
        Duration day = Duration.between(p.sunrise, p.sunset);
        ZonedDateTime noon = p.sunrise.plus(day.dividedBy(2));
        // Eighth of the daylight used by Rahu Kaal, Monday first
        int[] rahu = {1, 6, 4, 5, 3, 2, 7};
        ZonedDateTime start = p.sunrise.plus(day.dividedBy(8).multipliedBy(rahu[selected.getDayOfWeek().getValue() - 1]));
        dialog("Muhurat",
                "Abhijit: " + time(noon.minus(day.dividedBy(30))) + " – " + time(noon.plus(day.dividedBy(30)))
                        + "\nRahu Kaal: " + time(start) + " – " + time(start.plus(day.dividedBy(8))));
    }

    private void showRashi() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Rashi")
                .setItems(Panchang.RASHI, (d, which) -> dialog(Panchang.RASHI[which], RASHI_TRAITS[which]))
                .show();
    }

    private void showAbout() {
        dialog("Astrology Calendar", "Times are calculated for New Delhi (IST). Values are approximate.");
    }

    private void dialog(String title, String message) {
        new MaterialAlertDialogBuilder(this).setTitle(title).setMessage(message)
                .setPositiveButton(android.R.string.ok, null).show();
    }

    private String time(ZonedDateTime t) {
        return t == null ? "—" : t.format(DateTimeFormatter.ofPattern("hh:mm a", getActiveLocale(this)));
    }

    private void text(int id, String value) {
        ((TextView) findViewById(id)).setText(value);
    }

    private void click(int id, Runnable action) {
        findViewById(id).setOnClickListener(v -> action.run());
    }

    private class DayHolder extends ViewContainer {
        CalendarDay day;
        final TextView number, mark;
        final MoonPhaseView moon;

        DayHolder(View view) {
            super(view);
            number = view.findViewById(R.id.calendar_tv_day_text);
            mark = view.findViewById(R.id.calendar_tv_day_mark);
            moon = view.findViewById(R.id.calendar_moon);
            view.setOnClickListener(v -> select(day.getDate()));
        }
    }
}
