package view;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import model.ModelManager;
import model.Record;
import model.Trade;
import model.Grouping;
import java.util.ArrayList;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

public class RecordViewController implements ViewController
{
  private Scene scene;
  private ViewHandler viewHandler;
  private ModelManager modelManager;
  private Record record;

  @FXML private Label titleLabel;
  @FXML private Label artistLabel;
  @FXML private Label yearLabel;
  @FXML private Label versionLabel;
  @FXML private Label genreLabel;
  @FXML private Label barcodeLabel;
  @FXML private Label statusLabel;
  @FXML private VBox loanBox;
  @FXML private Label personLabel;
  @FXML private Label contactLabel;
  @FXML private Label dueDateLabel;
  @FXML private Button archiveButton;

  public void init(ViewHandler viewHandler, Scene scene, ModelManager modelManager)
  {
    this.viewHandler = viewHandler;
    this.modelManager = modelManager;
    this.scene = scene;
    reset();
  }

  // Called by the view.ViewHandler before this view is shown
  public void setRecord(Record record)
  {
    this.record = record;
    reset();
  }

  // Shows the record's details. The loan section only appears while the record is lent out or borrowed.
  public void reset()
  {
    if (record == null || titleLabel == null)
      return;

    titleLabel.setText(record.getTitle());
    artistLabel.setText(record.getArtistsText());
    yearLabel.setText(record.getYear() == 0 ? "Unknown" : "" + record.getYear());
    versionLabel.setText(record.getVersion());
    genreLabel.setText(String.join(", ", record.getGenres()));
    barcodeLabel.setText(record.getBarcode());
    archiveButton.setText(record.isArchived() ? "Unarchive" : "Archive");

    Trade trade = modelManager.getActiveTradeFor(record);
    if (trade == null)
    {
      statusLabel.setText(record.isArchived() ? "Archived" : "In collection");
      loanBox.setVisible(false);
      loanBox.setManaged(false);
    }
    else
    {
      statusLabel.setText(trade.isLent() ? "Lent out" : "Borrowed");
      personLabel.setText((trade.isLent() ? "Lent to: " : "Borrowed from: ")
          + trade.getPerson().getName());
      contactLabel.setText("Phone: " + trade.getPerson().getPhone()
          + "   Email: " + trade.getPerson().getEmail());
      dueDateLabel.setText("Due date: " + trade.getDateInterval().getDueDate());
      loanBox.setVisible(true);
      loanBox.setManaged(true);
    }
  }

  @FXML private void onEdit()
  {
    viewHandler.openEditRecordView(record);
  }

  // Archives the record, or puts it back into the collection if it is already archived.
  @FXML private void onArchive()
  {
    try
    {
      if (record.isArchived())
        modelManager.unarchiveRecord(record);
      else
        modelManager.archiveRecord(record);
    }
    catch (IllegalStateException e)
    {
      Alert error = new Alert(Alert.AlertType.ERROR, e.getMessage(), ButtonType.OK);
      error.setHeaderText(null);
      error.showAndWait();
      return;
    }
    reset();
  }

  // Deletes the record for good after the user confirms. It is also removed from all groupings.
  @FXML private void onDelete()
  {
    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
        "Delete \"" + record.getTitle() + "\" permanently? This cannot be undone.",
        ButtonType.YES, ButtonType.NO);
    confirm.setHeaderText(null);
    if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES)
      return;

    try
    {
      modelManager.deleteRecordPermanently(record);
    }
    catch (IllegalStateException | IllegalArgumentException e)
    {
      showError(e.getMessage());
      return;
    }
    viewHandler.openView("collection");
  }

  // Lets you choose a grouping. If there are none yet, it asks for a name and creates one first.
  @FXML private void onAddToGrouping()
  {
    ArrayList<Grouping> groupings = Sorting.groupingsByName(modelManager.getGroupings());
    if (groupings.isEmpty())
    {
      TextInputDialog newGrouping = new TextInputDialog();
      newGrouping.setTitle("New grouping");
      newGrouping.setHeaderText("You have no groupings yet. Name a new one:");
      newGrouping.setContentText("Name:");
      newGrouping.showAndWait().ifPresent(name ->
      {
        try
        {
          modelManager.createGrouping(name);
          modelManager.addRecordToGrouping(record, modelManager.getGroupings().get(0));
        }
        catch (IllegalArgumentException | IllegalStateException e)
        {
          showError(e.getMessage());
        }
      });
      return;
    }

    ChoiceDialog<Grouping> dialog = new ChoiceDialog<Grouping>(groupings.get(0), groupings);
    dialog.setTitle("Add to a grouping");
    dialog.setHeaderText(null);
    dialog.setContentText("Grouping:");
    dialog.showAndWait().ifPresent(grouping ->
    {
      try
      {
        modelManager.addRecordToGrouping(record, grouping);
      }
      catch (IllegalStateException e)
      {
        showError(e.getMessage());
      }
    });
  }

  @FXML private void onBack()
  {
    viewHandler.openView("collection");
  }

  private void showError(String message)
  {
    Alert error = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
    error.setHeaderText(null);
    error.showAndWait();
  }

  @FXML private void onTrade()
  {
    viewHandler.openTradeView(record);
  }

  public Scene getScene()
  {
    return scene;
  }
}
