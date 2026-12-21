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
 * RFC 6350 DATE-AND-OR-TIME. Incomplete dates stay here; complete DATE is
 * {@link LocalDate} and complete TIMESTAMP is {@link Instant} on the property.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class DateAndOrTime {

  private Integer year;
  private Integer month;
  private Integer day;
  private Integer hour;
  private Integer minute;
  private Integer second;
  private boolean utc;

  public DateAndOrTime() {
  }

  public static DateAndOrTime ofDate(Integer year, Integer month, Integer day) {
    DateAndOrTime d = new DateAndOrTime();
    d.year = year;
    d.month = month;
    d.day = day;
    return d;
  }

  public boolean isCompleteDate() {
    return year != null && month != null && day != null && hour == null;
  }

  public LocalDate toLocalDate() {
    if (!isCompleteDate()) {
      return null;
    }
    return LocalDate.of(year, month, day);
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public Integer getYear() {
    return year;
  }

  public void setYear(Integer year) {
    this.year = year;
  }

  public Integer getMonth() {
    return month;
  }

  public void setMonth(Integer month) {
    this.month = month;
  }

  public Integer getDay() {
    return day;
  }

  public void setDay(Integer day) {
    this.day = day;
  }

  public Integer getHour() {
    return hour;
  }

  public void setHour(Integer hour) {
    this.hour = hour;
  }

  public Integer getMinute() {
    return minute;
  }

  public void setMinute(Integer minute) {
    this.minute = minute;
  }

  public Integer getSecond() {
    return second;
  }

  public void setSecond(Integer second) {
    this.second = second;
  }

  public boolean isUtc() {
    return utc;
  }

  public void setUtc(boolean utc) {
    this.utc = utc;
  }
  //</editor-fold>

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

  @Override
  public int hashCode() {
    return Objects.hash(year, month, day, hour, minute, second, utc);
  }
}
