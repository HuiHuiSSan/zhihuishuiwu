package org.htzh.common.jetlinks.common.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class DateTimeType {
    private static final Logger log = LoggerFactory.getLogger(DateTimeType.class);
    public static final String ID = "date";
    public static final String TIMESTAMP_FORMAT = "timestamp";
    public static final DateTimeType GLOBAL = new DateTimeType();
    private String format = "timestamp";
    private ZoneId zoneId = ZoneId.systemDefault();
    private DateTimeFormatter formatter;
}
