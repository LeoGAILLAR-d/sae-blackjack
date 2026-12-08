import java.util.Random;

public class IA {

    private int dealerCardMinValue;

    private static double[][] gainExpectedIfStands = new double[22][10];
    private static double[][][] gainExpectedIfDraws = new double[21][2][10];

    private static final Random RNG = new Random();

    public IA(int aCardMinValue) {
        this.dealerCardMinValue = aCardMinValue - 1;
    }

    public static boolean checkSameProba(double[][] m1, double[][] m2, double epsilon) {
        for (int i = 0; i < m1.length; i++) {
            for (int j = 0; j < m1[i].length; j++) {
                if (Math.abs(m1[i][j] - m2[i][j]) > epsilon) {
                    return false;
                }
            }
        }
        return true;
    }

    private static int drawMinValue() {
        int rank = 1 + RNG.nextInt(13);
        if (rank == 1) return 1;
        if (rank >= 10) return 10;
        return rank;
    }

    public static int simulation(int i) {
        int minScore = i + 1;
        boolean hasAce = (minScore == 1);
        int nbCards = 1;

        while (true) {
            int bestScore = minScore;
            if (hasAce && minScore <= 11) bestScore += 10;

            if (bestScore >= 17) {
                if (bestScore > 21) return 0;
                if (bestScore == 21 && nbCards == 2) return 6;
                return bestScore - 16;
            }

            int v = drawMinValue();
            minScore += v;
            nbCards++;
            if (v == 1) hasAce = true;

            if (minScore > 21) return 0;
        }
    }

    public static double[] computeLineDealerSP(int i, int nbSimul) {
        double[] line = new double[7];
        for (int k = 0; k < nbSimul; k++) {
            line[simulation(i)]++;
        }
        for (int y = 0; y < 7; y++) line[y] /= nbSimul;
        return line;
    }

    public static double[][] computeDealerScoreProba(int nbSimul) {
        double[][] m = new double[10][7];
        for (int i = 0; i < 10; i++) m[i] = computeLineDealerSP(i, nbSimul);
        return m;
    }

    public static double gain(int bestScore, int y) {
        if (bestScore == 0) return -1;
        if (y == 0) return 1;
        int dealerScore = 16 + y;
        if (bestScore > dealerScore) return 1;
        if (bestScore == dealerScore) return 0;
        return -1;
    }

    public static void computeGainExpectedIfStands() {
        double[][] dealerSP = computeDealerScoreProba(100_000);

        for (int bestScore = 0; bestScore <= 21; bestScore++) {
            for (int d = 0; d < 10; d++) {
                double sum = 0;
                for (int y = 0; y < 7; y++) {
                    sum += gain(bestScore, y) * dealerSP[d][y];
                }
                gainExpectedIfStands[bestScore][d] = sum;
            }
        }
    }

    public static int theBestScore(int minScore, int hasAnAce, int rank) {
        int value;
        if (rank == 1) value = 1;
        else if (rank >= 10) value = 10;
        else value = rank;

        int newMinScore = minScore + value;
        if (newMinScore > 21) return 0;

        boolean newHasAce = (hasAnAce == 1) || (value == 1);
        if (newHasAce && newMinScore <= 11) return newMinScore + 10;
        return newMinScore;
    }

    public static void computeGainExpectedIfDraws() {
        computeGainExpectedIfStands();

        for (int minScore = 1; minScore <= 20; minScore++) {
            for (int ace = 0; ace <= 1; ace++) {
                for (int d = 0; d < 10; d++) {
                    double sum = 0;
                    for (int rank = 1; rank <= 13; rank++) {
                        sum += gainExpectedIfStands[theBestScore(minScore, ace, rank)][d];
                    }
                    gainExpectedIfDraws[minScore][ace][d] = sum / 13.0;
                }
            }
        }
    }

    public static void computeIAarrays() {
        computeGainExpectedIfDraws();
    }

    public boolean chooseToDraw(int minScore, boolean hasAnAce, int bestScore) {
        int ace = hasAnAce ? 1 : 0;
        return gainExpectedIfDraws[minScore][ace][dealerCardMinValue]
                >= gainExpectedIfStands[bestScore][dealerCardMinValue];
    }

    public boolean chooseDoubleBet(int minScore, boolean hasAnAce, int bestScore) {
        int ace = hasAnAce ? 1 : 0;
        return gainExpectedIfDraws[minScore][ace][dealerCardMinValue] > 0.5;
    }

    public boolean chooseToSurrender(int minScore, boolean hasAnAce, int bestScore) {
        return gainExpectedIfStands[bestScore][dealerCardMinValue] < -0.5;
    }


    // On refuse l'assurance car c'est un pari à espérance de gain négative.
    // Le casino paie 2:1 alors que la probabilité que le croupier ait 
    // un Blackjack (carte cachée = 10, V, D, R) est de 4/13 (environ 30,8%),
    // ce qui est inférieur au seuil de rentabilité de 33,3%.
    // Espérance négative (-7,7% par euro misé) : 2 * (4/13) - 1 = -5/13, car P(BJ_croupier) = 4/13 < 1/3.
    // E =-0,096

    public boolean chooseInsurance() {
        return false;
    }
}
