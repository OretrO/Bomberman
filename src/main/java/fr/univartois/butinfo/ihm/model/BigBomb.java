package fr.univartois.butinfo.ihm.model;

public class BigBomb extends AbstractBomb {
    @Override
    public String getName() { return "large-bomb"; }
    @Override
    public String getDescription() { return "Bombe très puissante."; }
    @Override
    public int getDelay() { return 3; }
    @Override
    public void explode(BombermanFacade facade) {
        facade.explode(row, column, 2);
        exploded.set(true);
    }
}