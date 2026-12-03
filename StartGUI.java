import javafx.application.Application;
import javafx.stage.Stage;

public class StartGUI extends Application
{
  public void start(Stage window)
  {
    ModelManager modelManager = new ModelManager("Vinyl-Vault/vinylvault.json");
    ViewHandler viewHandler = new ViewHandler(window, modelManager);
    viewHandler.start();
  }

  public static void main(String[] args)
  {
    launch(args);
  }
}
