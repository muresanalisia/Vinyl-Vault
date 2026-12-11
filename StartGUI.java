package view;

import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import model.ModelManager;

import java.nio.file.Files;
import java.nio.file.Paths;

public class StartGUI extends Application
{
  public void start(Stage window)
  {
    String dataFile = findDataFile();
    if (dataFile == null)
    {
      Alert alert = new Alert(Alert.AlertType.ERROR,
          "Could not find vinylvault.json, so your collection will look empty.\n"
          + "The app is running from: " + Paths.get("").toAbsolutePath(), javafx.scene.control.ButtonType.OK);
      alert.setHeaderText(null);
      alert.showAndWait();
      dataFile = "Vinyl-Vault/utils/vinylvault.json";
    }

    ModelManager modelManager = new ModelManager(dataFile);
    ViewHandler viewHandler = new ViewHandler(window, modelManager);
    viewHandler.start();
  }

  // The file can be found from the project folder or from the Vinyl-Vault folder inside it
  private String findDataFile()
  {
    String[] candidates = {"Vinyl-Vault/utils/vinylvault.json", "utils/vinylvault.json", "../utils/vinylvault.json"};
    for (String candidate : candidates)
    {
      if (Files.exists(Paths.get(candidate)))
        return candidate;
    }
    return null;
  }

  public static void main(String[] args)
  {
    launch(args);
  }
}
