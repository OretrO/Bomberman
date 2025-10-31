package fr.univartois.butinfo.ihm.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BombermanFacade {
    private GameMap map;
    private Player player;
    private final List<Enemy> enemies = new ArrayList<>();
    private IBombermanController controller;
    private boolean gameWon = false;
    private boolean gameOver = false;
    private javafx.animation.Timeline enemyTimeline;

    public void setController(IBombermanController controller) {
        this.controller = controller;
    }

    public void startGame(int height, int width) {
        gameWon = false;
        gameOver = false;
        enemies.clear();

        map = new GameMap(height, width);
        controller.initMap(map);

        // Place le joueur
        player = new Player(1, 1);
        map.get(1, 1).setCharacter(player);
        controller.bindCharacter(player);

        // Place les ennemis
        createEnemies();
        if (enemyTimeline != null) {
            enemyTimeline.stop();
        }
        enemyTimeline = new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(
                        javafx.util.Duration.seconds(0.7),
                        e -> moveEnemies()
                )
        );
        enemyTimeline.setCycleCount(javafx.animation.Animation.INDEFINITE);
        enemyTimeline.play();

        controller.updateEnemyCount(enemies.size());
        controller.updateLife(player.getHealth());
        controller.bindBombCount(player);
    }

    private void createEnemies() {
        int nbEnemies = 5;
        Random rand = new Random();
        for (int i = 0; i < nbEnemies; i++) {
            Enemy enemy = new Enemy(0, 0, "goblin");
            if (placeEnemyFarFromPlayer(enemy)) {
                controller.bindCharacter(enemy);
                enemies.add(enemy);
            }
        }
    }

    private boolean placeEnemyFarFromPlayer(AbstractCharacter enemy) {
        List<Tile> validTiles = new ArrayList<>();
        for (Tile tile : map.getEmptyTiles()) {
            int distance = Math.abs(tile.getRow() - player.getRow()) +
                    Math.abs(tile.getColumn() - player.getColumn());
            if (distance > 2) {
                validTiles.add(tile);
            }
        }
        if (validTiles.isEmpty()) return false;
        Tile chosenTile = validTiles.get(new Random().nextInt(validTiles.size()));
        chosenTile.setCharacter(enemy);
        enemy.setPosition(chosenTile.getRow(), chosenTile.getColumn());
        return true;
    }


    // Déposer la bombe à l'indice donné
    public void placeBomb() {
        if (gameOver || gameWon) return;
        if (player.getBombs().isEmpty()) return;
        int index = player.getCurrentBombIndex();
        if (index < 0 || index >= player.getBombs().size()) return;
        AbstractBomb bomb = player.removeBomb(index);
        bomb.setGameMap(map);
        bomb.setPosition(player.getRow(), player.getColumn());
        controller.bindBomb(bomb);
        new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(
                        javafx.util.Duration.seconds(bomb.getDelay()),
                        e -> bomb.explode(this)
                )
        ).play();
    }
    // Explosion d'une tuile (appelée par les bombes)
    public void explode(int row, int col, int range) {
        List<Tile> explodedTiles = new ArrayList<>();
        GameMap map = this.map;

        // Centre
        if (map.isOnMap(row, col)) {
            Tile t = map.get(row, col);
            t.explode();
            explodedTiles.add(t);
            affectCharacter(t);
        }

        // Directions : haut, bas, gauche, droite
        int[][] dirs = { {-1,0}, {1,0}, {0,-1}, {0,1} };
        for (int[] dir : dirs) {
            for (int i = 1; i <= range; i++) {
                int r = row + dir[0]*i;
                int c = col + dir[1]*i;
                if (!map.isOnMap(r, c)) break;
                Tile t = map.get(r, c);
                t.explode();
                explodedTiles.add(t);
                affectCharacter(t);
                // Arrête la propagation si c'est un mur solide ou une brique
                if (t.getContent() == TileContent.SOLID_WALL || t.getContent() == TileContent.BRICK_WALL) break;
            }
        }
        controller.showExplosion(explodedTiles);
    }

    // Méthode utilitaire pour affecter les personnages
    private void affectCharacter(Tile t) {
        AbstractCharacter ch = t.getCharacter();
        if (ch != null) {
            ch.decHealth();
            if (ch instanceof Enemy && ch.getHealth() <= 0) removeEnemy((Enemy) ch);
            if (ch instanceof Player && ch.getHealth() <= 0) playerDied();
        }
    }

    public void movePlayerUp()    { if (!gameOver && !gameWon) moveTo(player, player.getRow() - 1, player.getColumn()); }
    public void movePlayerDown()  { if (!gameOver && !gameWon) moveTo(player, player.getRow() + 1, player.getColumn()); }
    public void movePlayerLeft()  { if (!gameOver && !gameWon) moveTo(player, player.getRow(), player.getColumn() - 1); }
    public void movePlayerRight() { if (!gameOver && !gameWon) moveTo(player, player.getRow(), player.getColumn() + 1); }

    private void moveTo(AbstractCharacter character, int targetRow, int targetCol) {
        if (!map.isOnMap(targetRow, targetCol)) return;
        Tile targetTile = map.get(targetRow, targetCol);
        if (!targetTile.getContent().isEmpty()) {
            return;
        }
        AbstractCharacter targetCharacter = targetTile.getCharacter();
        if (targetCharacter != null) {
            if (character instanceof Player && targetCharacter instanceof Enemy) {
                playerDied();
                return;
            }
            if (character instanceof Enemy && targetCharacter instanceof Player) {
                playerDied();
                return;
            }
            return;
        }
        map.get(character.getRow(), character.getColumn()).removeCharacter();
        character.setPosition(targetRow, targetCol);
        targetTile.setCharacter(character);
        controller.moveCharacterView(character, targetRow, targetCol);
    }

    public void removeEnemy(Enemy enemy) {
        enemies.remove(enemy);
        map.get(enemy.getRow(), enemy.getColumn()).removeCharacter();
        controller.removeCharacterView(enemy);
        controller.updateEnemyCount(enemies.size());
        if (enemies.isEmpty()) {
            handleVictory();
        }
    }

    public void playerDied() {
        if (gameOver || gameWon) return;
        player.decHealth();
        controller.updateLife(player.getHealth());
        if (player.getHealth() <= 0) {
            gameOver = true;
            controller.showGameOver();
        }
    }

    private void handleVictory() {
        gameWon = true;
        controller.showVictory();
    }

    private void moveEnemies() {
        if (gameOver || gameWon) return;
        for (Enemy enemy : new ArrayList<>(enemies)) {
            int[] move = enemy.getRandomMove(map);
            if (move[0] != enemy.getRow() || move[1] != enemy.getColumn()) {
                map.get(enemy.getRow(), enemy.getColumn()).removeCharacter();
                enemy.setPosition(move[0], move[1]);
                map.get(move[0], move[1]).setCharacter(enemy);
                controller.moveCharacterView(enemy, move[0], move[1]);
            }
        }
    }

    public Player getPlayer() { return player; }
    public List<Enemy> getEnemies() { return enemies; }
    public GameMap getMap() { return map; }
    public boolean isGameOver() { return gameOver; }
    public boolean isGameWon() { return gameWon; }
}