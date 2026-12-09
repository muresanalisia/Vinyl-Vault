package view;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.Scene;

import java.util.ArrayList;
import model.ModelManager;
import model.Record;

// Used to add a new record, or to edit an existing one (startEdit)
public class AddRecordViewController implements ViewController
{
  private Scene scene;
  private ViewHandler viewHandler;
  private ModelManager modelManager;
  private Record editing; // null while adding a new record

  @FXML private Label headingLabel;
  @FXML private Label messageLabel;
  @FXML private TextField titleField;
  @FXML private TextField artistField;
  @FXML private TextField genreField;
  @FXML private TextField yearField;
  @FXML private TextField versionField;
  @FXML private TextField barcodeField;
  @FXML private Button saveButton;

  public void init(ViewHandler viewHandler, Scene scene, ModelManager modelManager)
  {
    this.viewHandler = viewHandler;
    this.modelManager = modelManager;
    this.scene = scene;
    startNew();
  }

  public void reset()
  {
    startNew();
  }

  public void startNew()
  {
    editing = null;
    headingLabel.setText("Add record");
    saveButton.setText("Save record");
    titleField.clear();
    artistField.clear();
    genreField.clear();
    yearField.clear();
    versionField.clear();
    barcodeField.clear();
    messageLabel.setText("");
  }

  public void startEdit(Record record)
  {
    editing = record;
    headingLabel.setText("Edit record");
    saveButton.setText("Save changes");
    titleField.setText(record.getTitle());
    artistField.setText(record.getArtistsText());
    genreField.setText(record.getGenresText());
    yearField.setText(record.getYear() == 0 ? "" : "" + record.getYear());
    versionField.setText(record.getVersion());
    barcodeField.setText(record.getBarcode());
    messageLabel.setText("");
  }

  // Builds a Record first, so every field is checked. A new record is added. An existing one gets
  // the checked values copied onto it.
  @FXML private void onSave()
  {
    messageLabel.setText("");
    try
    {
      // Creating the record checks title, artists, genres, year and barcode
      Record form = new Record(titleField.getText(), splitList(artistField.getText()), parseYear(yearField.getText()),
          versionField.getText(), splitList(genreField.getText()), barcodeField.getText());

      if (editing == null)
      {
        modelManager.addRecord(form);
      }
      else
      {
        editing.setTitle(form.getTitle());
        editing.setArtists(form.getArtists());
        editing.setGenres(form.getGenres());
        editing.setYear(form.getYear());
        editing.setVersion(form.getVersion());
        editing.setBarcode(form.getBarcode());
        modelManager.saveChanges();
      }
    }
    catch (Exception e)
    {
      messageLabel.setText(e.getMessage());
      return;
    }

    if (editing != null)
      viewHandler.openRecordView(editing);
    else
      viewHandler.openView("collection");
  }

  @FXML private void onBack()
  {
    if (editing != null)
      viewHandler.openRecordView(editing);
    else
      viewHandler.openView("collection");
  }

  // An empty year is stored as 0, which means unknown.
  private int parseYear(String text)
  {
    String trimmed = text.trim();
    if (trimmed.isEmpty())
      return 0;
    try
    {
      return Integer.parseInt(trimmed);
    }
    catch (NumberFormatException e)
    {
      throw new IllegalArgumentException("Year must be a number.");
    }
  }

  // "Queen, David Bowie" -> ["Queen", "David Bowie"]
  private ArrayList<String> splitList(String text)
  {
    ArrayList<String> list = new ArrayList<String>();
    for (String part : text.split(","))
    {
      if (!part.trim().isEmpty())
        list.add(part.trim());
    }
    return list;
  }

  public Scene getScene()
  {
    return scene;
  }
}
