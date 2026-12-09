package view;

import java.time.LocalDate;

import javafx.collections.FXCollections;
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
import model.Record;

// Lend a record out, or borrow one from someone
public class TradeViewController implements ViewController
{
  private static final String LEND = "Lend out";
  private static final String BORROW = "Borrow";

  private Scene scene;
  private ViewHandler viewHandler;
  private ModelManager modelManager;
  private Record record;

  @FXML private Label recordLabel;
  @FXML private Label messageLabel;
  @FXML private ComboBox<String> typeBox;
  @FXML private ComboBox<Person> personBox;
  @FXML private TextField newNameField;
  @FXML private TextField newEmailField;
  @FXML private TextField newPhoneField;
  @FXML private DatePicker startPicker;
  @FXML private DatePicker duePicker;
  @FXML private TextField notesField;

  public void init(ViewHandler viewHandler, Scene scene, ModelManager modelManager)
  {
    this.viewHandler = viewHandler;
    this.modelManager = modelManager;
    this.scene = scene;

    typeBox.getItems().setAll(LEND, BORROW);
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
    if (typeBox == null)
      return;
    personBox.getItems().setAll(Sorting.personsByName(modelManager.getAllPersons()));
  }

  public void startFor(Record record)
  {
    this.record = record;
    recordLabel.setText(record.getTitle() + " - " + record.getArtistsText());
    typeBox.setValue(LEND);
    reset();
    personBox.setValue(null);
    newNameField.clear();
    newEmailField.clear();
    newPhoneField.clear();
    startPicker.setValue(LocalDate.now());
    duePicker.setValue(null);
    notesField.clear();
    messageLabel.setText("");
  }

  // Checks the dates, then lends or borrows the record. If the model rejects it, the error is shown.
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
        throw new IllegalArgumentException("Choose a person or add a new one.");

      if (LEND.equals(typeBox.getValue()))
        modelManager.lendRecord(record, person, interval, notesField.getText());
      else
        modelManager.borrowRecord(record, person, interval, notesField.getText());
    }
    catch (Exception e)
    {
      messageLabel.setText(e.getMessage());
      return;
    }
    viewHandler.openRecordView(record);
  }

  // Saves a new person straight away and selects them in the list.
  @FXML private void onAddPerson()
  {
    messageLabel.setText("");
    try
    {
      Person person = new Person(newNameField.getText(), newEmailField.getText(), newPhoneField.getText());
      modelManager.addPerson(person);
      newNameField.clear();
      newEmailField.clear();
      newPhoneField.clear();
      reset();
      personBox.setValue(person);
      messageLabel.setText("Added " + person.getName() + ".");
    }
    catch (IllegalArgumentException | IllegalStateException e)
    {
      messageLabel.setText(e.getMessage());
    }
  }

  @FXML private void onBack()
  {
    viewHandler.openRecordView(record);
  }

  // The date picker gives a standard date. The app stores its own Date type.
  private Date toDate(LocalDate date)
  {
    return new Date(date.getDayOfMonth(), date.getMonthValue(), date.getYear());
  }

  public Scene getScene()
  {
    return scene;
  }
}
