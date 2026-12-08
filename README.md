# SAÉ Blackjack

Blackjack game played in the terminal, written in Java during the first year of the BUT Informatique (IUT Montpellier-Sète). Team of three: Léo Gaillard, Yasser and Kylian.

## Features

- Several human or computer players against the dealer
- Bets, insurance, surrender, double down, configurable Blackjack payout coefficient
- Shoe of 1 to 8 decks
- Computer players driven by an AI that estimates the expected gain of each decision with Monte-Carlo simulations of the dealer (100,000 games per dealer up-card)
- Simulation mode to measure the AI over thousands of rounds

## Structure

- `Blackjack.java`, `ExtendedBlackjack.java`: first, procedural version
- `POOBJ/`: object-oriented version (`Card`, `CardSequence`, `Hand`, `Shoe`, `Player`, `Dealer`, `IA`, `BlackjackGame`, `UserInterface`)
- `POOBJ/REEADME.txt`: team contributions and AI test results

## My part

Card classes (card, card sequence, hand, shoe) and the game logic: dealing, scores with aces counted as 1 or 11, dealer turn.

## Run

```bash
cd POOBJ
javac *.java
java BlackjackMain
```

A playable web version is available on my portfolio.
