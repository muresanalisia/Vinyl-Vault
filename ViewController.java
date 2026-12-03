import javafx.scene.layout.Region;

public interface ViewController
{
  void init(ViewHandler viewHandler, ModelManager modelManager, Region root);
  void reset();
  Region getRoot();
}
