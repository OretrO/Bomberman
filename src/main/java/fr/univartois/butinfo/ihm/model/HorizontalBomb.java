package fr.univartois.butinfo.ihm.model;

public class HorizontalBomb extends AbstractBomb {
    @Override
    public String getName() { return "row-bomb"; }
    @Override
    public String getDescription() { return "Explosion horizontale."; }
    @Override
    public int getDelay() { return 2; }
    @Override
    public void explode(BombermanFacade facade) {
        GameMap map = this.map;
        for (int c = 0; c < map.getWidth(); c++) {
            facade.explode(row, c, 0);
        }
        exploded.set(true);
    }
}