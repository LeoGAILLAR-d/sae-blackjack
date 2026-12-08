import java.io.PrintStream;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;

public class Blackjack {

    public static Scanner input = new Scanner(System.in).useLocale(Locale.US);
    public static PrintStream output = System.out;
    public static Random random = new Random();

    public static void main(String[] args) {
        int nombreJoueurs;
        int nombrePaquets;
        double[] sommesJoueurs;

        do {
            output.print(" Donner le nombre de joueurs (entre 1 et 6) : ");
            nombreJoueurs = input.nextInt();
            if (nombreJoueurs < 1 || nombreJoueurs > 6) output.println(" Réponse incorrecte !");
        } while (nombreJoueurs < 1 || nombreJoueurs > 6);

        do {
            output.print("\n Donner le nombre de paquets de 52 cartes utilisés (entre 1 et 8) : ");
            nombrePaquets = input.nextInt();
            if (nombrePaquets < 1 || nombrePaquets > 8) output.println(" Réponse incorrecte !");
        } while (nombrePaquets < 1 || nombrePaquets > 8);

        sommesJoueurs = new double[nombreJoueurs];

        output.println("\n     PREMIÈRE PARTIE\n");
        playGame(nombreJoueurs, nombrePaquets);
    }

    public static int cardsNumber(int[] T) {
        return T[0];
    }

    public static int[] generateCards(int n) {
        int[] deck = new int[52 * n + 1];
        deck[0] = 52 * n;
        for (int i = 1; i <= 52 * n; i++) deck[i] = (i - 1) % 13 + 1;
        return deck;
    }

    public static void shuffleCards(int[] deck) {
        for (int i = 1; i <= deck[0]; i++) {
            int k = 1 + random.nextInt(deck[0]);
            int tmp = deck[i];
            deck[i] = deck[k];
            deck[k] = tmp;
        }
    }

    public static int drawCard(int[] deck, int[] hand) {
    int card = deck[1];

    
    for (int i = 1; i < deck[0]; i++) {
        deck[i] = deck[i + 1];
    }

    deck[0]--;          
    hand[0]++;          
    hand[hand[0]] = card;

    return card;
}



    public static void dealInitialCards(boolean[] playerIsActive, int[][] playerHand, int[] dealerHand, int[] deck) {
        for (int i = 0; i < playerIsActive.length; i++) if (playerIsActive[i]) drawCard(deck, playerHand[i]);
        drawCard(deck, dealerHand);
        for (int i = 0; i < playerIsActive.length; i++) if (playerIsActive[i]) drawCard(deck, playerHand[i]);
        drawCard(deck, dealerHand);
    }

    public static double[][] playGame(int nombreJoueurs, int nombrePaquets) {
        double[][] soldes = new double[2][nombreJoueurs];
        double[] mises = new double[nombreJoueurs];
        boolean[] actifs = new boolean[nombreJoueurs];
        int[] sabot = generateCards(nombrePaquets);
        shuffleCards(sabot);
        int[][] mains = new int[nombreJoueurs + 1][53];

        for (int i = 0; i < nombreJoueurs; i++) {
            double somme;
            do {
                output.printf("\n Donner la somme en Euros que possède le joueur %d (entre 1.0 et 1000000.0) : ", i + 1);
                somme = input.nextDouble();
                if (somme < 1.0 || somme > 1000000.0) output.println("Réponse incorrecte !");
            } while (somme < 1.0 || somme > 1000000.0);
            soldes[0][i] = somme;
            soldes[1][i] = somme;
            actifs[i] = true;
        }

        output.println("Choix des mises \n");
        output.println("Pour arrêter de jouer, choisir la mise 0, cet arrêt sera définitif.");
        output.println("Sinon, choisir une mise strictement positive.\n");

        for (int i = 0; i < nombreJoueurs; i++) {
            output.printf("Joueur %d, donne ta mise en Euros (entre 0.0 et %.1f) : ", i + 1, soldes[1][i]);
            double mise = input.nextDouble();
            while (mise < 0 || mise > soldes[1][i]) {
                output.println("Réponse incorrecte !");
                output.printf("Joueur %d, donne ta mise en Euros (entre 0.0 et %.1f) : ", i + 1, soldes[1][i]);
                mise = input.nextDouble();
            }
            mises[i] = mise;
            soldes[1][i] -= mise;
            if (mise == 0) actifs[i] = false;
        }

        int[] mainCroupier = new int[53];

        dealInitialCards(actifs, mains, mainCroupier, sabot);
        displayGameInit(actifs, soldes[1], mises, mains, mainCroupier[1]);

        output.println("\nFaites vos jeux !");

        for (int i = 0; i < nombreJoueurs; i++) {
            if (actifs[i]) playerPlayTurn(i, soldes[1][i], mises[i], mains[i], sabot);
        }

        output.println("\n--> Tour du croupier");
        while (calculerPoints(mainCroupier) < 17) {
            int carte = drawCard(sabot, mainCroupier);
            output.printf("Le croupier tire un %s.%n", cardName(carte));
        }

        int pointsCroupier = calculerPoints(mainCroupier);
        if (pointsCroupier > 21) output.println("Le croupier a dépassé 21 points !");

        output.println("--> Résultats de la partie <--");
output.println();
        output.printf("Le croupier a %d points.%n%n", pointsCroupier);

        for (int i = 0; i < nombreJoueurs; i++) {
            if (!actifs[i]) continue;

            int pointsJoueur = calculerPoints(mains[i]);

            output.printf("Résultat du joueur %d%n", i + 1);
            output.printf("solde = %.1f € / mise = %.1f € / cartes : ", soldes[1][i], mises[i]);

            for (int j = 1; j <= mains[i][0]; j++) {
                if (j > 1 && j == mains[i][0]) output.print(" et ");
                else if (j > 1) output.print(", ");
                output.print(cardName(mains[i][j]));
            }
            output.println();

            if (pointsJoueur == 22) {
                output.println("Tu as un Black Jack.");
                double gain = 3.0 * mises[i];
                soldes[1][i] += gain;
                output.printf("Tu gagnes contre le croupier avec un Black Jack, tu récupères 3.0 fois ta mise, soit %.1f €%n", gain);
            }
            else if (pointsJoueur > 21) {
                output.println("Tu as dépassé 21 points.");
                output.println("Tu perds contre le croupier, tu ne récupères rien.");
            }
            else if (pointsCroupier == 0 || pointsJoueur > pointsCroupier) {
                double gain = 2.5 * mises[i];
                soldes[1][i] += mises[i] + gain;
                output.printf("Tu as %d points.%n", pointsJoueur);
                output.printf("Tu gagnes contre le croupier, tu récupères 2.5 fois ta mise, soit %.1f €%n", gain);
            }
            else if (pointsJoueur == pointsCroupier) {
                soldes[1][i] += mises[i];
                output.printf("Tu as %d points.%n", pointsJoueur);
                output.printf("Tu es à égalité avec le croupier, tu récupères ta mise, soit %.1f €%n", mises[i]);
            }
            else {
                output.println("Tu perds contre le croupier, tu ne récupères rien.");
            }

            output.printf("Ton solde est de %.1f €%n%n", soldes[1][i]);
        }

        output.println("    NOUVELLE PARTIE ?");
        return soldes;
    }

    public static void displayGameInit(boolean[] playerIsActive, double[] playerMoney, double[] playerBet, int[][] playerHand, int dealerVisibleCard) {
    for (int i = 0; i < playerIsActive.length; i++) {

        if (playerIsActive[i]) {

            output.printf("Joueur %d : solde = %.1f € / mise = %.1f € / cartes : ",
                    i + 1, playerMoney[i], playerBet[i]);

            int nb = playerHand[i][0];

            
            output.print(cardName(playerHand[i][1]));

            
            for (int j = 2; j <= nb; j++) {
                if (j == nb)
                    output.print(" et " + cardName(playerHand[i][j]));
                else
                    output.print(", " + cardName(playerHand[i][j]));
            }

            output.println();
        }
    }

    output.printf("Le croupier a les cartes %s et ? .%n", cardName(dealerVisibleCard));
}




    public static int calculerPoints(int[] main) {
        int points = 0;
        int as = 0;
        for (int i = 1; i <= main[0]; i++) {
            int carte = main[i];
            if (carte > 10) points += 10;
            else if (carte == 1) {
                as++;
                points += 11;
            } else points += carte;
        }
        while (points > 21 && as > 0) {
            points -= 10;
            as--;
        }
        return points;
    }

    public static String cardName(int valeur) {
        switch (valeur) {
            case 1: return "as";
            case 11: return "valet";
            case 12: return "dame";
            case 13: return "roi";
            default: return String.valueOf(valeur);
        }
    }

    public static void announcePlayerTurn(int numero) {
        output.printf("%n--> Tour du joueur %d%n", numero);
    }

    public static void displayPlayerGameState(double pMoney, double pBet, int[] pHand) {
        output.printf("solde = %.1f € / mise = %.1f € / cartes : ", pMoney, pBet);
        for (int j = 1; j <= pHand[0]; j++) {
            if (j > 1 && j == pHand[0]) output.print(" et ");
            else if (j > 1) output.print(", ");
            output.print(cardName(pHand[j]));
        }
        output.println();
    }

    public static int minScore(int[] hand) {
        int s = 0;
        for (int i = 1; i <= hand[0]; i++) {
            int c = hand[i];
            if (c > 10) s += 10;
            else if (c == 1) s += 1;
            else s += c;
        }
        return s;
    }

    public static int bestScore(int[] hand) {
        return calculerPoints(hand);
    }

    public static boolean hasAnAce(int[] hand) {
        for (int i = 1; i <= hand[0]; i++) if (hand[i] == 1) return true;
        return false;
    }

    public static void displayBlackJack() {
        output.println("Black Jack !");
    }

    public static void displayNewCardAndPoints(int newCard, int minScore, int bestScore, boolean isPlayer) {
        if (newCard > 0) {
            if (isPlayer) output.printf("Tu as tiré un %s.%n", cardName(newCard));
            else output.printf("Le croupier tire un %s.%n", cardName(newCard));
        }
        if (bestScore != minScore)
            output.printf("Tu as %d ou %d points.%n", minScore, bestScore);
        else
            output.printf("Tu as %d poiints.%n", minScore);
    }

   public static int playerPlayTurn(int i, double pMoney, double pBet, int[] pHand, int[] deck) {

    announcePlayerTurn(i + 1);

    // Affichage de la main
    output.printf("solde = %.1f € / mise = %.1f € / cartes : ", pMoney, pBet);
    if (pHand[0] == 1) {
        output.print(cardName(pHand[1]));
    } else if (pHand[0] == 2) {
        output.print(cardName(pHand[1]) + " et " + cardName(pHand[2]));
    } else {
        output.print(cardName(pHand[1]));
        for (int j = 2; j < pHand[0]; j++) {
            output.print(", " + cardName(pHand[j]));
        }
        output.print(" et " + cardName(pHand[pHand[0]]));
    }
    output.println();

    // *** Black Jack immédiat ***
    if (bestScore(pHand) == 21 && pHand[0] == 2) {
        output.println("Black Jack !!!");
        return 22;
    }

    int min = minScore(pHand);
    int best = bestScore(pHand);

    if (best != min)
        output.printf("Tu as %d ou %d points.%n", min, best);
    else
        output.printf("Tu as %d points.%n", min);

    while (true) {

        if (best >= 21) break;

        output.print("Veux-tu tirer une carte [oui/non] ? ");
        String rep = input.next().toLowerCase();

        if (!rep.equals("oui")) break;

        int c = drawCard(deck, pHand);

        String nom = cardName(c);
        String article = (nom.equals("dame")) ? "une" : "un";

        min = minScore(pHand);
        best = bestScore(pHand);

        if (best != min)
            output.printf("Tu as tiré %s %s. Tu as %d ou %d points.%n", article, nom, min, best);
        else
            output.printf("Tu as tiré %s %s. Tu as %d points.%n", article, nom, best);
    }

    int scoreFinal = bestScore(pHand);

    if (scoreFinal > 21) {
        output.println("Tu as dépassé 21 points !");
        return -1;
    }

    return scoreFinal;
}


    public static int updateMinScore(int minScore, int newCard) {
        if (newCard > 10) return minScore + 10;
        if (newCard == 1) return minScore + 1;
        return minScore + newCard;
    }

    public static boolean updateHasAnAce(boolean hasAnAce, int newCard) {
        return hasAnAce || newCard == 1;
    }

    public static int bestScore(int minScore, boolean hasAnAce) {
        if (hasAnAce && minScore + 10 <= 21) return minScore + 10;
        return minScore;
    }




    public static int playDrawingPhase(int[] hand, int minScore, boolean hasAnAce, int bestScore, boolean isPlayer, int[] deck) {

        if (!isPlayer) {
            int currentMinScore = minScore;
            boolean currentHasAnAce = hasAnAce;
            int currentBestScore = bestScore;

            while (currentBestScore < 17) {
                int carte = drawCard(deck, hand);

                currentMinScore = updateMinScore(currentMinScore, carte);
                currentHasAnAce = updateHasAnAce(currentHasAnAce, carte);
                currentBestScore = bestScore(currentMinScore, currentHasAnAce);

                output.printf("Le croupier a tiré un %s. Il a %d points.%n", cardName(carte), currentBestScore);
            }
            
            output.printf("==> %d%n", currentBestScore);
            
            if (currentBestScore > 21) return 0;
            return currentBestScore;


        }

        int currentMinScore = minScore;
        boolean currentHasAnAce = hasAnAce;
        int currentBestScore = bestScore;

        while (true) {
            if (currentBestScore != currentMinScore)
                output.printf("Tu as %d ou %d points.%n", currentMinScore, currentBestScore);
            else
                output.printf("Tu as %d points.%n", currentMinScore);

            if (currentBestScore >= 21) break;

            output.print("Veux-tu tirer une carte [oui/non] ? ");
            String rep = input.next().toLowerCase();
            if (!rep.equals("oui")) break;

            int c = drawCard(deck, hand);

            currentMinScore = updateMinScore(currentMinScore, c);
            currentHasAnAce = updateHasAnAce(currentHasAnAce, c);
            currentBestScore = bestScore(currentMinScore, currentHasAnAce);

            output.printf("Tu as tiré un %s.%n", cardName(c));
        }

        int scoreFinal = currentBestScore;
        if (scoreFinal > 21) {
            output.println("Tu as dépassé 21 points !");
            return -1;
        }
        return scoreFinal;
    }


    public static int dealerPlayTurn(int[] dealerHand, int[] deck) {
        if (bestScore(dealerHand) == 21 && dealerHand[0] == 2) return 22;
        while (bestScore(dealerHand) < 17) drawCard(deck, dealerHand);
        int score = bestScore(dealerHand);
        if (score > 21) return 0;
        return score;
    }

    public static double playerNewMoney(double pMoney, double pBet, int pScore, int dealerScore) {
        if (pScore == -1) return pMoney;
        if (pScore == 22) return pMoney + 3 * pBet;
        if (dealerScore == 0) return pMoney + 2.5 * pBet;
        if (pScore > dealerScore) return pMoney + 2.5 * pBet;
        if (pScore == dealerScore) return pMoney + pBet;
        return pMoney;
    }


    public static boolean playRound(boolean[] playerIsActive, double[] playerMoney, int[] deck) {
    int nombreJoueurs = playerIsActive.length;
    double[][] soldes = new double[2][nombreJoueurs];
    double[] mises = new double[nombreJoueurs];
    boolean[] actifs = new boolean[nombreJoueurs];
    int[][] mains = new int[nombreJoueurs + 1][53];

    for (int i = 0; i < nombreJoueurs; i++) {
        soldes[0][i] = playerMoney[i];
        soldes[1][i] = playerMoney[i];
        actifs[i] = playerIsActive[i];
    }

    output.println("Choix des mises");
    output.println("Pour arrêter de jouer, mettre 0.");
    output.println("Sinon, choisir une mise strictement positive.\n");

    collectBets(actifs, soldes[1], mises);

    for (int i = 0; i < nombreJoueurs; i++) {
        playerIsActive[i] = actifs[i];
    }

    int[] mainCroupier = new int[53];

    dealInitialCards(actifs, mains, mainCroupier, deck);
    displayGameInit(actifs, soldes[1], mises, mains, mainCroupier[1]);

    output.println("\nFaites vos jeux !");

    for (int i = 0; i < nombreJoueurs; i++) {
        if (actifs[i]) {
            playerPlayTurn(i, soldes[1][i], mises[i], mains[i], deck);
        }
    }

    output.println("\n--> Tour du croupier");

    while (calculerPoints(mainCroupier) < 17) {
        int carte = drawCard(deck, mainCroupier);
        output.printf("Le croupier tire un %s.%n", cardName(carte));
    }

    int pointsCroupier = calculerPoints(mainCroupier);
    if (pointsCroupier > 21) output.println("Le croupier a dépassé 21 points !");

    output.println("--> Résultats de la partie <--");
output.println();
    output.printf("Le croupier a %d points.%n%n", pointsCroupier);

    for (int i = 0; i < nombreJoueurs; i++) {

        if (!actifs[i]) continue;

        int pointsJoueur = calculerPoints(mains[i]);

        output.printf("Résultat du joueur %d%n", i + 1);
        output.printf("solde = %.1f € / mise = %.1f € / cartes : ",
                soldes[1][i], mises[i]);

        for (int j = 1; j <= mains[i][0]; j++) {
            if (j > 1 && j == mains[i][0]) output.print(" et ");
            else if (j > 1) output.print(", ");
            output.print(cardName(mains[i][j]));
        }
        output.println();

        if (pointsJoueur == 22) {
            double gain = 3.0 * mises[i];
            soldes[1][i] += gain;
            output.println("Tu as un Black Jack.");
            output.printf("Tu gagnes 3.0 fois ta mise, soit %.1f €%n", gain);
        }
        else if (pointsJoueur > 21) {
            output.println("Tu as dépassé 21 points.");
            output.println("Tu perds contre le croupier, tu ne récupères rien.");
        }
        else if (pointsCroupier == 0 || pointsJoueur > pointsCroupier) {
            double gain = 2.5 * mises[i];
            soldes[1][i] += mises[i] + gain;
            output.printf("Tu as %d points.%n", pointsJoueur);
            output.printf("Tu gagnes 2.5 fois ta mise, soit %.1f €%n", gain);
        }
        else if (pointsJoueur == pointsCroupier) {
            soldes[1][i] += mises[i];
            output.printf("Tu as %d points.%n", pointsJoueur);
            output.printf("Tu es à égalité avec le croupier, tu récupères ta mise, soit %.1f €%n", mises[i]);        }
        else {
            output.println("Tu perds contre le croupier, tu ne récupères rien.");
        }

        output.printf("Ton solde est de %.1f €%n%n", soldes[1][i]);
        playerMoney[i] = soldes[1][i];
    }

    output.println("    NOUVELLE PARTIE ?");

    for (int i = 0; i < nombreJoueurs; i++) {
        if (playerIsActive[i]) return true;
    }
    return false;
}
public static int playTurn(boolean[] playerIsActive, double[] money, double[] bet, int[][] playerHand, int[] dealerHand, int[] playerScore, int[] deck) {

    output.println("Faites vos jeux !");

    // Tour du joueur
    for (int i = 0; i < playerIsActive.length; i++) {
        if (playerIsActive[i]) {
            playerScore[i] = playerPlayTurn(i, money[i], bet[i], playerHand[i], deck);
        }
    }

    // Tour du croupier
    output.println("\n--> Tour du croupier");
    output.printf("Le croupier a les cartes %s et %s.%n",
            cardName(dealerHand[1]), cardName(dealerHand[2]));

    int min = minScore(dealerHand);
    boolean ace = hasAnAce(dealerHand);
    int best = bestScore(min, ace);

    output.printf("Il a %d points.%n", best);

    while (best < 17) {
        int c = drawCard(deck, dealerHand);

        min = updateMinScore(min, c);
        ace = updateHasAnAce(ace, c);
        best = bestScore(min, ace);

        output.printf("Le croupier a tiré un %s. Il a %d points.%n",
                cardName(c), best);
    }

    return best;
}


    public static void collectBets(boolean[] playerIsActive, double[] playerMoney, double[] playerBet) {
        int nombreJoueurs = playerIsActive.length;

        for (int i = 0; i < nombreJoueurs; i++) {
            if (!playerIsActive[i]) {
                playerBet[i] = 0.0;
                continue;
            }

            double mise;
            do {
                output.printf("Joueur %d, donne ta mise en Euros (entre 0.0 et %.1f) : ",
                        i + 1, playerMoney[i]);
                mise = input.nextDouble();
                if (mise < 0.0 || mise > playerMoney[i]) {
                    output.println("Réponse incorrecte !");
                }
            } while (mise < 0.0 || mise > playerMoney[i]);

            playerBet[i] = mise;
            playerMoney[i] -= mise;

            if (mise == 0.0) {
                playerIsActive[i] = false;
            }
        }
    }
}
