package pplsd_sequence;

import Metaheuristicas.Solucao;

import java.util.*;

public class VectorMethod {
    public  static int seed;
    public static Random rand;

    public static void setSeed(int seed) {
        VectorMethod.seed = seed;
        VectorMethod.rand = new Random(seed);
    }

    public static ArrayList<ArrayList<Double>> initMeanVector(int pop_size) {
        ArrayList<ArrayList<Double>> vectors = distributionNumber(pop_size);
        for (int i = 0; i < vectors.size(); i++) {
            for (int j = 0; j < vectors.get(i).size(); j++) {
                double value = vectors.get(i).get(j);
                vectors.get(i).set(j, (value - 1) / (pop_size - 1));
            }
        }

        return vectors;
    }

    public static ArrayList<ArrayList<Double>> distributionNumber(int N) {
        ArrayList<ArrayList<Double>> vectors = new ArrayList<>();
        for (int i = 0; i < N; i++) {
            ArrayList<Double> vector = new ArrayList<>();
            vector.add((double)(i + 1));
            vector.add((double)(N - i));
            vectors.add(vector);
        }
        return vectors;
    }

    public static void updateCurrentEvolutionalPopulationWithArchiveWithoutReset(ArrayList<Solucao> pop, ArrayList<ArrayList<Double>> weightVectors, ArrayList<Double> newFVs, Archive archive) {

        pop.clear();
        newFVs.clear();

        for (int i = 0; i < weightVectors.size(); i++) {
            Misc.weightVector = weightVectors.get(i);

            double minScalar = Double.MAX_VALUE;
            Solucao selectedSol = null;

            for (int j = 0; j < archive.getSolList().size(); j++) {
                Solucao individual = archive.getSolList().get(j);
                double scalar = Misc.scalarFuncP(individual.getFitness());

                if (scalar < minScalar) {
                    minScalar = scalar;
                    selectedSol = individual;
                }
            }

            Solucao newSol = new Solucao(selectedSol.getInstancia(), selectedSol.getConfig(), selectedSol.getSeed());
            newSol.clone(selectedSol);
            newSol.setScalarFunctionValue(minScalar);
            pop.add(newSol);
            newFVs.add(minScalar);
        }

    }

    public static void selectSubproblems(ArrayList<Integer> selectedSubproblemsID, ArrayList<Double> pi, ArrayList<Double> oldFVs, ArrayList<Double> newFVs, int gen, int selectInterval, int selectSubproblemsNum) {
        if (gen % selectInterval == 0) {
            int popSize = oldFVs.size();
            pi.clear();

            ArrayList<Double> deltaIs = new ArrayList<>();
            for (int i = 0; i < popSize; i++) {
                double deltaI = updateDeltaI(oldFVs.get(i), newFVs.get(i));
                deltaIs.add(deltaI);
            }

            for (int i = 0; i < popSize; i++) {
                double piI = updatePiI(deltaIs.get(i), 1);
                pi.add(piI);
            }

            selectedSubproblemsID.clear();

            ArrayList<Integer> candidates = new ArrayList<>();
            for (int i = 0; i < popSize; i++) {
                candidates.add(i);
            }

            while (selectedSubproblemsID.size() < selectSubproblemsNum) {
                ArrayList<Integer> candidatesCopy = new ArrayList<>(candidates);
                Collections.shuffle(candidatesCopy, rand);

                ArrayList<Integer> tournamentIDList = new ArrayList<>();
                ArrayList<Double> tournamentPiList = new ArrayList<>();
                for (int j=0; j<3; j++) {
                    tournamentIDList.add(candidatesCopy.get(j));
                    tournamentPiList.add(pi.get(candidatesCopy.get(j)));
                }

                int selectedID = tournamentIDList.get(argmax(tournamentPiList));

                if (!selectedSubproblemsID.contains(selectedID)) {
                    selectedSubproblemsID.add(selectedID);
                    candidates.remove(Integer.valueOf(selectedID));
                }
            }
        }
    }

    public static double updatePiI(double deltaI, double piI) {
        double base = 0.95;
        double threshold = 0.001;


        if (deltaI > threshold) {
            piI = 1;
        }
        else {
            piI = (base + (1-base) * deltaI / threshold) * piI;
        }
        return piI;
    }

    public static double updateDeltaI(double oldFV, double newFV) {
        double deltaI = (oldFV - newFV) / oldFV;
        return deltaI;
    }

    private static int argmax(ArrayList<Double> values) {
        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException("列表不能为空");
        }

        double maxValue = values.get(0);
        ArrayList<Integer> maxIndices = new ArrayList<>();
        maxIndices.add(0);

        for (int i = 1; i < values.size(); i++) {
            double currentValue = values.get(i);
            if (Math.abs(currentValue - maxValue) < 1e-10) {
                maxIndices.add(i);
            }
            else if (currentValue > maxValue && Math.abs(currentValue - maxValue) > 1e-10) {
                maxValue = currentValue;
                maxIndices.clear();
                maxIndices.add(i);
            }
        }

        int randomIndex = rand.nextInt(maxIndices.size());
        return maxIndices.get(randomIndex);
    }

}
