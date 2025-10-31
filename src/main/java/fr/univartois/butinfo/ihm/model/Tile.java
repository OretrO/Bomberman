package fr.univartois.butinfo.ihm.model;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

public class Tile {
    private final int row;
    private final int column;
    private final ObjectProperty<TileContent> content = new SimpleObjectProperty<>(TileContent.LAWN);
    private AbstractCharacter character;
    private final BooleanProperty exploding = new SimpleBooleanProperty(false);

    public BooleanProperty explodingProperty() { return exploding; }
    public ObjectProperty<TileContent> contentProperty() { return content; }

    public Tile(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public int getRow() { return row; }
    public int getColumn() { return column; }
    public TileContent getContent() { return content.get(); }
    public void setContent(TileContent content) { this.content.set(content); }

    public void setCharacter(AbstractCharacter character) { this.character = character; }
    public void removeCharacter() { this.character = null; }
    public boolean isEmpty() { return getContent().isEmpty() && character == null; }
    public AbstractCharacter getCharacter() { return character; }

    public void explode() {
        if (getContent().isDestroyableByExplosion()) {
            setContent(TileContent.LAWN); // Détruit la brique immédiatement
            exploding.set(true);
            Timeline timeline = new Timeline(
                    new KeyFrame(Duration.seconds(0.5), e -> exploding.set(false)) // Animation plus courte
            );
            timeline.play();
        }
    }
}