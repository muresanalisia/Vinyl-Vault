package view;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import model.Grouping;
import model.ModelManager;
import model.Record;
import model.StatResult;
import model.Trade;

public class CollectionViewController implements ViewController
{
  private static final int PREVIEW_SIZE = 6;

  private Scene scene;
  private ViewHandler viewHandler;
  private ModelManager modelManager;

  @FXML private TextField searchField;
  @FXML private ComboBox<String> fieldBox;
  @FXML private CheckBox includeArchiveBox;
  @FXML private Label messageLabel;
  @FXML private FlowPane collectionCards;
  @FXML private FlowPane groupingCards;
  @FXML private Label genreTile;
  @FXML private Label decadeTile;
  @FXML private Label artistTile;
  @FXML private Label lentOutTile;

  public void init(ViewHandler viewHandler, Scene scene, ModelManager modelManager)
  {
    this.viewHandler = viewHandler;
    this.modelManager = modelManager;
    this.scene = scene;

    if (fieldBox != null && fieldBox.getItems().isEmpty())
      fieldBox.getItems().addAll("All", "Title", "Artist", "Year", "Version", "Genre", "Barcode");

    reset();
  }

  public void reset()
  {
    if (collectionCards == null)
      return;

    searchField.clear();
    fieldBox.setValue("All");
    includeArchiveBox.setSelected(false);

    showCollection();
    showGroupings();
    showStatistics();
  }

  // Searches when Search is pressed or Enter is hit. With nothing typed, it shows the collection,
  // or everything if Include archive is ticked.
  @FXML private void onSearch()
  {
    String text = searchField.getText();
    if (text == null || text.trim().isEmpty())
    {
      // With the box ticked, show archived records as well as the collection
      if (includeArchiveBox.isSelected())
      {
        ArrayList<Record> everything = new ArrayList<Record>(modelManager.getActiveRecords());
        everything.addAll(modelManager.getArchivedRecords());
        showRecords(everything, false);
        messageLabel.setText("");
      }
      else
      {
        showCollection();
      }
      return;
    }

    ArrayList<Record> results = modelManager.searchRecords(
        fieldBox.getValue(), text.trim(), includeArchiveBox.isSelected());
    showRecords(results, false);
    messageLabel.setText(results.isEmpty() ? "No matching records found." : "");
  }

  private void showCollection()
  {
    ArrayList<Record> all = modelManager.getActiveRecords();
    showRecords(all, true);
    messageLabel.setText(all.isEmpty() ? "No records yet" : "");
  }

  private void showRecords(ArrayList<Record> records, boolean preview)
  {
    records = Sorting.recordsByTitle(records);
    collectionCards.getChildren().clear();

    int shown = records.size();
    if (preview && shown > PREVIEW_SIZE)
      shown = PREVIEW_SIZE;

    for (int i = 0; i < shown; i++)
      collectionCards.getChildren().add(createCard(records.get(i)));
  }

  // A card shows title, artists and "Lent out" / "Borrowed" when the record is on loan
  private VBox createCard(Record record)
  {
    VBox card = new VBox(4);
    card.setPrefWidth(160);
    card.setStyle("-fx-border-color: gray; -fx-padding: 8; -fx-cursor: hand;");

    Label title = new Label(record.getTitle());
    title.setStyle("-fx-font-weight: bold;");
    card.getChildren().add(title);
    card.getChildren().add(new Label(record.getArtistsText()));

    Trade trade = modelManager.getActiveTradeFor(record);
    if (trade != null)
      card.getChildren().add(new Label(trade.isLent() ? "Lent out" : "Borrowed"));
    else if (record.isArchived())
      card.getChildren().add(new Label("Archived"));

    card.setOnMouseClicked(event -> viewHandler.openRecordView(record));
    return card;
  }

  // Shows up to six grouping cards. The full list is on the See all page.
  private void showGroupings()
  {
    groupingCards.getChildren().clear();

    ArrayList<Grouping> groupings = Sorting.groupingsByName(modelManager.getGroupings());
    int shown = groupings.size();
    if (shown > PREVIEW_SIZE)
      shown = PREVIEW_SIZE;

    for (int i = 0; i < shown; i++)
    {
      VBox card = new VBox(new Label(groupings.get(i).getName()));
      card.setPrefWidth(160);
      card.setStyle("-fx-border-color: gray; -fx-padding: 8;");
      groupingCards.getChildren().add(card);
    }
  }

  // Each statistic is one line per result, e.g. "Rock - 2 records"
  private void showStatistics()
  {
    genreTile.setText(linesFor(modelManager.getMostCommonGenres()));
    decadeTile.setText(linesFor(modelManager.getMostCommonDecades()));
    artistTile.setText(linesFor(modelManager.getMostCommonArtists()));

    ArrayList<StatResult> lent = modelManager.getMostLentOutRecords();
    if (lent.isEmpty())
    {
      lentOutTile.setText("Nothing lent out in the last year");
    }
    else
    {
      StringBuilder text = new StringBuilder();
      for (StatResult result : lent)
      {
        if (text.length() > 0)
          text.append("\n");
        text.append(result.getName()).append("\nlent out ").append(result.getCount())
            .append(result.getCount() == 1 ? " time" : " times");
      }
      lentOutTile.setText(text.toString());
    }
  }

  // Turns each result into one line, e.g. 'Rock - 2 records'.
  private String linesFor(ArrayList<StatResult> results)
  {
    if (results.isEmpty())
      return "No data yet";
    StringBuilder text = new StringBuilder();
    for (StatResult result : results)
    {
      if (text.length() > 0)
        text.append("\n");
      text.append(result.getName()).append(" - ").append(result.getCount())
          .append(result.getCount() == 1 ? " record" : " records");
    }
    return text.toString();
  }

  @FXML private void onAddRecord()
  {
    viewHandler.openView("addRecord");
  }

  @FXML private void onAddGrouping()
  {
    viewHandler.openView("addGrouping");
  }

  // See all: one shared list view owns all See-all pages (collection, groupings,
  // borrowed, lent out, wishlist, archive, archived groupings).
  @FXML private void onSeeAllCollection()
  {
    viewHandler.openView("seeAllCollection");
  }

  @FXML private void onSeeAllGroupings()
  {
    viewHandler.openView("seeAllGroupings");
  }

  @FXML private void onBack()
  {
    viewHandler.openView("home");
  }

  public Scene getScene()
  {
    return scene;
  }
}
