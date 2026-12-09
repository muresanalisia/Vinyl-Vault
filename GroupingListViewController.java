package view;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.Scene;

import java.util.LinkedHashMap;
import java.util.Map;

import model.Grouping;
import model.ModelManager;
import model.Record;

// Shows the active groupings (the "See all" page for groupings)
public class GroupingListViewController implements ViewController
{
  private Scene scene;
  private ViewHandler viewHandler;
  private ModelManager modelManager;

  @FXML private TableView<Grouping> groupingTable;
  @FXML private TableColumn<Grouping, String> groupingNameColumn;
  @FXML private TableView<Record> recordTable;
  @FXML private TableColumn<Record, String> titleColumn;
  @FXML private TableColumn<Record, String> artistColumn;
  @FXML private Label messageLabel;

  public void init(ViewHandler viewHandler, Scene scene, ModelManager modelManager)
  {
    this.viewHandler = viewHandler;
    this.modelManager = modelManager;
    this.scene = scene;

    groupingNameColumn.setCellValueFactory(new PropertyValueFactory<Grouping, String>("name"));
    titleColumn.setCellValueFactory(new PropertyValueFactory<Record, String>("title"));
    artistColumn.setCellValueFactory(new PropertyValueFactory<Record, String>("artistsText"));

    // Show the records of whichever grouping is selected
    groupingTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> showRecords(newValue));

    reset();
  }

  public void reset()
  {
    if (groupingTable == null)
      return;
    messageLabel.setText("");
    groupingTable.setItems(FXCollections.observableArrayList(Sorting.groupingsByName(modelManager.getGroupings())));
    showRecords(groupingTable.getSelectionModel().getSelectedItem());
  }

  // Shows the records of one grouping, sorted by title. Shows none if no grouping is selected.
  private void showRecords(Grouping grouping)
  {
    if (grouping == null)
      recordTable.setItems(FXCollections.observableArrayList());
    else
      recordTable.setItems(FXCollections.observableArrayList(Sorting.recordsByTitle(grouping.getAllRecords())));
  }

  @FXML private void onArchive()
  {
    messageLabel.setText("");
    Grouping selected = groupingTable.getSelectionModel().getSelectedItem();
    if (selected == null)
    {
      messageLabel.setText("Select a grouping first.");
      return;
    }
    try
    {
      modelManager.archiveGrouping(selected);
    }
    catch (IllegalStateException e)
    {
      messageLabel.setText(e.getMessage());
      return;
    }
    reset();
  }

  // Only offers records that are not already in this grouping.
  @FXML private void onAddRecord()
  {
    messageLabel.setText("");
    Grouping grouping = groupingTable.getSelectionModel().getSelectedItem();
    if (grouping == null)
    {
      messageLabel.setText("Select a grouping first.");
      return;
    }

    // Only records that are not in this grouping yet, shown as "Title - Artist"
    Map<String, Record> choices = new LinkedHashMap<>();
    for (Record record : Sorting.recordsByTitle(modelManager.getActiveRecords()))
    {
      if (!grouping.getAllRecords().contains(record))
        choices.put(record.getTitle() + " - " + record.getArtistsText(), record);
    }
    if (choices.isEmpty())
    {
      messageLabel.setText("Every record is already in this grouping.");
      return;
    }

    ChoiceDialog<String> dialog = new ChoiceDialog<String>(choices.keySet().iterator().next(), choices.keySet());
    dialog.setTitle("Add record to grouping");
    dialog.setHeaderText(null);
    dialog.setContentText("Record:");
    dialog.showAndWait().ifPresent(choice ->
    {
      try
      {
        modelManager.addRecordToGrouping(choices.get(choice), grouping);
        showRecords(grouping);
      }
      catch (IllegalStateException e)
      {
        messageLabel.setText(e.getMessage());
      }
    });
  }

  @FXML private void onRemoveRecord()
  {
    messageLabel.setText("");
    Grouping grouping = groupingTable.getSelectionModel().getSelectedItem();
    Record record = recordTable.getSelectionModel().getSelectedItem();
    if (grouping == null || record == null)
    {
      messageLabel.setText("Select a grouping and a record first.");
      return;
    }
    modelManager.removeRecordFromGrouping(record, grouping);
    showRecords(grouping);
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
