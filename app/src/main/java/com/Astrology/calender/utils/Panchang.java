package com.Astrology.calender.utils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/** Low-precision Sun/Moon positions for a daily Panchang, computed for New Delhi (IST). */
public final class Panchang {
    public static final double LAT = 28.6139, LON = 77.2090;
    public static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    public static final String[] TITHI = {"Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami", "Shashthi",
            "Saptami", "Ashtami", "Navami", "Dashami", "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi"};
    public static final String[] NAKSHATRA = {"Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra",
            "Punarvasu", "Pushya", "Ashlesha", "Magha", "Purva Phalguni", "Uttara Phalguni", "Hasta", "Chitra",
            "Swati", "Vishakha", "Anuradha", "Jyeshtha", "Mula", "Purva Ashadha", "Uttara Ashadha", "Shravana",
            "Dhanishta", "Shatabhisha", "Purva Bhadrapada", "Uttara Bhadrapada", "Revati"};
    public static final String[] YOGA = {"Vishkambha", "Priti", "Ayushman", "Saubhagya", "Shobhana", "Atiganda",
            "Sukarma", "Dhriti", "Shula", "Ganda", "Vriddhi", "Dhruva", "Vyaghata", "Harshana", "Vajra", "Siddhi",
            "Vyatipata", "Variyana", "Parigha", "Shiva", "Siddha", "Sadhya", "Shubha", "Shukla", "Brahma", "Indra",
            "Vaidhriti"};
    public static final String[] MONTH = {"Chaitra", "Vaishakha", "Jyeshtha", "Ashadha", "Shravana", "Bhadrapada",
            "Ashwin", "Kartik", "Margashirsha", "Pausha", "Magha", "Phalguna"};
    public static final String[] RASHI = {"Mesha (Aries)", "Vrishabha (Taurus)", "Mithuna (Gemini)",
            "Karka (Cancer)", "Simha (Leo)", "Kanya (Virgo)", "Tula (Libra)", "Vrishchika (Scorpio)",
            "Dhanu (Sagittarius)", "Makara (Capricorn)", "Kumbha (Aquarius)", "Meena (Pisces)"};

    /** Values at sunrise, as a traditional Panchang lists them. Times may be null (no rise/set that day). */
    public static final class Day {
        public int tithi, nakshatra, yoga, month, moonRashi;
        public double elongation;
        public ZonedDateTime sunrise, sunset, moonrise, moonset;

        public String paksha() {
            return tithi < 15 ? "Shukla" : "Krishna";
        }

        public String tithiName() {
            if (tithi == 14) return "Purnima";
            if (tithi == 29) return "Amavasya";
            return TITHI[tithi % 15];
        }
    }

    public static Day of(LocalDate date) {
        Day d = new Day();
        d.sunrise = crossing(date, false, true);
        d.sunset = crossing(date, false, false);
        d.moonrise = crossing(date, true, true);
        d.moonset = crossing(date, true, false);

        double jd = julian(d.sunrise != null ? d.sunrise : date.atTime(6, 0).atZone(ZONE));
        double sun = sunLongitude(jd), moon = moon(jd)[0], ay = ayanamsa(jd);
        d.elongation = norm(moon - sun);
        d.tithi = (int) (d.elongation / 12);
        d.nakshatra = (int) (norm(moon - ay) / (360.0 / 27));
        d.yoga = (int) (norm(sun + moon - 2 * ay) / (360.0 / 27));
        d.moonRashi = (int) (norm(moon - ay) / 30);

        // Amanta month: named from the Sun's sidereal sign at the preceding new moon
        double newMoon = jd - d.elongation / 12.19;
        for (int i = 0; i < 4; i++) {
            double e = norm(moon(newMoon)[0] - sunLongitude(newMoon));
            newMoon -= (e > 180 ? e - 360 : e) / 12.19;
        }
        int sign = (int) (norm(sunLongitude(newMoon) - ayanamsa(newMoon)) / 30);
        d.month = (sign + 1) % 12;
        return d;
    }

    private static double julian(ZonedDateTime t) {
        return t.toEpochSecond() / 86400.0 + 2440587.5;
    }

    private static double norm(double deg) {
        double r = deg % 360;
        return r < 0 ? r + 360 : r;
    }

    private static double sin(double deg) {
        return Math.sin(Math.toRadians(deg));
    }

    private static double cos(double deg) {
        return Math.cos(Math.toRadians(deg));
    }

    private static double ayanamsa(double jd) {
        return 23.853 + 1.3969 * (jd - 2451545) / 36525;
    }

    private static double sunLongitude(double jd) {
        double t = (jd - 2451545) / 36525;
        double m = 357.52911 + 35999.05029 * t;
        return norm(280.46646 + 36000.76983 * t + (1.914602 - 0.004817 * t) * sin(m)
                + 0.019993 * sin(2 * m) + 0.000289 * sin(3 * m));
    }

    /** @return ecliptic {longitude, latitude} */
    private static double[] moon(double jd) {
        double t = (jd - 2451545) / 36525;
        double l = 218.3164477 + 481267.88123421 * t;
        double d = 297.8501921 + 445267.1114034 * t;
        double m = 357.5291092 + 35999.0502909 * t;
        double a = 134.9633964 + 477198.8675055 * t;
        double f = 93.2720950 + 483202.0175233 * t;
        double lon = l + 6.288774 * sin(a) + 1.274027 * sin(2 * d - a) + 0.658314 * sin(2 * d)
                + 0.213618 * sin(2 * a) - 0.185116 * sin(m) - 0.114332 * sin(2 * f)
                + 0.058793 * sin(2 * d - 2 * a) + 0.057066 * sin(2 * d - m - a) + 0.053322 * sin(2 * d + a)
                + 0.045758 * sin(2 * d - m) - 0.040923 * sin(m - a) - 0.034720 * sin(d) - 0.030383 * sin(m + a);
        double lat = 5.128122 * sin(f) + 0.280602 * sin(a + f) + 0.277693 * sin(a - f) + 0.173237 * sin(2 * d - f);
        return new double[]{norm(lon), lat};
    }

    private static double altitude(double jd, boolean isMoon) {
        double lon, lat = 0;
        if (isMoon) {
            double[] p = moon(jd);
            lon = p[0];
            lat = p[1];
        } else lon = sunLongitude(jd);
        double eps = 23.4393;
        double ra = Math.toDegrees(Math.atan2(
                sin(lon) * cos(eps) - Math.tan(Math.toRadians(lat)) * sin(eps), cos(lon)));
        double dec = Math.toDegrees(Math.asin(sin(lat) * cos(eps) + cos(lat) * sin(eps) * sin(lon)));
        double hourAngle = 280.46061837 + 360.98564736629 * (jd - 2451545) + LON - ra;
        return Math.toDegrees(Math.asin(sin(LAT) * sin(dec) + cos(LAT) * cos(dec) * cos(hourAngle)));
    }

    /** Scans the local day in 5 minute steps for the moment the body crosses the horizon. */
    private static ZonedDateTime crossing(LocalDate date, boolean isMoon, boolean rising) {
        double start = julian(date.atStartOfDay(ZONE));
        double horizon = isMoon ? 0.125 : -0.833, step = 5.0 / 1440;
        double prev = altitude(start, isMoon) - horizon;
        for (int i = 1; i <= 288; i++) {
            double cur = altitude(start + i * step, isMoon) - horizon;
            if (rising ? (prev < 0 && cur >= 0) : (prev >= 0 && cur < 0)) {
                double jd = start + (i - 1 + prev / (prev - cur)) * step;
                return Instant.ofEpochSecond(Math.round((jd - 2440587.5) * 86400)).atZone(ZONE);
            }
            prev = cur;
        }
        return null;
    }
}
