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
  @FXML private TextField groupingSearchField;
  @FXML private Label groupingMessageLabel;
  @FXML private FlowPane groupingCards;
  @FXML private Label genreTile;
  @FXML private Label decadeTile;
  @FXML private Label artistTile;
  @FXML private Label lentOutTile;
  @FXML private Label totalTile;
  @FXML private Label oldestNewestTile;
  @FXML private Label neverLentTile;
  @FXML private Label largestGroupingTile;
  @FXML private Label currentlyOutTile;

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
    groupingSearchField.clear();
    groupingMessageLabel.setText("");

    showCollection();
    showGroupings("");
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

  // Searches the groupings by name when Search is pressed or Enter is hit.
  @FXML private void onSearchGroupings()
  {
    String text = groupingSearchField.getText();
    showGroupings(text == null ? "" : text.trim());
  }

  // Shows up to six grouping cards when nothing is typed. The full list is on the See all page.
  // With a search text, shows every grouping whose name contains it.
  private void showGroupings(String searchText)
  {
    groupingCards.getChildren().clear();

    ArrayList<Grouping> groupings = Sorting.groupingsByName(
        searchText.isEmpty() ? modelManager.getGroupings() : modelManager.searchGroupings(searchText));
    groupingMessageLabel.setText(groupings.isEmpty() && !searchText.isEmpty() ? "No matching groupings found." : "");

    int shown = groupings.size();
    if (searchText.isEmpty() && shown > PREVIEW_SIZE)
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

    showTotals();
    showOldestAndNewest();
    showNeverLentOut();
    largestGroupingTile.setText(linesFor(modelManager.getLargestGroupings()));
    showCurrentlyOut();
  }

  // Active and archived counts, e.g. "96 in collection" and "5 archived"
  private void showTotals()
  {
    totalTile.setText(modelManager.getActiveRecords().size() + " in collection\n"
        + modelManager.getArchivedRecords().size() + " archived");
  }

  private void showOldestAndNewest()
  {
    Record oldest = modelManager.getOldestRecord();
    Record newest = modelManager.getNewestRecord();
    if (oldest == null)
    {
      oldestNewestTile.setText("No data yet");
      return;
    }
    oldestNewestTile.setText("Oldest: " + recordLine(oldest) + "\nNewest: " + recordLine(newest));
  }

  // e.g. "Abbey Road - The Beatles (1969)"
  private String recordLine(Record record)
  {
    return record.getTitle() + " - " + record.getArtistsText() + " (" + record.getYear() + ")";
  }

  // Lists up to ten records, then says how many more there are
  private void showNeverLentOut()
  {
    ArrayList<Record> neverLent = Sorting.recordsByTitle(modelManager.getNeverLentOutRecords());
    if (neverLent.isEmpty())
    {
      neverLentTile.setText("Every record has been lent out");
      return;
    }

    StringBuilder text = new StringBuilder(neverLent.size() == 1 ? "1 record" : neverLent.size() + " records");
    int shown = Math.min(neverLent.size(), 10);
    for (int i = 0; i < shown; i++)
      text.append("\n").append(recordLine(neverLent.get(i)));
    if (neverLent.size() > shown)
      text.append("\n...and ").append(neverLent.size() - shown).append(" more");
    neverLentTile.setText(text.toString());
  }

  // One line per loan that is still open, lent out first, then borrowed
  private void showCurrentlyOut()
  {
    StringBuilder text = new StringBuilder();
    for (Trade trade : Sorting.tradesByStart(modelManager.getActiveLentTrades()))
      text.append(text.length() > 0 ? "\n" : "")
          .append(trade.getRecord().getTitle()).append(" - lent to ").append(trade.getPerson().getName());
    for (Trade trade : Sorting.tradesByStart(modelManager.getActiveBorrowedTrades()))
      text.append(text.length() > 0 ? "\n" : "")
          .append(trade.getRecord().getTitle()).append(" - borrowed from ").append(trade.getPerson().getName());
    currentlyOutTile.setText(text.length() == 0 ? "Nothing out at the moment" : text.toString());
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
