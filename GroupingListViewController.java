package view;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

import model.Grouping;
import model.ModelManager;
import model.Record;
import model.RecordList;

// Shows the active groupings (the "See all" page for groupings)
public class GroupingListViewController implements ViewController
{
  private Scene scene;
  private ViewHandler viewHandler;
  private ModelManager modelManager;

  @FXML private TableView<Grouping> groupingTable;
  @FXML private TableColumn<Grouping, String> groupingNameColumn;
  @FXML private TableColumn<Grouping, Integer> groupingSizeColumn;
  @FXML private TableView<Record> recordTable;
  @FXML private TableColumn<Record, String> titleColumn;
  @FXML private TableColumn<Record, String> artistColumn;
  @FXML private Label messageLabel;
  @FXML private TextField groupingSearchField;

  public void init(ViewHandler viewHandler, Scene scene, ModelManager modelManager)
  {
    this.viewHandler = viewHandler;
    this.modelManager = modelManager;
    this.scene = scene;

    groupingNameColumn.setCellValueFactory(new PropertyValueFactory<Grouping, String>("name"));
    groupingSizeColumn.setCellValueFactory(cell -> new SimpleObjectProperty<Integer>(cell.getValue().size()));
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
    groupingSearchField.clear();
    groupingTable.setItems(FXCollections.observableArrayList(Sorting.groupingsByName(modelManager.getGroupings())));
    showRecords(groupingTable.getSelectionModel().getSelectedItem());
  }

  // Filters the groupings by name when Search is pressed or Enter is hit. Empty text shows them all.
  @FXML private void onSearchGroupings()
  {
    messageLabel.setText("");
    String text = groupingSearchField.getText() == null ? "" : groupingSearchField.getText().trim();
    java.util.ArrayList<Grouping> found = text.isEmpty()
        ? modelManager.getGroupings() : modelManager.searchGroupings(text);
    groupingTable.setItems(FXCollections.observableArrayList(Sorting.groupingsByName(found)));
    if (found.isEmpty())
      messageLabel.setText("No matching groupings found.");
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

  // Only offers records that are not already in this grouping. A search box above the list filters them.
  @FXML private void onAddRecord()
  {
    messageLabel.setText("");
    Grouping grouping = groupingTable.getSelectionModel().getSelectedItem();
    if (grouping == null)
    {
      messageLabel.setText("Select a grouping first.");
      return;
    }

    ArrayList<Record> candidates = new ArrayList<>();
    for (Record record : Sorting.recordsByTitle(modelManager.getActiveRecords()))
    {
      if (!grouping.getAllRecords().contains(record))
        candidates.add(record);
    }
    if (candidates.isEmpty())
    {
      messageLabel.setText("Every record is already in this grouping.");
      return;
    }

    TextField searchBox = new TextField();
    searchBox.setPromptText("Search records...");

    FilteredList<Record> filtered = new FilteredList<>(FXCollections.observableArrayList(candidates), record -> true);
    searchBox.textProperty().addListener((obs, oldText, newText) ->
    {
      String text = newText == null ? "" : newText.trim().toLowerCase();
      filtered.setPredicate(record -> text.isEmpty() || RecordList.matches(record, "All", text));
    });

    ListView<Record> list = new ListView<>(filtered);
    list.setPrefHeight(260);
    list.setCellFactory(view -> new ListCell<Record>()
    {
      @Override
      protected void updateItem(Record record, boolean empty)
      {
        super.updateItem(record, empty);
        setText(empty || record == null ? null : record.getTitle() + " - " + record.getArtistsText());
      }
    });
    list.getSelectionModel().selectFirst();

    VBox content = new VBox(10, searchBox, list);
    content.setPrefWidth(400);

    Dialog<Record> dialog = new Dialog<>();
    dialog.setTitle("Add record to grouping");
    dialog.setHeaderText(null);
    dialog.getDialogPane().setContent(content);
    dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

    Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
    okButton.disableProperty().bind(list.getSelectionModel().selectedItemProperty().isNull());
    dialog.setResultConverter(button ->
        button == ButtonType.OK ? list.getSelectionModel().getSelectedItem() : null);

    dialog.showAndWait().ifPresent(record ->
    {
      try
      {
        modelManager.addRecordToGrouping(record, grouping);
        showRecords(grouping);
        groupingTable.refresh();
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
    groupingTable.refresh();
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
