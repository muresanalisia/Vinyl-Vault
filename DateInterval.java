package model;

public class DateInterval
{
  private Date startDate, dueDate;
  public DateInterval(Date startDate, Date dueDate)
  {
    check(startDate, dueDate);
    this.startDate = startDate;
    this.dueDate = dueDate;
  }

  // Used by the constructor and the setters: the due date cannot be before or the same as the start date.
  private static void check(Date startDate, Date dueDate)
  {
    if (startDate == null || dueDate == null)
      throw new IllegalArgumentException("Start date and due date are required");
    if (!dueDate.isAfter(startDate))
        throw new IllegalArgumentException("The due date must be after the start date");
  }

  public Date getStartDate()
  {
    return startDate;
  }

  public Date getDueDate()
  {
    return dueDate;
  }

  public boolean equals(Object obj)
  {
    if(obj == null || obj.getClass() != getClass())
      return false;
    DateInterval other = (DateInterval) obj;
    return(other.dueDate.equals(dueDate) && other.startDate.equals(startDate));
  }

  public String toString()
  {
    return "Start date: " + startDate + " | due date: " + dueDate;
  }
}
