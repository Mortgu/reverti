package de.oth.manager.game;

import de.oth.manager.game.state.InitializeState;

public class GameStateManager {

    private final GameState[] gameStates;
    private GameState currentGameState;

    public GameStateManager() {
        gameStates = new GameState[4];

        gameStates[GameState.INITIALIZE] = new InitializeState();
        gameStates[GameState.PLAYING] = new InitializeState();
        gameStates[GameState.BOMB_PHASE] = new InitializeState();
        gameStates[GameState.END_PHASE] = new InitializeState();
    }

    public void setGameState(int gameState) {
        if (currentGameState != null)
            currentGameState.stop();
        currentGameState = gameStates[gameState];
        currentGameState.start();
    }

    public void stopCurrentGameState() {
        if (currentGameState != null) {
            currentGameState.stop();
            currentGameState = null;
        }
    }

    public boolean isGameState(int gameState) {
        return currentGameState == gameStates[gameState];
    }

    public GameState getCurrentGameState() {
        return currentGameState;
    }

    public GameState[] getGameStates() {
        return gameStates;
    }
}
