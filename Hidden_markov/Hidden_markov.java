
import java.util.ArrayList;
import java.util.List;

public class Hidden_markov {

    public static class DecodedPath {

        List<String> stateSequence;
        double[][] probabilityGrid;

        public DecodedPath(List<String> stateSequence,
                           double[][] probabilityGrid) {

            this.stateSequence = stateSequence;
            this.probabilityGrid = probabilityGrid;
        }
    }

    public static DecodedPath decodeSequence(
            int[] observationStream,
            String[] stateSpace,
            double[] initialDistribution,
            double[][] transitionTable,
            double[][] emissionTable) {

        int totalStates = stateSpace.length;
        int totalObservations = observationStream.length;

        double[][] probabilityGrid =
                new double[totalStates][totalObservations];

        int[][] backPointer =
                new int[totalStates][totalObservations];

        int firstObservation = observationStream[0];

        for (int state = 0; state < totalStates; state++) {

            probabilityGrid[state][0] =
                    initialDistribution[state]
                    * emissionTable[state][firstObservation];
        }

        for (int time = 1; time < totalObservations; time++) {

            int currentObservation = observationStream[time];

            for (int currentState = 0;
                 currentState < totalStates;
                 currentState++) {

                double highestProbability = -1.0;
                int previousBestState = 0;

                for (int previousState = 0;
                     previousState < totalStates;
                     previousState++) {

                    double candidateProbability =
                            probabilityGrid[previousState][time - 1]
                            * transitionTable[previousState][currentState]
                            * emissionTable[currentState][currentObservation];

                    if (candidateProbability > highestProbability) {

                        highestProbability = candidateProbability;
                        previousBestState = previousState;
                    }
                }

                probabilityGrid[currentState][time]
                        = highestProbability;

                backPointer[currentState][time]
                        = previousBestState;
            }
        }

        int[] recoveredPath = new int[totalObservations];

        double bestTerminalProbability = -1.0;
        int bestTerminalState = 0;

        for (int state = 0; state < totalStates; state++) {

            if (probabilityGrid[state][totalObservations - 1]
                    > bestTerminalProbability) {

                bestTerminalProbability =
                        probabilityGrid[state][totalObservations - 1];

                bestTerminalState = state;
            }
        }

        recoveredPath[totalObservations - 1]
                = bestTerminalState;

        for (int time = totalObservations - 2;
             time >= 0;
             time--) {

            recoveredPath[time]
                    = backPointer[
                            recoveredPath[time + 1]
                      ][time + 1];
        }

        List<String> decodedStates = new ArrayList<>();

        for (int stateIndex : recoveredPath) {
            decodedStates.add(stateSpace[stateIndex]);
        }

        return new DecodedPath(
                decodedStates,
                probabilityGrid);
    }

    public static void displayProbabilityTable(
            double[][] probabilityGrid,
            String[] stateSpace,
            int[] observationStream,
            String[] observationLabels) {

        System.out.println(
                "\nProbability Evolution Across Observation Timeline");

        System.out.print(
                String.format("%-18s", "Hidden State"));

        for (int step = 0;
             step < observationStream.length;
             step++) {

            System.out.print(
                    String.format(
                            " | S%d (%s)",
                            step,
                            observationLabels[
                                    observationStream[step]]));
        }

        System.out.println();
        System.out.println("-".repeat(90));

        for (int state = 0;
             state < stateSpace.length;
             state++) {

            System.out.print(
                    String.format(
                            "%-18s",
                            stateSpace[state]));

            for (int step = 0;
                 step < observationStream.length;
                 step++) {

                System.out.print(
                        String.format(
                                " | %.5f",
                                probabilityGrid[state][step]));
            }

            System.out.println();
        }
    }

    public static void main(String[] args) {

        String[] stateSpace = {
                "Healthy",
                "Under Attack"
        };

        String[] eventTypes = {
                "Low Traffic",
                "High Traffic",
                "Failed Login"
        };

        double[] initialDistribution = {
                0.90,
                0.10
        };

        double[][] transitionTable = {
                {0.85, 0.15},
                {0.30, 0.70}
        };

        double[][] emissionTable = {
                {0.70, 0.25, 0.05},
                {0.05, 0.45, 0.50}
        };

        int[] observationStream = {
                1, 2, 2, 0
        };

        DecodedPath analysisResult =
                decodeSequence(
                        observationStream,
                        stateSpace,
                        initialDistribution,
                        transitionTable,
                        emissionTable);

        System.out.println(
                "Hidden Markov Model Analysis");
        System.out.println(
                "Network Condition Assessment Report\n");

        System.out.println("-".repeat(70));

        System.out.printf(
                "%-10s | %-18s | %-20s\n",
                "Step",
                "Observed Event",
                "Predicted State");

        System.out.println("-".repeat(70));

        for (int step = 0;
             step < observationStream.length;
             step++) {

            System.out.printf(
                    "%-10s | %-18s | %-20s\n",
                    "S" + step,
                    eventTypes[observationStream[step]],
                    analysisResult.stateSequence.get(step));
        }

        System.out.println("-".repeat(70));

        displayProbabilityTable(
                analysisResult.probabilityGrid,
                stateSpace,
                observationStream,
                eventTypes);
    }
}

