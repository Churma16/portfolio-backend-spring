package com.portfolio.api.utils;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public final class DateUtils {

    private static final DateTimeFormatter TARGET_FORMATTER = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

    private DateUtils() {
    }

    public static String formatToMonthYear(String dateString) {
        if (dateString == null || dateString.isBlank()) {
            return null;
        }
        String trimmed = dateString.trim();

        try {
            YearMonth ym = YearMonth.parse(trimmed, TARGET_FORMATTER);
            return ym.format(TARGET_FORMATTER);
        } catch (DateTimeParseException ignored) {
        }

        if (trimmed.length() >= 10 && trimmed.charAt(4) == '-' && trimmed.charAt(7) == '-') {
            try {
                LocalDate date = LocalDate.parse(trimmed.substring(0, 10));
                return date.format(TARGET_FORMATTER);
            } catch (DateTimeParseException ignored) {
            }
        }

        if (trimmed.length() >= 7 && trimmed.charAt(4) == '-') {
            try {
                YearMonth ym = YearMonth.parse(trimmed.substring(0, 7));
                return ym.format(TARGET_FORMATTER);
            } catch (DateTimeParseException ignored) {
            }
        }

        return trimmed;
    }
}
