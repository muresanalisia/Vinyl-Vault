package view;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.Scene;

import java.util.ArrayList;
import model.ModelManager;
import model.Record;

public class WishlistViewController implements ViewController
{
  private Scene scene;
  private ViewHandler viewHandler;
  private ModelManager modelManager;

  @FXML private TableView<Record> wishlistTable;
  @FXML private TableColumn<Record, String> titleColumn;
  @FXML private TableColumn<Record, String> artistColumn;
  @FXML private TableColumn<Record, Integer> yearColumn;
  @FXML private TableColumn<Record, String> versionColumn;
  @FXML private TableColumn<Record, String> barcodeColumn;

  // Add form (no price)
  @FXML private TextField titleField;
  @FXML private TextField artistField;
  @FXML private TextField genreField;
  @FXML private TextField barcodeField;
  @FXML private TextField yearField;
  @FXML private TextField versionField;

  // Search
  @FXML private TextField searchField;
  @FXML private ComboBox<String> fieldBox;

  @FXML private Label messageLabel;

  public void init(ViewHandler viewHandler, Scene scene, ModelManager modelManager)
  {
    this.viewHandler = viewHandler;
    this.modelManager = modelManager;
    this.scene = scene;

    if (wishlistTable != null)
    {
      // The text is the name of the getter without "get": "title" -> getTitle()
      titleColumn.setCellValueFactory(new PropertyValueFactory<Record, String>("title"));
      artistColumn.setCellValueFactory(new PropertyValueFactory<Record, String>("artistsText"));
      yearColumn.setCellValueFactory(new PropertyValueFactory<Record, Integer>("year"));
      versionColumn.setCellValueFactory(new PropertyValueFactory<Record, String>("version"));
      barcodeColumn.setCellValueFactory(new PropertyValueFactory<Record, String>("barcode"));

      if (fieldBox.getItems().isEmpty())
        fieldBox.getItems().addAll("All", "Title", "Artist", "Year", "Version", "Genre", "Barcode");
    }

    reset();
  }

  public void reset()
  {
    if (wishlistTable == null)
      return;

    searchField.clear();
    fieldBox.setValue("All");
    clearForm();
    messageLabel.setText("");
    showRecords(modelManager.getWishlist());
  }

  private void showRecords(ArrayList<Record> records)
  {
    records = Sorting.recordsByTitle(records);
    wishlistTable.setItems(FXCollections.observableArrayList(records));
  }

  @FXML private void onSearch()
  {
    String text = searchField.getText();
    if (text.trim().isEmpty())
    {
      showRecords(modelManager.getWishlist());
      messageLabel.setText("");
      return;
    }

    ArrayList<Record> results = modelManager.searchWishlist(fieldBox.getValue(), text.trim());
    showRecords(results);
    if (results.isEmpty())
      messageLabel.setText("No matching records found.");
    else
      messageLabel.setText("");
  }

  @FXML private void onAdd()
  {
    messageLabel.setText("");

    // Year is optional, 0 means "not given"
    int year = 0;
    String yearText = yearField.getText().trim();
    if (!yearText.isEmpty())
    {
      try
      {
        year = Integer.parseInt(yearText);
      }
      catch (NumberFormatException e)
      {
        messageLabel.setText("Year must be a number.");
        return;
      }
    }

    try
    {
      // model.Record checks title, artist(s), genre(s), year and barcode itself
      ArrayList<String> artists = splitList(artistField.getText());
      ArrayList<String> genres = splitList(genreField.getText());
      Record record = new Record(titleField.getText(), artists, year,
          versionField.getText(), genres, barcodeField.getText());
      modelManager.addToWishlist(record);
    }
    catch (Exception e)
    {
      messageLabel.setText(e.getMessage());
      return;
    }

    clearForm();
    showRecords(modelManager.getWishlist());
  }

  @FXML private void onRemove()
  {
    messageLabel.setText("");
    Record selected = wishlistTable.getSelectionModel().getSelectedItem();
    if (selected == null)
    {
      messageLabel.setText("Select a record to remove.");
      return;
    }

    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
        "Remove \"" + selected.getTitle() + "\" from your wishlist?",
        ButtonType.YES, ButtonType.NO);
    confirm.setHeaderText(null);
    confirm.showAndWait();

    if (confirm.getResult() == ButtonType.YES)
    {
      modelManager.removeFromWishlist(selected);
      showRecords(modelManager.getWishlist());
    }
  }

  @FXML private void onBack()
  {
    viewHandler.openView("home");
  }

  // "Queen, David Bowie" -> ["Queen", "David Bowie"]
  private ArrayList<String> splitList(String text)
  {
    ArrayList<String> list = new ArrayList<String>();
    String[] parts = text.split(",");
    for (int i = 0; i < parts.length; i++)
    {
      if (!parts[i].trim().isEmpty())
        list.add(parts[i].trim());
    }
    return list;
  }

  private void clearForm()
  {
    titleField.clear();
    artistField.clear();
    genreField.clear();
    barcodeField.clear();
    yearField.clear();
    versionField.clear();
  }

  public Scene getScene()
  {
    return scene;
  }
}
