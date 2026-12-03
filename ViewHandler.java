import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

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

  private Scene homeScene;
  private Scene collectionScene;
  private Scene wishlistScene;
  private Scene archiveScene;
  private Scene tradesScene;
  private Scene recordScene;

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
    }
    catch (IOException e)
    {
      e.printStackTrace();
      return;
    }

    stage.setTitle("Vinyl Vault");
    openView("home");
  }

  // Switches to a screen by its name, e.g. "home" or "collection"
  public void openView(String id)
  {
    switch (id)
    {
      case "home":
        stage.setScene(homeScene);
        break;
      case "collection":
        stage.setScene(collectionScene);
        break;
      case "wishlist":
        stage.setScene(wishlistScene);
        break;
      case "archive":
        stage.setScene(archiveScene);
        break;
      case "trades":
        stage.setScene(tradesScene);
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
    stage.setScene(recordScene);
    stage.show();
  }

  private void loadViewHome() throws IOException
  {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("HomeView.fxml"));
    Region root = loader.load();
    homeViewController = loader.getController();
    homeViewController.init(this, modelManager, root);
    homeScene = new Scene(root);
  }

  private void loadViewCollection() throws IOException
  {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("CollectionView.fxml"));
    Region root = loader.load();
    collectionViewController = loader.getController();
    collectionViewController.init(this, modelManager, root);
    collectionScene = new Scene(root);
  }

  private void loadViewWishlist() throws IOException
  {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("WishlistView.fxml"));
    Region root = loader.load();
    wishlistViewController = loader.getController();
    wishlistViewController.init(this, modelManager, root);
    wishlistScene = new Scene(root);
  }

  private void loadViewArchive() throws IOException
  {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("ArchiveView.fxml"));
    Region root = loader.load();
    archiveViewController = loader.getController();
    archiveViewController.init(this, modelManager, root);
    archiveScene = new Scene(root);
  }

  private void loadViewTrades() throws IOException
  {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("TradesView.fxml"));
    Region root = loader.load();
    tradesViewController = loader.getController();
    tradesViewController.init(this, modelManager);
    tradesScene = new Scene(root);
  }

  private void loadViewRecord() throws IOException
  {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("RecordView.fxml"));
    Region root = loader.load();
    recordViewController = loader.getController();
    recordViewController.init(this, modelManager, root);
    recordScene = new Scene(root);
  }
}
