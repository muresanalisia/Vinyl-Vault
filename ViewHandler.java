package view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import model.ModelManager;
import model.Record;
import model.Trade;

import java.io.IOException;

public class ViewHandler
{
  private Stage stage;
  private ModelManager modelManager;

  private HomeViewController homeViewController;
  private CollectionViewController collectionViewController;
  private WishlistViewController wishlistViewController;
  private ArchiveViewController archiveViewController;
  private TradesViewController tradesViewController;
  private RecordViewController recordViewController;
  private AddRecordViewController addRecordViewController;
  private AddGroupingViewController addGroupingViewController;
  private RecordListViewController recordListViewController;
  private GroupingListViewController groupingListViewController;
  private TradeViewController tradeViewController;
  private EditTradeViewController editTradeViewController;

  public ViewHandler(Stage stage, ModelManager modelManager)
  {
    this.stage = stage;
    this.modelManager = modelManager;
  }

  // Loads every screen once, then shows the home screen
  public void start()
  {
    try
    {
      loadViewHome();
      loadViewCollection();
      loadViewWishlist();
      loadViewArchive();
      loadViewTrades();
      loadViewRecord();
      loadViewAddRecord();
      loadViewAddGrouping();
      loadViewRecordList();
      loadViewGroupingList();
      loadViewTrade();
      loadViewEditTrade();
    }
    catch (IOException e)
    {
      e.printStackTrace();
      return;
    }

    stage.setTitle("Vinyl Vault");
    openView("home");
  }

  // Switches to a screen by its name, and refreshes it so it shows the latest data
  public void openView(String id)
  {
    switch (id)
    {
      case "home":
        homeViewController.reset();
        stage.setScene(homeViewController.getScene());
        break;
      case "collection":
        collectionViewController.reset();
        stage.setScene(collectionViewController.getScene());
        break;
      case "wishlist":
        wishlistViewController.reset();
        stage.setScene(wishlistViewController.getScene());
        break;
      case "archive":
        archiveViewController.reset();
        stage.setScene(archiveViewController.getScene());
        break;
      case "trades":
        tradesViewController.reset();
        stage.setScene(tradesViewController.getScene());
        break;
      case "addRecord":
        addRecordViewController.startNew();
        stage.setScene(addRecordViewController.getScene());
        break;
      case "addGrouping":
        addGroupingViewController.reset();
        stage.setScene(addGroupingViewController.getScene());
        break;
      case "seeAllCollection":
        recordListViewController.reset();
        stage.setScene(recordListViewController.getScene());
        break;
      case "seeAllGroupings":
        groupingListViewController.reset();
        stage.setScene(groupingListViewController.getScene());
        break;
      default:
        System.out.println("No screen called " + id + " yet.");
        return;
    }
    stage.show();
  }

  // Opens the record screen and shows the given record on it
  public void openRecordView(Record record)
  {
    recordViewController.setRecord(record);
    stage.setScene(recordViewController.getScene());
    stage.show();
  }

  // Opens the add-record form, filled in with the record to edit
  public void openEditRecordView(Record record)
  {
    addRecordViewController.startEdit(record);
    stage.setScene(addRecordViewController.getScene());
    stage.show();
  }

  // Opens the edit form for one existing trade
  public void openEditTradeView(Trade trade)
  {
    editTradeViewController.startEdit(trade);
    stage.setScene(editTradeViewController.getScene());
    stage.show();
  }

  // Opens the lend / borrow form for one record
  public void openTradeView(Record record)
  {
    tradeViewController.startFor(record);
    stage.setScene(tradeViewController.getScene());
    stage.show();
  }

  private void loadViewHome() throws IOException
  {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/HomeView.fxml"));
    Region root = loader.load();
    homeViewController = loader.getController();
    homeViewController.init(this, new Scene(root), modelManager);
  }

  private void loadViewCollection() throws IOException
  {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/CollectionView.fxml"));
    Region root = loader.load();
    collectionViewController = loader.getController();
    collectionViewController.init(this, new Scene(root), modelManager);
  }

  private void loadViewWishlist() throws IOException
  {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/WishlistView.fxml"));
    Region root = loader.load();
    wishlistViewController = loader.getController();
    wishlistViewController.init(this, new Scene(root), modelManager);
  }

  private void loadViewArchive() throws IOException
  {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ArchiveView.fxml"));
    Region root = loader.load();
    archiveViewController = loader.getController();
    archiveViewController.init(this, new Scene(root), modelManager);
  }

  private void loadViewTrades() throws IOException
  {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TradesView.fxml"));
    Region root = loader.load();
    tradesViewController = loader.getController();
    tradesViewController.init(this, new Scene(root), modelManager);
  }

  private void loadViewRecord() throws IOException
  {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/RecordView.fxml"));
    Region root = loader.load();
    recordViewController = loader.getController();
    recordViewController.init(this, new Scene(root), modelManager);
  }

  private void loadViewAddRecord() throws IOException
  {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/AddRecordView.fxml"));
    Region root = loader.load();
    addRecordViewController = loader.getController();
    addRecordViewController.init(this, new Scene(root), modelManager);
  }

  private void loadViewAddGrouping() throws IOException
  {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/AddGroupingView.fxml"));
    Region root = loader.load();
    addGroupingViewController = loader.getController();
    addGroupingViewController.init(this, new Scene(root), modelManager);
  }

  private void loadViewRecordList() throws IOException
  {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/RecordListView.fxml"));
    Region root = loader.load();
    recordListViewController = loader.getController();
    recordListViewController.init(this, new Scene(root), modelManager);
  }

  private void loadViewGroupingList() throws IOException
  {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/GroupingListView.fxml"));
    Region root = loader.load();
    groupingListViewController = loader.getController();
    groupingListViewController.init(this, new Scene(root), modelManager);
  }

  private void loadViewEditTrade() throws IOException
  {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/EditTradeView.fxml"));
    Region root = loader.load();
    editTradeViewController = loader.getController();
    editTradeViewController.init(this, new Scene(root), modelManager);
  }

  private void loadViewTrade() throws IOException
  {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TradeView.fxml"));
    Region root = loader.load();
    tradeViewController = loader.getController();
    tradeViewController.init(this, new Scene(root), modelManager);
  }
}
