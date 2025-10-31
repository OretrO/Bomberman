package fr.univartois.butinfo.ihm.model;

import java.util.List;

public interface IBombermanController {
    void initMap(GameMap map);
    void bindCharacter(AbstractCharacter character);
    void setFacade(BombermanFacade facade);
    void bindBomb(AbstractBomb bomb);
    void showExplosion(List<Tile> tiles);
    void updateEnemyCount(int count);
    void removeBombView(AbstractBomb bomb);
    void updateLife(int life);
    void showGameOver();
    void showVictory();
    void showMessage(String message);
    void moveCharacterView(AbstractCharacter character, int newRow, int newCol);
    void refreshTileView(int row, int col, TileContent content);
    void removeCharacterView(AbstractCharacter character);
    void bindBombCount(Player player);
}