package view;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.Scene;

import model.ModelManager;

public class AddGroupingViewController implements ViewController
{
  private Scene scene;
  private ViewHandler viewHandler;
  private ModelManager modelManager;

  @FXML private TextField nameField;
  @FXML private Label messageLabel;

  public void init(ViewHandler viewHandler, Scene scene, ModelManager modelManager)
  {
    this.viewHandler = viewHandler;
    this.modelManager = modelManager;
    this.scene = scene;
    reset();
  }

  public void reset()
  {
    if (nameField == null)
      return;
    nameField.clear();
    messageLabel.setText("");
  }

  @FXML private void onSave()
  {
    messageLabel.setText("");
    try
    {
      modelManager.createGrouping(nameField.getText());
    }
    catch (IllegalArgumentException | IllegalStateException e)
    {
      messageLabel.setText(e.getMessage());
      return;
    }
    viewHandler.openView("collection");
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
