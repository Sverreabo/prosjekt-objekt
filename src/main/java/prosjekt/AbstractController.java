package prosjekt;

import javafx.stage.Stage;

public abstract class AbstractController {
    private Stage stage;

    public void setStage(Stage stage) {
        if (stage == null) throw new IllegalArgumentException();
        if (this.stage != null) throw new IllegalStateException("Kan ikke initialisere stage flere ganger");

        this.stage = stage;

        this.onStageReady();
    }

    protected void setWindowTitle(String title) {
        if (title == null) throw new IllegalArgumentException();
        if (this.stage == null) throw new IllegalStateException("Stage er ikke initialisert!");

        this.stage.setTitle(title);
    }

    // Kalles når stage er tilgjengelig
    protected abstract void onStageReady();
}
