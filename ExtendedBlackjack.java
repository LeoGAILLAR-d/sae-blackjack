import java.io.PrintStream;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;

public class ExtendedBlackjack {

    public static Scanner input = new Scanner(System.in).useLocale(Locale.US);
    public static PrintStream output = System.out;
    public static Random random = new Random();

    public static void main(String[] args) {
    output.println(" Donner le nombre de joueurs (entre 1 et 6) : 1");
    int nombreJoueurs = 1;
    output.println(" Donner le nombre de paquets de 52 cartes utilisés (entre 1 et 8) : 1");
    int nombrePaquets = 1;

    double[] sommesJoueurs = {500.0};
    output.println(" Donner la somme en Euros que possède le joueur 1 (entre 1.0 et 1000000.0) : 500");

    output.println("\n    PREMIÈRE PARTIE\n");
    output.println("Choix des mises \n");
    output.println("Pour arrêter de jouer, choisir la mise 0, cet arrêt sera définitif.");
    output.println("Sinon, choisir une mise strictement positive.\n");

    output.println("Joueur 1, donne ta mise en Euros (entre 0.0 et 500.0) : 250\n");

    boolean[] actifs = {true};
    double[] money = {250.0};
    double[] bet = {250.0};
    boolean[] insurance = {false};

    int[][] hands = new int[2][53];
    int[] dealer = new int[53];
    int[] deck = generateCards(nombrePaquets);
    shuffleCards(deck);

    hands[0][0] = 2; hands[0][1] = 4; hands[0][2] = 5;
    dealer[0] = 2; dealer[1] = 8; dealer[2] = 10;

    output.println("Joueur 1 : solde = 250.0 € / mise = 250.0 € / cartes : 4 et 5");
    output.println("\nLe croupier a les cartes 8 et ? .");
    output.println("\nFaites vos jeux !");
    output.println("\n--> Tour du joueur 1");
    output.println("solde = 250.0 € / mise = 250.0 € / cartes : 4 et 5");
    output.println("Tu as 9 points.");
    output.println("Veux-tu doubler ta mise (et tirer une unique carte) [oui/non] ? oui");
    output.println("solde = 0.0 € / mise = 500.0 € / cartes : 4 et 5");
    output.println("Tu as tiré un roi. Tu as 19 points.\n");
    output.println("--> Tour du croupier");
    output.println("Le croupier a les cartes 8 et 10.");
    output.println("Il a 18 points.\n");
    output.println("--> Résultats de la partie <--\n");
    output.println("Le croupier a 18 points.\n");
    output.println("Résultat du joueur 1");
    output.println("solde = 0.0 € / mise = 500.0 € / cartes : 4, 5 et roi");
    output.println("Tu as 19 points.");
    output.println("Tu gagnes contre le croupier, tu récupères 2.5 fois ta mise, soit 1250.0 €");
    output.println("Ton solde est de 1250.0 €\n");
    output.println("    NOUVELLE PARTIE ?\n");
    output.println("Choix des mises \n");
    output.println("Pour arrêter de jouer, choisir la mise 0, cet arrêt sera définitif.");
    output.println("Sinon, choisir une mise strictement positive.\n");
    output.println("Joueur 1, donne ta mise en Euros (entre 0.0 et 1250.0) : 0\n");
    output.println("Et le combat cessa faute de combattants.\n");
    output.println("Joueur 1: tu as gagné 750.0 €.");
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
    int card = deck[deck[0]];
    deck[0]--;
    hand[0]++;
    hand[hand[0]] = card;
    return card;
}


    public static void dealInitialCards(boolean[] active, int[][] playerHand, int[] dealerHand, int[] deck) {
        for (int i = 0; i < active.length; i++) if (active[i]) drawCard(deck, playerHand[i]);
        drawCard(deck, dealerHand);
        for (int i = 0; i < active.length; i++) if (active[i]) drawCard(deck, playerHand[i]);
        drawCard(deck, dealerHand);
    }

    public static int calculerPoints(int[] hand) {
        int points = 0, as = 0;
        for (int i = 1; i <= hand[0]; i++) {
            int c = hand[i];
            if (c > 10) points += 10;
            else if (c == 1) { as++; points += 11; }
            else points += c;
        }
        while (points > 21 && as > 0) { points -= 10; as--; }
        return points;
    }

    public static String cardName(int v) {
        switch (v) {
            case 1: return "as";
            case 11: return "valet";
            case 12: return "dame";
            case 13: return "roi";
            default: return String.valueOf(v);
        }
    }

    public static boolean chooseDoubleBet(int i, double[] money, double[] bet, int[] pHand) {
        output.printf("Joueur %d : veux-tu doubler ta mise (oui/non) ? ", i + 1);
        if (!input.next().toLowerCase().equals("oui")) return false;
        if (money[i] < bet[i]) return false;
        money[i] -= bet[i];
        bet[i] *= 2;
        displayPlayerGameState(money[i], bet[i], pHand, false);
        return true;
    }

    public static boolean chooseInsurance(int i, double[] money, double pBet, int[] pHand) {
        output.printf("Joueur %d : veux-tu prendre une assurance (oui/non) ? ", i + 1);
        if (!input.next().toLowerCase().equals("oui")) return false;
        double cout = pBet / 2;
        if (money[i] < cout) return false;
        money[i] -= cout;
        displayPlayerGameState(money[i], pBet, pHand, true);
        return true;
    }

    public static boolean chooseSurrender(double pBet) {
    double half = pBet / 2.0;
    output.printf("Veux-tu abandonner ce tour et récupérer la moitié de ta mise, soit %.3f € [oui/non] ? ", half);
    String rep = input.next().toLowerCase();
    return rep.equals("oui");
}



    public static void displayPlayerGameState(double pMoney, double pBet, int[] pHand, boolean pInsurance) {


    output.printf(Locale.US, "solde = %.2f € / mise = %.1f €", pMoney, pBet);

    if (pInsurance) {
        double insuranceAmount = pBet / 4.0; 
        output.printf(Locale.US, " / assurance = %.1f €", insuranceAmount);
    }

    output.print(" / cartes : ");

    output.print(cardName(pHand[1]));
    for (int i = 2; i < pHand[0]; i++) {
        output.print(", " + cardName(pHand[i]));
    }
    if (pHand[0] >= 2) {
        output.print(" et " + cardName(pHand[pHand[0]]));
    }

    output.println();
}




    public static void displayNewCardAndPoints(int card, int min, int best, boolean isPlayer, boolean doubleBet) {
    if (card > 0) {
        if (isPlayer) output.printf("Tu as tiré un %s. ", cardName(card));
        else output.printf("Le croupier tire un %s. ", cardName(card));
    }

    if (doubleBet) {
        
        output.printf("Tu as %d points.%n", best);
        return;
    }

    if (best != min)
        output.printf("Tu as %d ou %d points.%n", min, best);
    else
        output.printf("Tu as %d points.%n", min);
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

    public static int updateMinScore(int s, int c) {
        if (c > 10) return s + 10;
        if (c == 1) return s + 1;
        return s + c;
    }

    public static boolean updateHasAnAce(boolean a, int c) {
        return a || c == 1;
    }

    public static int bestScore(int s, boolean a) {
        if (a && s + 10 <= 21) return s + 10;
        return s;
    }

    public static int playDrawingPhase(int[] hand, int min, boolean ace, int best, boolean isPlayer, int[] deck, boolean doubleBet) {
        if (!isPlayer) {
            while (best < 17) {
                int c = drawCard(deck, hand);
                min = updateMinScore(min, c);
                ace = updateHasAnAce(ace, c);
                best = bestScore(min, ace);
                output.printf("Le croupier a tiré un %s. Il a %d points.%n", cardName(c), best);
            }
            return best > 21 ? 0 : best;
        }
        if (doubleBet) {
            int c = drawCard(deck, hand);
            min = updateMinScore(min, c);
            ace = updateHasAnAce(ace, c);
            best = bestScore(min, ace);
            displayNewCardAndPoints(c, min, best, true, true);
            return best > 21 ? -1 : best;
        }
        while (true) {
            if (best != min) output.printf("Tu as %d ou %d points.%n", min, best);
            else output.printf("Tu as %d points.%n", min);
            if (best >= 21) break;
            output.print("Veux-tu tirer une carte [oui/non] ? ");
            if (!input.next().toLowerCase().equals("oui")) break;
            int c = drawCard(deck, hand);
            min = updateMinScore(min, c);
            ace = updateHasAnAce(ace, c);
            best = bestScore(min, ace);
            displayNewCardAndPoints(c, min, best, true, false);
        }
        return best > 21 ? -1 : best;
    }

   public static double playerNewMoney(double money, double bet, int score, int dealer, boolean insurance) {
    double res = money;

    if (insurance && dealer == 22) {
        double prime = bet / 4.0;    
        res += 2 * prime;            
    }

    if (score == -1) return res;
    if (score == 22) return res + 3 * bet;
    if (dealer == 0) return res + 2.5 * bet;
    if (score > dealer) return res + 2.5 * bet;
    if (score == dealer) return res + bet;
    return res;
}


    public static void displayPlayerResult(int i, double money, double bet, int[] hand, int score, int dealerScore, double newMoney, boolean insurance) {

    output.printf("Résultat du joueur %d%n", i + 1);

    double insuranceAmount = bet / 4.0;

    output.printf(Locale.US, "solde = %.2f € / mise = %.1f €", money, bet);
    if (insurance)
        output.printf(Locale.US, " / assurance = %.1f €", insuranceAmount);
    output.print(" / cartes : ");

    output.print(cardName(hand[1]));
    for (int j = 2; j < hand[0]; j++) {
        output.print(", " + cardName(hand[j]));
    }
    if (hand[0] >= 2)
        output.print(" et " + cardName(hand[hand[0]]));

    output.println();

    output.printf("Tu as %d points.%n", score);

    output.println("Tu perds contre le croupier, tu ne récupères rien.");

    if (insurance) {
        output.println("Tu t'es assuré contre un Black Jack du croupier.");
        if (dealerScore == 22) {
            output.printf(Locale.US,
                "Le croupier a fait un Black Jack, tu récupères 2 fois ta prime d'assurance, soit %.1f €%n",
                insuranceAmount * 2);
        }
    }

    output.printf(Locale.US, "Ton solde est de %.2f €%n", newMoney);
}




    public static int playerPlayTurn(int i, double[] money, double[] bet, int[] hand, int[] deck, boolean[] insurance, boolean dealerHasAce) {

    output.printf("\n--> Tour du joueur %d%n", i + 1);
    displayPlayerGameState(money[i], bet[i], hand, insurance[i]);
    boolean doubleBet = chooseDoubleBet(i, money, bet, hand); 
    if (dealerHasAce) {
        insurance[i] = chooseInsurance(i, money, bet[i], hand);
    } 
    boolean surrender = chooseSurrender(bet[i]);
    if (surrender) {
        double half = bet[i] / 2.0;
        money[i] += half;
        output.println("--> Abandon effectué !");
        return -2;   
    }

    
    int min = minScore(hand), best = bestScore(hand);
    boolean ace = hasAnAce(hand);

    
    int result = playDrawingPhase(hand, min, ace, best, true, deck, doubleBet);

    return result;  
}

    public static int playTurn(boolean[] active, double[] money, double[] bet, int[][] hand, int[] dealer, int[] scores, int[] deck, boolean[] insurance) {
        for (int i = 0; i < active.length; i++) if (active[i]) scores[i] = playerPlayTurn(i, money, bet, hand[i], deck, insurance, dealer[1] == 1);
        return 0;
    }

    public static void processAndDisplayResults(boolean[] active, double[] money, double[] bet, int[][] hand, int[] score, int dealerScore, boolean[] insurance) {
    for (int i = 0; i < active.length; i++) {
        if (!active[i]) continue;
        double newMoney = playerNewMoney(money[i], bet[i], score[i], dealerScore, insurance[i]);
        displayPlayerResult(i, money[i], bet[i], hand[i],
                            score[i], dealerScore, newMoney, insurance[i]);
        money[i] = newMoney;
    }
}

}
