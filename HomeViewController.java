package view;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.Scene;
import model.ModelManager;

public class HomeViewController implements ViewController
{
  private Scene scene;
  private ViewHandler viewHandler;
  private ModelManager modelManager;

  @FXML private Label recordCountLabel;
  @FXML private Label overdueLabel;

  public void init(ViewHandler viewHandler, Scene scene, ModelManager modelManager)
  {
    this.viewHandler = viewHandler;
    this.modelManager = modelManager;
    this.scene = scene;
    reset();
  }

  public void reset()
  {
    int records = modelManager.getActiveRecords().size();
    recordCountLabel.setText(records == 0 ? "No records yet" : records + " records in your collection");

    int overdue = modelManager.getOverdueTrades().size();
    overdueLabel.setText(overdue == 0 ? "No overdue trades" : overdue + " overdue trade(s)");
  }

  @FXML private void onCollection()
  {
    viewHandler.openView("collection");
  }

  @FXML private void onWishlist()
  {
    viewHandler.openView("wishlist");
  }

  @FXML private void onArchive()
  {
    viewHandler.openView("archive");
  }

  @FXML private void onAddRecord()
  {
    viewHandler.openView("addRecord");
  }

  @FXML private void onTrades()
  {
    viewHandler.openView("trades");
  }

  public Scene getScene()
  {
    return scene;
  }
}
