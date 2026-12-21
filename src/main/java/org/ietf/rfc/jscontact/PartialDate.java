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
 * RFC 9553 PartialDate. Incomplete calendar date; not LocalDate.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class PartialDate extends AbstractJsContactObject {

  private Integer year;
  private Integer month;
  private Integer day;
  private String calendarScale;

  public PartialDate() {
    super("PartialDate");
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
  public String getCalendarScale() {
    return calendarScale;
  }

  public void setCalendarScale(String calendarScale) {
    this.calendarScale = calendarScale;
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
    PartialDate other = (PartialDate) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(year, other.year)
        && Objects.equals(month, other.month)
        && Objects.equals(day, other.day)
        && Objects.equals(calendarScale, other.calendarScale);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), year, month, day, calendarScale);
  }
}
