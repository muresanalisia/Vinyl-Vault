package model;

import java.util.ArrayList;

public class RecordList
{
  private ArrayList<model.Record> recordList;
  public RecordList()
  {
    this.recordList = new ArrayList<>();
  }

  public void addRecord(model.Record record)
  {
    if (record == null)
      throw new IllegalArgumentException("Record is missing");
    recordList.add(record);
  }

  public void removeRecord(model.Record record)
  {
    recordList.remove(record);
  }

  public model.Record getRecord(int index)
  {
    return recordList.get(index);
  }

  public ArrayList<model.Record> getAllRecords()
  {
    return recordList;
  }

  public ArrayList<model.Record> getActiveRecords()
  {
    ArrayList<model.Record> activeRecords = new ArrayList<>();
    for (model.Record record : recordList)
    {
      if (!record.isArchived())
        activeRecords.add(record);
    }
    return activeRecords;
  }

  public ArrayList<model.Record> getArchivedRecords()
  {
    ArrayList<model.Record> archivedRecords = new ArrayList<>();
    for (model.Record record : recordList)
    {
      if (record.isArchived())
        archivedRecords.add(record);
    }
    return archivedRecords;
  }

  // Finds the record that is the same vinyl as the one given, or null if there is none.
  public model.Record findSameVinyl(model.Record other)
  {
    for (model.Record record : recordList)
    {
      if (record.isSameVinyl(other))
        return record;
    }
    return null;
  }

  public int size()
  {
    return recordList.size();
  }

  public String toString()
  {
    String s = "";
    for(model.Record record : recordList)
    {
      s += record.toString() + '\n';
    }
    return s;
  }

  // Partial search that ignores upper/lower case. An empty text matches every record.
  public ArrayList<model.Record> search(String field, String text, boolean includeArchived)
  {
    ArrayList<model.Record> results = new ArrayList<>();
    String searchText = text == null ? "" : text.toLowerCase().trim();

    for(model.Record record : recordList)
    {
      if((includeArchived || !record.isArchived()) && matches(record, field, searchText))
        results.add(record);
    }
    return results;
  }

  // Same search, but only in the archived records (used by the archive page)
  public ArrayList<model.Record> searchArchived(String field, String text)
  {
    ArrayList<model.Record> results = new ArrayList<>();
    String searchText = text == null ? "" : text.toLowerCase().trim();

    for(Record record : recordList)
    {
      if(record.isArchived() && matches(record, field, searchText))
        results.add(record);
    }
    return results;
  }

  // Also used by wishlist.search
  public static boolean matches(model.Record record, String field, String searchText)
  {
    String toSearch;

    if (field == null)
      field = "";

    switch(field)
    {
      case "Title":
        toSearch = record.getTitle();
        break;
      case "Artist":
        toSearch = record.getArtistsText();
        break;
      case "Year":
        toSearch = record.getYear() == 0 ? "" : "" + record.getYear();
        break;
      case "Version":
        toSearch = record.getVersion();
        break;
      case "Genre":
        toSearch = record.getGenresText();
        break;
      case "Barcode":
        toSearch = record.getBarcode();
        break;
      default:
        toSearch = record.getTitle() + " "
            + record.getArtistsText() + " "
            + (record.getYear() == 0 ? "" : record.getYear()) + " "
            + record.getVersion() + " "
            + record.getGenresText() + " "
            + record.getBarcode();
    }
    return toSearch.toLowerCase().contains(searchText);
  }
}
