/*
 * Copyright 2026 Key Bridge.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.ietf.rfc.vcard;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

/**
 * RFC 6350 DATE-AND-OR-TIME value (Section 4.3.4), kept structured when the
 * calendar date is incomplete.
 * <p>
 * Section 4.3.4 is either a DATE-TIME (4.3.3), a DATE (4.3.1), or a TIME
 * (4.3.2) always preceded by {@code T}. Truncated and reduced-accuracy forms
 * ({@code --0412}, {@code ---12}, {@code 1985}, {@code 1985-04}) are legal and
 * cannot be a {@link LocalDate}. Complete DATE on a property is
 * {@link LocalDate}; complete TIMESTAMP (Section 4.3.5) is {@link Instant}.
 * This type is the remainder: missing year, month, or day, or a time of day
 * without a full date.
 * <p>
 * Fields are ISO 8601 basic-format components (Section 4.3). Absent parts are
 * {@code null}, not zero. {@link #isUtc()} is the {@code Z} UTC designator
 * (Section 4.3 {@code utc-designator}); a numeric UTC offset is not stored
 * here. This is not a JSContact {@code PartialDate} and not a wire string.
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class DateAndOrTime {

  /**
   * Four-digit year (RFC 6350 Section 4.3 {@code year} = 0000–9999).
   * <p>
   * {@code null} when the year is truncated (for example {@code --0412}).
   */
  private Integer year;
  /**
   * Month of year 01–12 (RFC 6350 Section 4.3 {@code month}).
   * <p>
   * {@code null} when the month is omitted (year-only or day-only forms).
   */
  private Integer month;
  /**
   * Day of month 01–28/29/30/31 (RFC 6350 Section 4.3 {@code day}).
   * <p>
   * {@code null} when the day is omitted.
   */
  private Integer day;
  /**
   * Hour 00–23 (RFC 6350 Section 4.3.2 {@code hour}).
   * <p>
   * {@code null} when this value is a date without a time. Midnight is 00, never
   * 24.
   */
  private Integer hour;
  /**
   * Minute 00–59 (RFC 6350 Section 4.3 {@code minute}).
   * <p>
   * {@code null} when minutes are truncated.
   */
  private Integer minute;
  /**
   * Second 00–58/59/60 including leap second (RFC 6350 Section 4.3 {@code second}).
   * <p>
   * {@code null} when seconds are truncated. Decimal fractions are forbidden
   * (Section 4.3.2).
   */
  private Integer second;
  /**
   * {@code true} when the time zone is UTC ({@code Z}, RFC 6350 Section 4.3
   * {@code utc-designator}).
   * <p>
   * {@code false} when the zone is omitted or is a numeric offset not stored
   * on this type.
   */
  private boolean utc;

  /**
   * Default no-arg constructor.
   */
  public DateAndOrTime() {
  }

  /**
   * Date-only value with any of year, month, and day optional (RFC 6350
   * Section 4.3.1 reduced or truncated DATE).
   * @param year  four-digit year, or {@code null} if truncated
   * @param month 1–12, or {@code null} if omitted
   * @param day   1–31, or {@code null} if omitted
   * @return a new instance; never {@code null}; time fields remain unset
   */
  public static DateAndOrTime ofDate(Integer year, Integer month, Integer day) {
    DateAndOrTime d = new DateAndOrTime();
    d.year = year;
    d.month = month;
    d.day = day;
    return d;
  }

  /**
   * Whether this is a complete calendar date with no time (year, month, and
   * day present and {@link #getHour()} {@code null}).
   * <p>
   * A complete DATE-TIME ({@code hour} set) returns {@code false} so callers
   * do not coerce it to {@link LocalDate}. Reduced forms such as year-only
   * also return {@code false}.
   * @return {@code true} only for a full date without a time-of-day
   */
  public boolean isCompleteDate() {
    return year != null && month != null && day != null && hour == null;
  }

  /**
   * Converts a complete date to {@link LocalDate}, or {@code null} if
   * {@link #isCompleteDate()} is false.
   * @return {@link LocalDate#of(int, int, int)} of year/month/day, or
   *         {@code null} when the date is incomplete or includes a time
   */
  public LocalDate toLocalDate() {
    if (!isCompleteDate()) {
      return null;
    }
    return LocalDate.of(year, month, day);
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Four-digit year (RFC 6350 Section 4.3).
   * @return year 0000–9999, or {@code null} if truncated
   */
  public Integer getYear() {
    return year;
  }

  /**
   * Sets the year.
   * @param year four-digit year, or {@code null} if truncated
   */
  public void setYear(Integer year) {
    this.year = year;
  }

  /**
   * Month of year (RFC 6350 Section 4.3).
   * @return 1–12, or {@code null} if omitted
   */
  public Integer getMonth() {
    return month;
  }

  /**
   * Sets the month.
   * @param month 1–12, or {@code null} if omitted
   */
  public void setMonth(Integer month) {
    this.month = month;
  }

  /**
   * Day of month (RFC 6350 Section 4.3).
   * @return 1–31, or {@code null} if omitted
   */
  public Integer getDay() {
    return day;
  }

  /**
   * Sets the day of month.
   * @param day 1–31, or {@code null} if omitted
   */
  public void setDay(Integer day) {
    this.day = day;
  }

  /**
   * Hour of day (RFC 6350 Section 4.3.2).
   * @return 0–23, or {@code null} if this value has no time
   */
  public Integer getHour() {
    return hour;
  }

  /**
   * Sets the hour. Midnight is 0, never 24 (Section 4.3.2).
   * @param hour 0–23, or {@code null} to omit the time
   */
  public void setHour(Integer hour) {
    this.hour = hour;
  }

  /**
   * Minute of hour (RFC 6350 Section 4.3).
   * @return 0–59, or {@code null} if truncated
   */
  public Integer getMinute() {
    return minute;
  }

  /**
   * Sets the minute.
   * @param minute 0–59, or {@code null} if truncated
   */
  public void setMinute(Integer minute) {
    this.minute = minute;
  }

  /**
   * Second of minute (RFC 6350 Section 4.3).
   * @return 0–60, or {@code null} if truncated
   */
  public Integer getSecond() {
    return second;
  }

  /**
   * Sets the second. Decimal fractions are not stored (Section 4.3.2).
   * @param second 0–60, or {@code null} if truncated
   */
  public void setSecond(Integer second) {
    this.second = second;
  }

  /**
   * Whether the zone is UTC {@code Z} (RFC 6350 Section 4.3 {@code utc-designator}).
   * @return {@code true} when the value used {@code Z}
   */
  public boolean isUtc() {
    return utc;
  }

  /**
   * Sets the UTC designator flag.
   * @param utc {@code true} when the wire form ends with {@code Z}
   */
  public void setUtc(boolean utc) {
    this.utc = utc;
  }
  //</editor-fold>

  /**
   * {@inheritDoc}
   * <p>
   * Equality includes all date/time components and the UTC flag.
   */
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    DateAndOrTime other = (DateAndOrTime) obj;
    return utc == other.utc
        && Objects.equals(year, other.year)
        && Objects.equals(month, other.month)
        && Objects.equals(day, other.day)
        && Objects.equals(hour, other.hour)
        && Objects.equals(minute, other.minute)
        && Objects.equals(second, other.second);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public int hashCode() {
    return Objects.hash(year, month, day, hour, minute, second, utc);
  }
}
