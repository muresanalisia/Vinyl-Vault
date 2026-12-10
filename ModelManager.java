package model;

import utils.MyFileHandler;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;

public class ModelManager
{
  private String fileName;
  private VinylVault vault;
  private Statistics statistics;

  public ModelManager(String fileName)
  {
    this.fileName = fileName;
    this.statistics = new Statistics();
    this.vault = loadVinylVault();
  }

  // Reads the saved file. If there is no file yet, starts with an empty vault instead of failing.
  private VinylVault loadVinylVault()
  {
    if (!Files.exists(Paths.get(fileName)))
    {
      return new VinylVault();
    }

    try
    {
      VinylVault loaded = MyFileHandler.readFromJson(fileName, VinylVault.class);
      if (loaded == null || !loaded.isComplete())
      {
        throw new IllegalStateException("The file " + fileName + " is missing some data.");
      }
      relinkTrades(loaded);
      return loaded;
    }
    catch (IOException e)
    {
      throw new IllegalStateException("Could not load " + fileName + ": " + e.getMessage());
    }
  }

  // After loading, trades hold copies of records and persons.
  // Point each trade at the real record and person in the vault.
  private void relinkTrades(VinylVault loaded)
  {
    for (Trade trade : loaded.getAllTrades().getAllTrades())
    {
      Record record = loaded.getAllRecords().findSameVinyl(trade.getRecord());
      Person person = loaded.getAllPersons().getPersonByEmail(trade.getPersonEmail());

      if (person == null)
      {
        throw new IllegalStateException("A trade in " + fileName + " points to a missing person.");
      }
      if (record == null)
      {
        // A returned borrowed record may have left the collection; keep the trade's own copy
        if (!trade.isReturned())
        {
          throw new IllegalStateException("A trade in " + fileName + " points to a missing record.");
        }
        continue;
      }
      trade.relink(record, person);
    }
  }

  // Writes the whole vault to the JSON file. Called after every change that should be kept.
  private void save()
  {
    try
    {
      MyFileHandler.writeToJson(fileName, vault);
    }
    catch (IOException e)
    {
      throw new IllegalStateException("Could not save file: " + e.getMessage());
    }
  }

  private void requireRecord(Record record)
  {
    if (record == null)
    {
      throw new IllegalArgumentException("Record is required.");
    }
  }

  private void requireGrouping(Grouping grouping)
  {
    if (grouping == null)
    {
      throw new IllegalArgumentException("Grouping is required.");
    }
  }

  private void requirePerson(Person person)
  {
    if (person == null)
    {
      throw new IllegalArgumentException("Person is required.");
    }
  }

  // Records

  public ArrayList<Record> getActiveRecords()
  {
    return vault.getAllRecords().getActiveRecords();
  }

  public ArrayList<Record> getArchivedRecords()
  {
    return vault.getAllRecords().getArchivedRecords();
  }

  public ArrayList<Record> searchRecords(String field, String text, boolean includeArchived)
  {
    return vault.getAllRecords().search(field, text, includeArchived);
  }

  public ArrayList<Record> searchArchivedRecords(String field, String text)
  {
    return vault.getAllRecords().searchArchived(field, text);
  }

  public void addRecord(Record record)
  {
    requireRecord(record);

    if (record.isArchived())
    {
      throw new IllegalStateException("Archived records cannot be added.");
    }
    if (vault.getAllRecords().findSameVinyl(record) != null)
    {
      throw new IllegalStateException("This record is already in the collection.");
    }

    vault.getAllRecords().addRecord(record);
    save();
  }

  // A record cannot be removed while it is out on loan.
  public void removeRecord(Record record)
  {
    requireRecord(record);

    if (vault.getAllRecords().findSameVinyl(record) == null)
    {
      throw new IllegalStateException("Record is not in the collection.");
    }
    if (getActiveTradeFor(record) != null)
    {
      throw new IllegalStateException("Return the record before removing it.");
    }

    vault.getAllRecords().removeRecord(record);
    save();
  }

  // Deletes the record for good. It is also taken out of every grouping (active and archived).
  // Past loans of it are kept as history. Not allowed while the record is on loan.
  public void deleteRecordPermanently(Record record)
  {
    requireRecord(record);

    if (vault.getAllRecords().findSameVinyl(record) == null)
    {
      throw new IllegalStateException("Record is not in the collection.");
    }
    if (getActiveTradeFor(record) != null)
    {
      throw new IllegalStateException("Return the record before deleting it.");
    }

    for (Grouping grouping : vault.getAllGroupings().getActiveGroupings())
    {
      removeMatchingRecord(grouping, record);
    }
    for (Grouping grouping : vault.getAllGroupings().getArchivedGroupings())
    {
      removeMatchingRecord(grouping, record);
    }

    vault.getAllRecords().removeRecord(vault.getAllRecords().findSameVinyl(record));
    save();
  }

  private void removeMatchingRecord(Grouping grouping, Record record)
  {
    for (Record inGrouping : grouping.getAllRecords())
    {
      if (inGrouping.isSameVinyl(record))
        grouping.removeRecord(inGrouping);
    }
  }

  // Archived records are hidden from the collection but kept. Not allowed while the record is on loan.
  public void archiveRecord(Record record)
  {
    requireRecord(record);

    Record inCollection = vault.getAllRecords().findSameVinyl(record);
    if (inCollection == null)
    {
      throw new IllegalStateException("model.Record is not in the collection.");
    }
    if (getActiveTradeFor(record) != null)
    {
      throw new IllegalStateException("Return the record before archiving it.");
    }

    inCollection.archive();
    save();
  }

  public void unarchiveRecord(Record record)
  {
    requireRecord(record);

    if (vault.getAllRecords().findSameVinyl(record) == null)
    {
      throw new IllegalStateException("model.Record is not in the collection.");
    }
    if (!record.isArchived())
    {
      throw new IllegalStateException("This record is not archived.");
    }

    record.unarchive();
    save();
  }

  public Trade getActiveTradeFor(Record record)
  {
    return vault.getAllTrades().getActiveTradeForRecord(record);
  }

  // model.Statistics

  public ArrayList<StatResult> getMostCommonGenres()
  {
    return statistics.getMostCommonGenres(vault.getAllRecords());
  }

  public ArrayList<StatResult> getMostCommonDecades()
  {
    return statistics.getMostCommonDecades(vault.getAllRecords());
  }

  public ArrayList<StatResult> getMostCommonArtists()
  {
    return statistics.getMostCommonArtists(vault.getAllRecords());
  }

  public ArrayList<StatResult> getMostLentOutRecords()
  {
    return statistics.getMostLentOutRecords(vault.getAllTrades(), Date.today());
  }

  public ArrayList<StatResult> getLargestGroupings()
  {
    return statistics.getLargestGroupings(getGroupings());
  }

  public Record getOldestRecord()
  {
    return statistics.getOldestRecord(vault.getAllRecords());
  }

  public Record getNewestRecord()
  {
    return statistics.getNewestRecord(vault.getAllRecords());
  }

  public ArrayList<Record> getNeverLentOutRecords()
  {
    return statistics.getNeverLentOut(vault.getAllRecords(), vault.getAllTrades());
  }

  // model.Wishlist

  public ArrayList<Record> getWishlist()
  {
    return vault.getAllWishlist().getAllRecords();
  }

  public ArrayList<Record> searchWishlist(String field, String text)
  {
    return vault.getAllWishlist().search(field, text);
  }

  public void addToWishlist(Record record)
  {
    requireRecord(record);

    if (record.isArchived())
    {
      throw new IllegalStateException("Archived records cannot be added.");
    }
    if (vault.getAllRecords().findSameVinyl(record) != null)
    {
      throw new IllegalStateException("This record is already in the collection.");
    }

    vault.getAllWishlist().addRecord(record);
    save();
  }

  public void removeFromWishlist(Record record)
  {
    requireRecord(record);

    if (vault.getAllWishlist().findSameVinyl(record) == null)
    {
      throw new IllegalStateException("model.Record is not in the wishlist.");
    }

    vault.getAllWishlist().removeRecord(record);
    save();
  }

  // Loans

  public ArrayList<Trade> getAllTrades()
  {
    return vault.getAllTrades().getAllTrades();
  }

  public ArrayList<Trade> getActiveLentTrades()
  {
    return vault.getAllTrades().getActiveLentTrades();
  }

  public ArrayList<Trade> getActiveBorrowedTrades()
  {
    return vault.getAllTrades().getActiveBorrowedTrades();
  }

  public ArrayList<Trade> getTradeHistory()
  {
    return vault.getAllTrades().getHistory();
  }

  // Trades still out whose due date has passed.
  public ArrayList<Trade> getOverdueTrades()
  {
    return vault.getAllTrades().getOverdueTrades(Date.today());
  }

  // The dates can be in the past, but the start date must be before the due date.
  private void checkDates(DateInterval interval)
  {
    if (interval == null)
    {
      throw new IllegalArgumentException("Dates are required.");
    }
    if (!interval.getStartDate().isBefore(interval.getDueDate()))
    {
      throw new IllegalArgumentException("The start date must be before the due date.");
    }
  }

  // Changes the person, dates and notes of an existing trade. The record and the type stay the same.
  public void editTrade(Trade trade, Person person, DateInterval interval, String notes)
  {
    if (trade == null)
    {
      throw new IllegalArgumentException("model.Trade is required.");
    }
    if (!vault.getAllTrades().getAllTrades().contains(trade))
    {
      throw new IllegalStateException("model.Trade is not in the system.");
    }
    requirePerson(person);
    if (vault.getAllPersons().find(person) == null)
    {
      throw new IllegalStateException("model.Person is not in the system.");
    }
    checkDates(interval);

    trade.changeDetails(person, interval, notes);
    save();
  }

  // Checks that are shared by lending and borrowing
  private void checkNewTrade(Record record, Person person, DateInterval interval)
  {
    requireRecord(record);
    requirePerson(person);

    checkDates(interval);
    if (vault.getAllPersons().find(person) == null)
    {
      throw new IllegalStateException("model.Person is not in the system.");
    }
    if (record.isArchived())
    {
      throw new IllegalStateException("Archived records cannot be traded.");
    }
    if (getActiveTradeFor(record) != null)
    {
      throw new IllegalStateException("This record already has an active trade.");
    }
  }

  // Creates a 'Lent' trade. The record must already be in the collection.
  public void lendRecord(Record record, Person person, DateInterval interval, String notes)
  {
    checkNewTrade(record, person, interval);

    if (vault.getAllRecords().findSameVinyl(record) == null)
    {
      throw new IllegalStateException("model.Record is not in the collection.");
    }

    vault.getAllTrades().addTrade(new Trade("Lent", record, person, interval, notes));
    save();
  }

  // Creates a 'Borrowed' trade. If the record is not in the collection, it is added and marked, so it
  // can be removed again when returned.
  public void borrowRecord(Record record, Person person, DateInterval interval, String notes)
  {
    checkNewTrade(record, person, interval);

    // a borrowed record is kept in the collection while you have it
    Trade trade = new Trade("Borrowed", record, person, interval, notes);
    if (vault.getAllRecords().findSameVinyl(record) == null)
    {
      vault.getAllRecords().addRecord(record);
      trade.markAddedByBorrow();
    }

    vault.getAllTrades().addTrade(trade);
    save();
  }

  // Marks the loan as returned. A borrowed record that was only added to the collection because of
  // the loan is removed from the collection again.
  public void returnRecord(Trade trade, Date returnDate)
  {
    if (trade == null)
    {
      throw new IllegalArgumentException("model.Trade is required.");
    }
    if (!vault.getAllTrades().getAllTrades().contains(trade))
    {
      throw new IllegalStateException("model.Trade is not in the system.");
    }

    trade.returnRecord(returnDate);

    // a borrowed record that was only in the collection because of the loan leaves it
    if (trade.isBorrowed() && trade.wasAddedByBorrow())
    {
      Record stored = vault.getAllRecords().findSameVinyl(trade.getRecord());
      if (stored != null)
      {
        vault.getAllRecords().removeRecord(stored);
      }
    }
    save();
  }

  public void removeTrade(Trade trade)
  {
    if (trade == null)
    {
      throw new IllegalArgumentException("model.Trade is required.");
    }
    if (!vault.getAllTrades().getAllTrades().contains(trade))
    {
      throw new IllegalStateException("model.Trade is not in the system.");
    }

    vault.getAllTrades().removeTrade(trade);
    save();
  }

  // Groupings

  public ArrayList<Grouping> getGroupings()
  {
    return vault.getAllGroupings().getActiveGroupings();
  }

  public ArrayList<Grouping> getArchivedGroupings()
  {
    return vault.getAllGroupings().getArchivedGroupings();
  }

  public ArrayList<Grouping> searchGroupings(String text)
  {
    return vault.getAllGroupings().search(text, false);
  }

  public ArrayList<Grouping> searchArchivedGroupings(String text)
  {
    return vault.getAllGroupings().search(text, true);
  }

  public void createGrouping(String name)
  {
    if (name == null || name.trim().isEmpty())
    {
      throw new IllegalArgumentException("model.Grouping name is required.");
    }
    if (vault.getAllGroupings().getGroupingByName(name) != null)
    {
      throw new IllegalStateException("A grouping with this name already exists.");
    }

    vault.getAllGroupings().addGrouping(new Grouping(name));
    save();
  }

  public void removeGrouping(Grouping grouping)
  {
    requireGrouping(grouping);

    if (vault.getAllGroupings().getGroupingByName(grouping.getName()) == null)
    {
      throw new IllegalStateException("model.Grouping is not in the system.");
    }

    vault.getAllGroupings().removeGrouping(grouping);
    save();
  }

  public void archiveGrouping(Grouping grouping)
  {
    requireGrouping(grouping);

    if (grouping.isArchived())
    {
      throw new IllegalStateException("model.Grouping is already archived.");
    }

    grouping.archive();
    save();
  }

  public void unarchiveGrouping(Grouping grouping)
  {
    requireGrouping(grouping);

    if (!grouping.isArchived())
    {
      throw new IllegalStateException("model.Grouping is not archived.");
    }

    grouping.unarchive();
    save();
  }

  public void addRecordToGrouping(Record record, Grouping grouping)
  {
    requireRecord(record);
    requireGrouping(grouping);

    if (grouping.isArchived())
    {
      throw new IllegalStateException("Archived groupings cannot be changed.");
    }
    if (vault.getAllRecords().findSameVinyl(record) == null)
    {
      throw new IllegalStateException("model.Record is not in the collection.");
    }

    grouping.addRecord(record);
    save();
  }

  public void removeRecordFromGrouping(Record record, Grouping grouping)
  {
    requireRecord(record);
    requireGrouping(grouping);

    grouping.removeRecord(record);
    save();
  }

  // Saves changes made directly to a record or grouping object
  public void saveChanges()
  {
    save();
  }

  // Persons

  public ArrayList<Person> getAllPersons()
  {
    return vault.getAllPersons().getAllPersons();
  }

  public boolean hasActiveTradeWithPerson(Person person)
  {
    return vault.getAllTrades().hasActiveTradeWithPerson(person);
  }

  public void addPerson(Person person)
  {
    requirePerson(person);

    vault.getAllPersons().addPerson(person);
    save();
  }

  public void removePerson(Person person)
  {
    requirePerson(person);

    if (vault.getAllPersons().find(person) == null)
    {
      throw new IllegalStateException("model.Person is not in the system.");
    }
    if (hasActiveTradeWithPerson(person))
    {
      throw new IllegalStateException("Return all records before removing this person.");
    }

    vault.getAllPersons().removePerson(person);
    save();
  }
}
