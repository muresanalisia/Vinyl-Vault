package view;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.Scene;

import java.util.ArrayList;
import model.ModelManager;
import model.Record;

// Shows every record in the collection (the "See all" page)
public class RecordListViewController implements ViewController
{
  private Scene scene;
  private ViewHandler viewHandler;
  private ModelManager modelManager;

  @FXML private TableView<Record> recordTable;
  @FXML private TableColumn<Record, String> titleColumn;
  @FXML private TableColumn<Record, String> artistColumn;
  @FXML private TableColumn<Record, Integer> yearColumn;
  @FXML private TableColumn<Record, String> versionColumn;
  @FXML private TableColumn<Record, String> barcodeColumn;
  @FXML private Label messageLabel;
  @FXML private TextField searchField;
  @FXML private ComboBox<String> fieldBox;
  @FXML private CheckBox includeArchiveBox;

  public void init(ViewHandler viewHandler, Scene scene, ModelManager modelManager)
  {
    this.viewHandler = viewHandler;
    this.modelManager = modelManager;
    this.scene = scene;

    titleColumn.setCellValueFactory(new PropertyValueFactory<Record, String>("title"));
    artistColumn.setCellValueFactory(new PropertyValueFactory<Record, String>("artistsText"));
    yearColumn.setCellValueFactory(new PropertyValueFactory<Record, Integer>("year"));
    versionColumn.setCellValueFactory(new PropertyValueFactory<Record, String>("version"));
    barcodeColumn.setCellValueFactory(new PropertyValueFactory<Record, String>("barcode"));

    fieldBox.getItems().addAll("All", "Title", "Artist", "Year", "Version", "Genre", "Barcode");
    fieldBox.setValue("All");

    reset();
  }

  public void reset()
  {
    if (recordTable == null)
      return;
    searchField.clear();
    fieldBox.setValue("All");
    includeArchiveBox.setSelected(false);
    messageLabel.setText("");
    recordTable.setItems(FXCollections.observableArrayList(Sorting.recordsByTitle(modelManager.getActiveRecords())));
  }

  // Searches when Search is pressed or Enter is hit. With nothing typed, it shows the whole collection,
  // plus archived records if Include archive is ticked.
  @FXML private void onSearch()
  {
    messageLabel.setText("");
    String text = searchField.getText() == null ? "" : searchField.getText().trim();
    if (text.isEmpty())
    {
      ArrayList<Record> everything = new ArrayList<>(modelManager.getActiveRecords());
      if (includeArchiveBox.isSelected())
        everything.addAll(modelManager.getArchivedRecords());
      recordTable.setItems(FXCollections.observableArrayList(Sorting.recordsByTitle(everything)));
      return;
    }

    ArrayList<Record> results = modelManager.searchRecords(fieldBox.getValue(), text, includeArchiveBox.isSelected());
    recordTable.setItems(FXCollections.observableArrayList(Sorting.recordsByTitle(results)));
    messageLabel.setText(results.isEmpty() ? "No matching records found." : "");
  }

  @FXML private void onOpen()
  {
    Record selected = recordTable.getSelectionModel().getSelectedItem();
    if (selected == null)
    {
      messageLabel.setText("Select a record first.");
      return;
    }
    viewHandler.openRecordView(selected);
  }

  @FXML private void onBack()
  {
    viewHandler.openView("collection");
  }

  public Scene getScene()
  {
    return scene;
  }
}
