package view;

import javafx.scene.Scene;
import model.ModelManager;

public interface ViewController
{
  void init(ViewHandler viewHandler, Scene scene, ModelManager modelManager);
  void reset();
  Scene getScene();
}
