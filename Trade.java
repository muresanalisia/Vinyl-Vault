package model;

public class Trade
{
  private String type;
  private String notes;
  private model.Record record;
  private Person person;
  private DateInterval dateInterval;
  private Date returnDate;
  private String recordBarcode;
  private String personEmail;
  private boolean addedByBorrow = false;

  // Creates a loan or a borrowing. The barcode and email are stored too, so the trade can be linked
  // back to its record and person after the file is loaded.
  public Trade(String type, Record record, Person person,
      DateInterval dateInterval, String notes)
  {
    if (type == null ||
        (!type.equalsIgnoreCase("Lent")
            && !type.equalsIgnoreCase("Borrowed")))
    {
      throw new IllegalArgumentException(
          "Type must be either 'Lent' or 'Borrowed'.");
    }

    if (record == null)
    {
      throw new IllegalArgumentException("Record is required.");
    }

    if (person == null)
    {
      throw new IllegalArgumentException("Person is required.");
    }

    if (dateInterval == null)
    {
      throw new IllegalArgumentException("Dates are required.");
    }
    
    this.type = type;
    this.record = record;
    this.person = person;
    this.dateInterval = dateInterval;
    this.notes = notes;
    this.returnDate = null;
    this.recordBarcode = record.getBarcode();
    this.personEmail = person.getEmail();
  }

  public String getPersonEmail()
  {
    return personEmail;
  }

  // After loading from the file, points this trade at the real record and person in the vault.
  void relink(model.Record record, Person person)
  {
    if (record == null || person == null)
    {
        throw new IllegalArgumentException("Record and person must exist.");
    }
    this.record = record;
    this.person = person;
}

  public String getType()
  {
    return type;
  }

  public model.Record getRecord()
  {
    return record;
  }

  public Person getPerson()
  {
    return person;
  }

  public DateInterval getDateInterval()
  {
    return dateInterval;
  }

  public String getNotes()
  {
    return notes;
  }

  public Date getReturnDate()
  {
    return returnDate;
  }

  public boolean isLent()
  {
    return type != null && type.equalsIgnoreCase("Lent");
  }

  public boolean isBorrowed()
  {
    return type != null && type.equalsIgnoreCase("Borrowed");
  }

  // Stores the return date. It cannot be earlier than the start of the loan.
  public void returnRecord(Date returnDate)
  {
    if (isReturned())
    {
      throw new IllegalStateException(
          "This trade has already been returned.");
    }

    if (returnDate == null)
    {
      throw new IllegalArgumentException(
          "Return date is required.");
    }

    if (returnDate.isBefore(dateInterval.getStartDate()))
    {
      throw new IllegalArgumentException(
          "Return date cannot be before the start date.");
    }
    
    this.returnDate = returnDate;
  }

  // Changes who the trade is with, its dates and notes. A returned trade must still
  // have its return date on or after the new start date.
  void changeDetails(Person person, DateInterval dateInterval, String notes)
  {
    if (person == null || dateInterval == null)
    {
      throw new IllegalArgumentException("Person and dates are required.");
    }
    if (isReturned() && returnDate.isBefore(dateInterval.getStartDate()))
    {
      throw new IllegalArgumentException(
          "Return date cannot be before the start date.");
    }

    this.person = person;
    this.personEmail = person.getEmail();
    this.dateInterval = dateInterval;
    this.notes = notes;
  }

  // Set when borrowing added the record to the collection
  void markAddedByBorrow()
  {
    this.addedByBorrow = true;
  }

  public boolean wasAddedByBorrow()
  {
    return addedByBorrow;
  }

  public boolean isReturned()
  {
    return returnDate != null;
  }

  // True when the record is still out and today is later than the due date.
  public boolean isOverdue(Date today)
  {
    return !isReturned()
        && today.after(dateInterval.getDueDate());
  }

  public String toString()
  {
    return "Type: " + type
        + " | model.Record: " + record
        + " | model.Person: " + person
        + " | model.Date interval: " + dateInterval
        + " | Notes: " + notes
        + " | Return date: " + returnDate;
  }
}
