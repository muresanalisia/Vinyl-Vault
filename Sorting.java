package view;

import java.util.ArrayList;
import java.util.Comparator;
import model.Date;
import model.Grouping;
import model.Person;
import model.Record;
import model.Trade;

// Puts lists in the order the app shows them: A to Z, and trades by start date
public class Sorting
{
  public static ArrayList<Record> recordsByTitle(ArrayList<Record> records)
  {
    ArrayList<Record> sorted = new ArrayList<>(records);
    sorted.sort(Comparator.comparing(Record::getTitle, String.CASE_INSENSITIVE_ORDER));
    return sorted;
  }

  public static ArrayList<Grouping> groupingsByName(ArrayList<Grouping> groupings)
  {
    ArrayList<Grouping> sorted = new ArrayList<>(groupings);
    sorted.sort(Comparator.comparing(Grouping::getName, String.CASE_INSENSITIVE_ORDER));
    return sorted;
  }

  public static ArrayList<Person> personsByName(ArrayList<Person> persons)
  {
    ArrayList<Person> sorted = new ArrayList<>(persons);
    sorted.sort(Comparator.comparing(Person::getName, String.CASE_INSENSITIVE_ORDER));
    return sorted;
  }

  // Oldest start date first
  public static ArrayList<Trade> tradesByStart(ArrayList<Trade> trades)
  {
    ArrayList<Trade> sorted = new ArrayList<>(trades);
    sorted.sort(Comparator.comparingInt((Trade trade) -> dateKey(trade.getDateInterval().getStartDate())));
    return sorted;
  }

  // Turns a date into one number (year, then month, then day), so dates compare easily.
  private static int dateKey(Date date)
  {
    return date.getYear() * 10000 + date.getMonth() * 100 + date.getDay();
  }
}
