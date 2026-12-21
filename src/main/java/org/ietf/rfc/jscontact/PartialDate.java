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
package org.ietf.rfc.jscontact;

import java.util.Objects;

/**
 * Complete or partial Gregorian calendar date used as
 * {@link Anniversary#getDate()} (RFC 9553 Section 2.8.1).
 * <p>
 * Represents a complete date, a year, a month in a year, or a day in a month.
 * Not {@link java.time.LocalDate}: omitted year, month, or day is allowed.
 * {@code @type} MUST be {@code "PartialDate"} if set. This is the defaultType
 * of Anniversary {@code date}; omitted {@code @type} on that union is
 * PartialDate (RFC 9553 Section 1.3.4).
 * <p>
 * {@code year}, {@code month}, and {@code day} still MUST be represented in
 * the Gregorian calendar even when {@code calendarScale} names another
 * system.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class PartialDate extends AbstractJsContactObject {

  /**
   * Calendar year (RFC 9553 Section 2.8.1). Optional. UnsignedInt.
   */
  private Integer year;
  /**
   * Calendar month 1–12 (RFC 9553 Section 2.8.1). Optional. If set, either
   * {@link #year} or {@link #day} MUST be set.
   */
  private Integer month;
  /**
   * Calendar month day 1–31 depending on validity within the month and year
   * (RFC 9553 Section 2.8.1). Optional. If set, {@link #month} MUST be set.
   */
  private Integer day;
  /**
   * Calendar system in which this date occurs, in lowercase (RFC 9553 Section
   * 2.8.1). Optional. MUST be a CLDR calendar system name (RFC 7529) or a
   * vendor-specific value. Year, month, and day remain Gregorian.
   */
  private String calendarScale;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "PartialDate"}.
   */
  public PartialDate() {
    super("PartialDate");
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Returns the calendar year (RFC 9553 Section 2.8.1).
   *
   * @return UnsignedInt year; {@code null} if omitted
   */
  public Integer getYear() {
    return year;
  }

  /**
   * Replaces the calendar year (RFC 9553 Section 2.8.1).
   *
   * @param year UnsignedInt year; {@code null} omits the year
   */
  public void setYear(Integer year) {
    this.year = year;
  }
  /**
   * Returns the calendar month (RFC 9553 Section 2.8.1).
   *
   * @return 1–12 inclusive; {@code null} if omitted
   */
  public Integer getMonth() {
    return month;
  }

  /**
   * Replaces the calendar month (RFC 9553 Section 2.8.1).
   *
   * @param month 1–12; {@code null} omits the month. If set, year or day MUST
   *              be set on the wire
   */
  public void setMonth(Integer month) {
    this.month = month;
  }
  /**
   * Returns the calendar day of month (RFC 9553 Section 2.8.1).
   *
   * @return 1–31 depending on month and year; {@code null} if omitted
   */
  public Integer getDay() {
    return day;
  }

  /**
   * Replaces the calendar day of month (RFC 9553 Section 2.8.1).
   *
   * @param day 1–31; {@code null} omits the day. If set, month MUST be set on
   *            the wire
   */
  public void setDay(Integer day) {
    this.day = day;
  }
  /**
   * Returns the calendar system name (RFC 9553 Section 2.8.1).
   *
   * @return lowercase CLDR or vendor calendar name; {@code null} if unset
   */
  public String getCalendarScale() {
    return calendarScale;
  }

  /**
   * Replaces the calendar system name (RFC 9553 Section 2.8.1).
   *
   * @param calendarScale lowercase CLDR or vendor name; {@code null} clears
   *                      the field
   */
  public void setCalendarScale(String calendarScale) {
    this.calendarScale = calendarScale;
  }
  //</editor-fold>

  /**
   * {@inheritDoc} Also compares {@code year}, {@code month}, {@code day}, and
   * {@code calendarScale}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields and the four date fields are
   *         equal
   */
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    PartialDate other = (PartialDate) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(year, other.year)
        && Objects.equals(month, other.month)
        && Objects.equals(day, other.day)
        && Objects.equals(calendarScale, other.calendarScale);
  }

  /**
   * {@inheritDoc} Mixes in {@code year}, {@code month}, {@code day}, and
   * {@code calendarScale}.
   *
   * @return hash of superclass plus the four date fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), year, month, day, calendarScale);
  }
}
