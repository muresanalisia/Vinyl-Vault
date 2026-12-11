package model;

import java.util.ArrayList;

public class Statistics
{
  // Records that were lent out the most during the last year (only counts loans that started
  // within the last year). Several results if there is a tie.
  public ArrayList<StatResult> getMostLentOutRecords(TradeList trades, Date today)
  {
    ArrayList<model.Record> records = new ArrayList<>();
    ArrayList<Integer> counts = new ArrayList<>();

    if (trades == null || today == null)
      return new ArrayList<>();

    Date oneYearAgo = today.minusYears(1);

    for (int i = 0; i < trades.size(); i++)
    {
      Trade trade = trades.getTrade(i);
      if (trade == null || !trade.isLent())
        continue;
      if (trade.getDateInterval().getStartDate().isBefore(oneYearAgo))
        continue;

      model.Record record = trade.getRecord();
      int index = records.indexOf(record);
      if (index != -1)
        counts.set(index, counts.get(index) + 1);
      else
      {
        records.add(record);
        counts.add(1);
      }
    }

    int maxCount = 0;
    for (int i = 0; i < counts.size(); i++)
    {
      if (counts.get(i) > maxCount)
        maxCount = counts.get(i);
    }

    ArrayList<StatResult> mostLent = new ArrayList<>();
    for (int i = 0; i < records.size(); i++)
    {
      if (counts.get(i) == maxCount && maxCount > 0)
      {
        model.Record record = records.get(i);

        String name = record.getTitle() + " (" + record.getArtistsText();
        if (record.getYear() != 0)
          name += ", " + record.getYear();
        name += ")";

        mostLent.add(new StatResult(name, maxCount));
      }
    }

    return mostLent;
  }

  // The active record with the oldest release year. Records without a year are left out.
  public Record getOldestRecord(RecordList records)
  {
    Record oldest = null;
    if (records != null)
    {
      for (Record record : records.getActiveRecords())
      {
        if (record.getYear() != 0 && (oldest == null || record.getYear() < oldest.getYear()))
          oldest = record;
      }
    }
    return oldest;
  }

  // The active record with the newest release year. Records without a year are left out.
  public Record getNewestRecord(RecordList records)
  {
    Record newest = null;
    if (records != null)
    {
      for (Record record : records.getActiveRecords())
      {
        if (record.getYear() != 0 && (newest == null || record.getYear() > newest.getYear()))
          newest = record;
      }
    }
    return newest;
  }

  // Active records that have never been the record of a lent trade (borrowing does not count).
  public ArrayList<Record> getNeverLentOut(RecordList records, TradeList trades)
  {
    ArrayList<Record> neverLent = new ArrayList<>();
    if (records == null)
      return neverLent;

    for (Record record : records.getActiveRecords())
    {
      boolean wasLent = false;
      if (trades != null)
      {
        for (Trade trade : trades.getAllTrades())
        {
          if (trade.isLent() && trade.getRecord().isSameVinyl(record))
          {
            wasLent = true;
            break;
          }
        }
      }
      if (!wasLent)
        neverLent.add(record);
    }
    return neverLent;
  }

  // A record with two genres counts once for each genre.
  public ArrayList<StatResult> getMostCommonGenres(RecordList records)
  {
    ArrayList<String> genres = new ArrayList<>();
    if (records != null)
    {
      ArrayList<model.Record> active = records.getActiveRecords();
      for (int i = 0; i < active.size(); i++)
        genres.addAll(active.get(i).getGenres());
    }
    return mostCommon(genres);
  }

  // Records without a year are left out.
  public ArrayList<StatResult> getMostCommonDecades(RecordList records)
  {
    ArrayList<String> decades = new ArrayList<>();
    if (records != null)
    {
      ArrayList<model.Record> active = records.getActiveRecords();
      for (int i = 0; i < active.size(); i++)
      {
        if (active.get(i).getYear() != 0)
          decades.add(active.get(i).getDecade());
      }
    }
    return mostCommon(decades);
  }

  public ArrayList<StatResult> getMostCommonArtists(RecordList records)
  {
    ArrayList<String> artists = new ArrayList<>();
    if (records != null)
    {
      ArrayList<Record> active = records.getActiveRecords();
      for (int i = 0; i < active.size(); i++)
        artists.addAll(active.get(i).getArtists());
    }
    return mostCommon(artists);
  }

  // The groupings with the most records. Several results if there is a tie. Empty groupings are left out.
  public ArrayList<StatResult> getLargestGroupings(ArrayList<Grouping> groupings)
  {
    ArrayList<StatResult> largest = new ArrayList<>();
    int maxSize = 0;
    for (Grouping grouping : groupings)
    {
      if (grouping.size() > maxSize)
        maxSize = grouping.size();
    }
    if (maxSize == 0)
      return largest;

    for (Grouping grouping : groupings)
    {
      if (grouping.size() == maxSize)
        largest.add(new StatResult(grouping.getName(), maxSize));
    }
    return largest;
  }

  // Private helper that handles the counting and finding max occurrences
  private ArrayList<StatResult> mostCommon(ArrayList<String> items)
  {
    ArrayList<String> uniqueItems = new ArrayList<>();
    ArrayList<Integer> counts = new ArrayList<>();

    for (int i = 0; i < items.size(); i++)
    {
      String item = items.get(i);
      if (item != null && !item.isEmpty())
      {
        int index = uniqueItems.indexOf(item);
        if (index != -1)
          counts.set(index, counts.get(index) + 1);
        else
        {
          uniqueItems.add(item);
          counts.add(1);
        }
      }
    }
    
    int maxCount = 0;
    for (int i = 0; i < counts.size(); i++)
      if (counts.get(i) > maxCount)
        maxCount = counts.get(i);

    ArrayList<StatResult> result = new ArrayList<>();
    for (int i = 0; i < uniqueItems.size(); i++)
      if (counts.get(i) == maxCount)
        result.add(new StatResult(uniqueItems.get(i), maxCount));

    return result;
  }
}
