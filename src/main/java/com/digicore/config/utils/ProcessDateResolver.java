package com.digicore.config.utils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;

public class ProcessDateResolver {

    public static boolean isDue(String frequency) {
        LocalDate today = LocalDate.now();
        DayOfWeek dayOfWeek = today.getDayOfWeek();

        switch (frequency.toUpperCase()) {
            case "DAILY":
                return true;

            case "WEEKLY":
                return dayOfWeek == DayOfWeek.FRIDAY;

            case "MONTHLY":
                return isLastWorkingDayOfMonth(today);

            default:
                throw new IllegalArgumentException("Unknown frequency: " + frequency);
        }
    }

    public static boolean isLastWorkingDayOfMonth(LocalDate date) {
        YearMonth yearMonth = YearMonth.from(date);
        LocalDate lastDay = yearMonth.atEndOfMonth();

        // If end of month is Saturday or Sunday, move back to Friday
        while (lastDay.getDayOfWeek() == DayOfWeek.SATURDAY || lastDay.getDayOfWeek() == DayOfWeek.SUNDAY) {
            lastDay = lastDay.minusDays(1);
        }

        return date.equals(lastDay);
    }

    public static DateRange getDateRange(String frequency) {
        LocalDate today = LocalDate.now();

        switch (frequency.toUpperCase()) {
            case "DAILY":
                return new DateRange(
                        today.atStartOfDay().minusDays(1),
                        today.atTime(LocalTime.MAX).minusDays(1)
                );

            case "WEEKLY":
                LocalDate monday = today.with(DayOfWeek.MONDAY);
                LocalDate friday = today.with(DayOfWeek.FRIDAY);
                return new DateRange(
                        monday.atStartOfDay(),
                        friday.atTime(LocalTime.MAX)
                );

            case "MONTHLY":
                LocalDate firstDay = today.with(TemporalAdjusters.firstDayOfMonth());
                LocalDate lastDay = today.with(TemporalAdjusters.lastDayOfMonth());
                return new DateRange(
                        firstDay.atStartOfDay(),
                        lastDay.atTime(LocalTime.MAX)
                );

            default:
                throw new IllegalArgumentException("Unknown frequency: " + frequency);
        }
    }


}
