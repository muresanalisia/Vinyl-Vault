package view;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.Scene;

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

    reset();
  }

  public void reset()
  {
    if (recordTable == null)
      return;
    messageLabel.setText("");
    recordTable.setItems(FXCollections.observableArrayList(Sorting.recordsByTitle(modelManager.getActiveRecords())));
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
