package model;

import java.time.LocalDate;

public class Date
{
  private int day, month, year;

  // Rejects impossible dates
  public Date(int day, int month, int year)
  {
    if (year < 1 || year > 9999)
      throw new IllegalArgumentException("Invalid year: " + year);
    if (month < 1 || month > 12)
      throw new IllegalArgumentException("Invalid month: " + month);
    if (day < 1 || day > daysInMonth(month, year))
      throw new IllegalArgumentException("Invalid day: " + day);

    this.day = day;
    this.month = month;
    this.year = year;
  }

  // Goes back a number of years. 29 February becomes 28 February if the earlier year is not a leap year.
  public Date minusYears(int years)
  {
    int newYear = year - years;
    if (newYear < 1 || newYear > 9999)
      throw new IllegalArgumentException("Invalid year: " + newYear);
    int newDay = Math.min(day, daysInMonth(month, newYear));
    return new Date(newDay, month, newYear);
  }

  public int getDay()
  {
    return day;
  }

  public int getMonth()
  {
    return month;
  }

  public int getYear()
  {
    return year;
  }

  public boolean isBefore(Date other)
  {
    if (year != other.year)
      return year < other.year;
    if (month != other.month)
      return month < other.month;
    return day < other.day;
  }

  public boolean after(Date other)
  {
    return other.isBefore(this);
  }

  public Date copy()
  {
    return new Date(this.day, this.month, this.year);
  }

  public static Date today()
  {
    LocalDate currentDate = LocalDate.now();
    int currentDay = currentDate.getDayOfMonth();
    int currentMonth = currentDate.getMonthValue();
    int currentYear = currentDate.getYear();
    return new Date(currentDay, currentMonth, currentYear);
  }

  public boolean equals(Object obj)
  {
    if(obj == null || getClass() != obj.getClass())
      return false;
    Date other = (Date)obj;
    return day == other.day && month == other.month && year == other.year;
  }

  public String toString()
  {
    return day + "." + month + "." + year;
  }

  // Leap years are divisible by 4, except century years, which must also be divisible by 400.
  public static boolean isLeapYear(int year)
  {
    if (year %4 != 0)
      return false;
    else if (year % 100 == 0)
    {
      return year % 400 == 0;
    }
    else
      return true;
  }

  public static int daysInMonth(int month, int year)
  {
    switch (month)
    {
      case 2:
        return isLeapYear(year) ? 29 : 28;
      case 4, 6, 9, 11:
        return 30;
      case 1, 3, 5, 7, 8, 10, 12:
        return 31;
      default:
        throw new IllegalArgumentException("Invalid month: " + month);
    }
  }

}
