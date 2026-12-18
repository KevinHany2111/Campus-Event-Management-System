import controller.AppController;
import javafx.application.Application;
import javafx.stage.Stage;
import model.facade.CampusEventFacade;
import view.JavaFxView;

public class Main extends Application
{
    @Override
    public void start(Stage stage)
    {
        AppController Cont = new AppController(new JavaFxView(stage), new CampusEventFacade());
        Cont.run();
    }

    public static void main(String[] args)
    {
        launch(args);
    }
}
