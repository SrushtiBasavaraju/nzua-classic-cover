package com.socotra.deployment.customer;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public class TimeUtils {

    public static LocalDate convertInstantToLocalDate(Instant instant) {
        ZoneId zoneId = ZoneId.of("Pacific/Auckland");
        return instant.atZone(zoneId).toLocalDate();
    }
}
