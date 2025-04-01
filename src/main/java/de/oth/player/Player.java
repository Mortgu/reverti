package de.oth.player;

import java.util.ArrayList;
import de.oth.map.Map;

enum MoveState {
    VALID,
    INVALID,
    POSSIBLE,
}

public class Player {
    private final int playerNumber;

    // 1d list of all player coordinates for quickly searching the valid moves
    // example: 40
    // row = 40 / map_width
    // col = 40 % map_width
    private ArrayList<Integer> playerStones;

    // 1d list of all validMoves where the player can place his stone
    private ArrayList<Integer> validMoves;

    private final Map map;

    public Player(int playerNumber, Map map) {
        this.playerNumber = playerNumber;
        this.playerStones = new ArrayList<Integer>();
        this.validMoves = new ArrayList<Integer>();
        this.map = map;
    }

    public int getPlayerNumber() {
        return this.playerNumber;
    }

    public ArrayList<Integer> getPlayerStones() {
        return this.playerStones;
    }

    public void addPlayerStone(int row, int col) {
        this.playerStones.add(row * map.getWidth() + col);
    }

    public void findPlayerStones() {
        for (int row = 0; row < map.getHeight(); row++) {
            for (int col = 0; col < map.getWidth(); col++) {
                if (map.getField(row, col) == (char) playerNumber + '0') {
                    addPlayerStone(row, col);
                }
            }
        }
    }

    public void printPlayerStones() {
        System.out.println("### playerStones ###");
        for (int stone : this.playerStones) {
            int row = stone / map.getWidth();
            int col = stone % map.getWidth();

            System.out.println("stone at [" + row + ", " + col + "]");
        }
    }

    public ArrayList<Integer> getValidMoves() {
        return this.validMoves;
    }

    public void addValidMove(int row, int col) {
        this.validMoves.add(row * map.getWidth() + col);
    }

    public boolean isValidMovePresent(int row, int col) {
        for (int num : validMoves) {
            if (num == row * map.getWidth() + col) {
                return true;
            }
        }
        return false;
    }

    public void printValidMoves() {
        System.out.println("### validMoves ###");
        for (int move : this.validMoves) {
            int row = move / map.getWidth();
            int col = move % map.getWidth();
            map.setField(row, col, '+');

            System.out.println("valid move at [" + row + ", " + col + "]");
        }
    }

    // a reversi move is valid if the tile is free its previous tile is occupied by
    // another player
    public MoveState checkMove(int row, int col, int direction) {
        if (row <= -1 || row >= map.getHeight() || col <= -1 || col >= map.getWidth()) {
            return MoveState.INVALID;
        }

        char currentMapTile = map.getField(row, col);
        char previousMapTile;
        switch (direction) {
            // north
            case 0:
                previousMapTile = map.getField(row + 1, col);
                break;
            // northeast
            case 1:
                previousMapTile = map.getField(row + 1, col - 1);
                break;
            // east
            case 2:
                previousMapTile = map.getField(row, col - 1);
                break;
            // southeast
            case 3:
                previousMapTile = map.getField(row - 1, col - 1);
                break;
            // south
            case 4:
                previousMapTile = map.getField(row - 1, col);
                break;
            // southwest
            case 5:
                previousMapTile = map.getField(row - 1, col + 1);
                break;
            // west
            case 6:
                previousMapTile = map.getField(row, col + 1);
                break;
            // northwest
            case 7:
                previousMapTile = map.getField(row + 1, col + 1);
                break;
            default:
                previousMapTile = ' ';
                System.out.println("Direction out of range! Only values from 0-7");
                break;
        }

        // only if the field is free ('0') and the previous field a number other than
        // the player
        if (currentMapTile == '0' && previousMapTile != '0' && Character.isDigit(previousMapTile)
                && previousMapTile != (char) playerNumber + '0') {
            return MoveState.VALID;
        } else if ((currentMapTile == '0' && previousMapTile == (char) playerNumber + '0') || currentMapTile == '-'
                || currentMapTile == (char) playerNumber + '0') {
            return MoveState.INVALID;
        } else {
            return MoveState.POSSIBLE;
        }
    }

    // this function fills the validMoves list using the flood fill algorithm
    public void findValidMoves() {
        for (int stone : this.playerStones) {
            int playerStoneRow = stone / map.getWidth();
            int playerStoneCol = stone % map.getWidth();

            // go through all cardinal directions

            // check north
            // only check if stone is NOT on the upper edge of the map
            if (playerStoneRow >= 1) {
                int row = playerStoneRow - 1;
                MoveState moveCheck;
                while ((moveCheck = checkMove(row, playerStoneCol, 0)) != MoveState.INVALID) {
                    if (moveCheck == MoveState.VALID && !isValidMovePresent(row, playerStoneCol)) {
                        addValidMove(row, playerStoneCol);
                        break;
                    }
                    row--;
                }
            }

            // check northeast
            // only check if stone is NOT on the upper AND right edge of the map
            if (playerStoneRow >= 1 && playerStoneCol < map.getWidth() - 1) {
                int row = playerStoneRow - 1;
                int col = playerStoneCol + 1;
                MoveState moveCheck;
                while ((moveCheck = checkMove(row, col, 1)) != MoveState.INVALID) {
                    if (moveCheck == MoveState.VALID && !isValidMovePresent(row, col)) {
                        addValidMove(row, col);
                        break;
                    }
                    row--;
                    col++;
                }
            }

            // check east
            // only check if stone is NOT on the right edge of the map
            if (playerStoneCol < map.getWidth() - 1) {
                int col = playerStoneCol + 1;
                MoveState moveCheck;
                while ((moveCheck = checkMove(playerStoneRow, col, 2)) != MoveState.INVALID) {
                    if (moveCheck == MoveState.VALID && !isValidMovePresent(playerStoneRow, col)) {
                        addValidMove(playerStoneRow, col);
                        break;
                    }
                    col++;
                }
            }

            // check southeast
            // only check if stone is NOT on the right AND lower edge of the map
            if (playerStoneCol < map.getWidth() - 1 && playerStoneRow < map.getHeight() - 1) {
                int row = playerStoneRow + 1;
                int col = playerStoneCol + 1;
                MoveState moveCheck;
                while ((moveCheck = checkMove(row, col, 3)) != MoveState.INVALID) {
                    if (moveCheck == MoveState.VALID && !isValidMovePresent(row, col)) {
                        addValidMove(row, col);
                        break;
                    }
                    row++;
                    col++;
                }

            }

            // check south
            // only check if stone is NOT on the lower edge of the map
            if (playerStoneRow < map.getHeight() - 1) {
                int row = playerStoneRow + 1;
                MoveState moveCheck;
                while ((moveCheck = checkMove(row, playerStoneCol, 4)) != MoveState.INVALID) {
                    if (moveCheck == MoveState.VALID && !isValidMovePresent(row, playerStoneCol)) {
                        addValidMove(row, playerStoneCol);
                        break;
                    }
                    row++;
                }
            }

            // check southwest
            // only check if stone is NOT on the lower AND left edge of the map
            if (playerStoneRow < map.getHeight() - 1 && playerStoneCol >= 1) {
                int row = playerStoneRow + 1;
                int col = playerStoneCol - 1;
                MoveState moveCheck;
                while ((moveCheck = checkMove(row, col, 5)) != MoveState.INVALID) {
                    if (moveCheck == MoveState.VALID && !isValidMovePresent(row, col)) {
                        addValidMove(row, col);
                        break;
                    }
                    row++;
                    col--;
                }
            }

            // check west
            // only check if stone is NOT on the left edge of the map
            if (playerStoneCol >= 1) {
                int col = playerStoneCol - 1;
                MoveState moveCheck;
                while ((moveCheck = checkMove(playerStoneRow, col, 6)) != MoveState.INVALID) {
                    if (moveCheck == MoveState.VALID && !isValidMovePresent(playerStoneRow, col)) {
                        addValidMove(playerStoneRow, col);
                        break;
                    }
                    col--;
                }
            }

            // check northwest
            // only check if stone is NOT on the left AND upper edge of the map
            if (playerStoneRow >= 1 && playerStoneCol >= 1) {
                {
                    int row = playerStoneRow - 1;
                    int col = playerStoneCol - 1;
                    MoveState moveCheck;
                    while ((moveCheck = checkMove(row, col, 7)) != MoveState.INVALID) {
                        if (moveCheck == MoveState.VALID && !isValidMovePresent(row, col)) {
                            addValidMove(row, col);
                            break;
                        }
                        row--;
                        col--;
                    }
                }
            }

            // check north
            // only check if stone is NOT on the upper edge of the map
            // if (playerStoneRow >= 2) {
            // for (int row = playerStoneRow - 2; row >= 0; row--) {
            // MoveState moveCheck = checkMove(row, playerStoneCol, 0);
            // if (moveCheck == MoveState.VALID && !isValidMovePresent(row, playerStoneCol))
            // {
            // addValidMove(row, playerStoneCol);
            // break;
            // } else if (moveCheck == MoveState.INVALID) {
            // break;
            // }
            // }
            // }

            // // check east
            // // only check if stone is NOT on the right edge of the map
            // if (playerStoneCol <= map.getWidth() - 2) {
            // for (int col = playerStoneCol + 2; col < map.getWidth(); col++) {
            // MoveState moveCheck = checkMove(playerStoneRow, col, 2);
            // if (moveCheck == MoveState.VALID && !isValidMovePresent(playerStoneRow, col))
            // {
            // addValidMove(playerStoneRow, col);
            // break;
            // } else if (moveCheck == MoveState.INVALID) {
            // break;
            // }
            // }
            // }

            // // check south
            // // only check if stone is NOT on the lower edge of the map
            // if (playerStoneRow <= map.getHeight() - 2) {
            // for (int row = playerStoneRow + 2; row < map.getHeight(); row++) {
            // MoveState moveCheck = checkMove(row, playerStoneCol, 4);
            // if (moveCheck == MoveState.VALID && !isValidMovePresent(row, playerStoneCol))
            // {
            // addValidMove(row, playerStoneCol);
            // break;
            // } else if (moveCheck == MoveState.INVALID) {
            // break;
            // }

            // }
            // }

            // // check west
            // // only check if stone is NOT on the left edge of the map
            // if (playerStoneCol >= 2) {
            // for (int col = playerStoneCol - 2; col >= 0; col--) {
            // MoveState moveCheck = checkMove(playerStoneRow, col, 6);
            // if (moveCheck == MoveState.VALID && !isValidMovePresent(playerStoneRow, col))
            // {
            // addValidMove(playerStoneRow, col);
            // break;
            // } else if (moveCheck == MoveState.INVALID) {
            // break;
            // }
            // }
            // }
        }
    }
}