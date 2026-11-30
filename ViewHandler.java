import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ViewHandler {
    private Scene scene;
    private Stage window;
    private VinylModelManager modelManager;

    public ViewHandler(VinylModelManager modelManager){
        this.modelManager = modelManager;
    }

    public void start(Stage window) {
        this.window = window;

        try {
            if(getClass().getResource("HomeView.fxml")==null){
                System.out.println("FXML file not found: HomeView.fxml");
                return;
            }
            FXMLLoader loader = new FXMLLoader(getClass().getResource("HomeView.fxml"));
            Parent root = loader.load();

            scene = new Scene(root);

            window.setTitle("Vinyl Vault");
            window.setScene(scene);
            window.show();
        }
        catch(IOException e){
            e.printStackTrace();
        }
    }

    public void openView(String id){
        try{
            if(scene == null){
                System.out.println("Scene has not been created.");
                return;
            }

            if (getClass().getResource(id + ".fxml")== null){
                System.out.println("FXML file not found: "+ id +".fxml");
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource(id + ".fxml"));
            Parent root = loader.load();
            scene.setRoot(root);
        }

        catch(IOException e){
            e.printStackTrace();
        }
    }

    public void closeView(){
        window.close();
    }
}
