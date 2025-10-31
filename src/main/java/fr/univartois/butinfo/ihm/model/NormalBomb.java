package fr.univartois.butinfo.ihm.model;

public class NormalBomb extends AbstractBomb {
    @Override
    public String getName() { return "bomb"; }
    @Override
    public String getDescription() { return "Bombe standard."; }
    @Override
    public int getDelay() { return 2; }
    @Override
    public void explode(BombermanFacade facade) {
        facade.explode(row, column, 1);
        exploded.set(true);
    }
}