[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/nq2gC4bt)
# Millions

Millions is a JavaFX stock trading game where you create a player, start with a chosen budget, and try to grow your portfolio over time. The game loads stock data from an S&P 500 CSV file, lets you buy and sell shares, tracks your transaction history, and saves progress locally so you can continue later.

## Features

- Create a new player with a custom name and starting budget.
- Load an existing saved player from the `savedplayers/` folder.
- Browse the market, portfolio, dashboard, and transaction history.
- Buy and sell stocks with commissions and tax handling.
- Advance through weekly market changes.
- Save and restore player state, holdings, transactions, and stock history.
- Use a fullscreen desktop UI with custom styling and icons.

## Requirements

- Java 25
- Maven 3.9.11
- A desktop environment that supports JavaFX

## Run the application

From the project root, start the game with:

```bash
mvn javafx:run
```

## Run tests

```bash
mvn test
```

## Save files

Saved games are written to the `savedplayers/` directory. For each player, the app stores three files:

- `<Name>_player.json` for the player profile, cash, week, and portfolio
- `<Name>_transactions.json` for the transaction archive
- `<Name>_stocks.json` for historical stock price data

## Data source

The initial stock list is loaded from `src/main/resources/data/sp500.csv` when the game starts.

## Project structure

- `src/main/java/edu/ntnu/iir/bidata/` - application entry point, controllers, models, UI, and utilities
- `src/main/resources/` - CSV data, images, and CSS
- `src/test/java/` - unit tests for the model and calculators

## Notes

- Player names are used as save-file names, so the app sanitizes them for safe file storage.
- If stock data cannot be loaded, the application exits because the game cannot run without market data.