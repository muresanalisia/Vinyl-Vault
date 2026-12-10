package view;

import java.time.LocalDate;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.Scene;
import javafx.util.StringConverter;

import model.Date;
import model.DateInterval;
import model.ModelManager;
import model.Person;
import model.Trade;

// Edits the person, dates and notes of one existing loan or borrowing
public class EditTradeViewController implements ViewController
{
  private Scene scene;
  private ViewHandler viewHandler;
  private ModelManager modelManager;
  private Trade editing;

  @FXML private Label tradeLabel;
  @FXML private Label messageLabel;
  @FXML private ComboBox<Person> personBox;
  @FXML private DatePicker startPicker;
  @FXML private DatePicker duePicker;
  @FXML private TextField notesField;

  public void init(ViewHandler viewHandler, Scene scene, ModelManager modelManager)
  {
    this.viewHandler = viewHandler;
    this.modelManager = modelManager;
    this.scene = scene;

    personBox.setConverter(new StringConverter<Person>()
    {
      public String toString(Person person)
      {
        return person == null ? "" : person.getName();
      }

      public Person fromString(String text)
      {
        return null;
      }
    });
    reset();
  }

  public void reset()
  {
    if (personBox == null)
      return;
    personBox.getItems().setAll(Sorting.personsByName(modelManager.getAllPersons()));
  }

  // Fills the form with the trade's current values
  public void startEdit(Trade trade)
  {
    editing = trade;
    String kind = trade.isLent() ? "Lent" : "Borrowed";
    tradeLabel.setText(trade.getRecord().getTitle() + " - " + trade.getRecord().getArtistsText()
        + "   (" + kind + ")");
    reset();
    personBox.setValue(trade.getPerson());
    startPicker.setValue(toLocal(trade.getDateInterval().getStartDate()));
    duePicker.setValue(toLocal(trade.getDateInterval().getDueDate()));
    notesField.setText(trade.getNotes() == null ? "" : trade.getNotes());
    messageLabel.setText("");
  }

  // Checks the form through the model, then saves. If the model rejects it, the error is shown.
  @FXML private void onSave()
  {
    messageLabel.setText("");
    try
    {
      LocalDate start = startPicker.getValue();
      LocalDate due = duePicker.getValue();
      if (start == null || due == null)
        throw new IllegalArgumentException("Pick a start date and a due date.");
      DateInterval interval = new DateInterval(toDate(start), toDate(due));

      Person person = personBox.getValue();
      if (person == null)
        throw new IllegalArgumentException("Choose a person.");

      modelManager.editTrade(editing, person, interval, notesField.getText());
    }
    catch (Exception e)
    {
      messageLabel.setText(e.getMessage());
      return;
    }
    viewHandler.openView("trades");
  }

  @FXML private void onBack()
  {
    viewHandler.openView("trades");
  }

  private Date toDate(LocalDate date)
  {
    return new Date(date.getDayOfMonth(), date.getMonthValue(), date.getYear());
  }

  private LocalDate toLocal(Date date)
  {
    return LocalDate.of(date.getYear(), date.getMonth(), date.getDay());
  }

  public Scene getScene()
  {
    return scene;
  }
}
