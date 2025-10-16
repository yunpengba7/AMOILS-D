package pplsd_sequence;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;
import java.io.File;

import Dados.Instancia;
import Metaheuristicas.LeituraParametros;
import Metaheuristicas.Solucao;

import static pplsd_sequence.VectorMethod.*;
import static pplsd_sequence.VectorMethod.updateCurrentEvolutionalPopulationWithArchiveWithoutReset;

public class Main {

    public static void main(String[] args) {
        // args:
        // [0] -file Instances, not used in this code
        // [1] -rounded false
        // [2] -best (single-objective), not used in this code
        // [3] -variant HVRPFD
        // [4] -limit 100
        // [5] -stoppingCriterion Time

        args = new String[14];
        args[0] = "-file";

        args[2] = "-rounded";
        args[3] = "false";

        args[4] = "-best";
        args[5] = "0";

        // Bound
        args[8] = "-limit";
        args[9] = "20";

        args[10] = "-stoppingCriterion";
        args[11] = "Iteration";

        args[12] = "-config";
        args[13] = "Config.txt";

        // Variant: HVRPFD, HVRPD, FSMFD, FSMD, FSMF
        args[6] = "-variant";
        args[7] = "HVRPFD";

        // Instance
//        String[] fileNames = {"Taillard_13.txt", "Taillard_14.txt", "Taillard_15.txt", "Taillard_16.txt"};
        String[] fileNames = {"Taillard_13.txt", "Taillard_14.txt"};
//        String[] fileNames = {"Taillard_17.txt", "Taillard_18.txt", "Taillard_19.txt", "Taillard_20.txt"};
//        String[] fileNames = {"N1.txt", "N3.txt", "N4.txt", "N5.txt"};
//        String[] fileNames = {"N2.txt"};
//        String[] fileNames = {"Li_H1.txt", "Li_H2.txt", "Li_H3.txt"};
//        String[] fileNames = {"Li_H4.txt"};
//        String[] fileNames = {"Li_H5.txt"};

        // Rounds
        int numRounds = 30;

        // Number of weight vectors / processes
        int vectorNum = 10;

        String scalarFuncType = "ws";

        // Evaluation: please refer to the paper for the setting of evaluation budget for specific instances of different problem variants
        int iniNum = 15;
        int power = 6;
        int evaTotal = (int) (iniNum * Math.pow(10,power));
        int evaBoundFor1D = evaTotal;


        int selectInterval = 20;
        int selectSubproblemsNum = 3;

        double[][] timeRecords = new double[fileNames.length][numRounds];

        for (int fileCount = 0; fileCount < fileNames.length; fileCount++) {
            args[1] = "Instances/" + fileNames[fileCount];

            for (int round = 0; round < numRounds; round++) {

                AILS_1D.evaTimes = 0;
                Misc.scalarFuncType = "ws";

                LeituraParametros leitor = new LeituraParametros();
                leitor.lerParametros(args);

                Instancia instancia = new Instancia(leitor.getFile(), leitor.getConfig(), leitor.isRounded(), leitor.getVariant());

                double maxRuntime = leitor.getTimeLimit();

                ArrayList<ArrayList<Double>> vectors = initMeanVector(vectorNum);

                double runtimePerProcs = maxRuntime;

                Archive finalResult = new Archive();

                String roundFolderName = "Round_" + round;
                String fileName = args[1].substring(10, args[1].length() - 4);
                String roundFolderPath = "Results/" + "/" + scalarFuncType+"-"+args[7] + "/" + fileName + "_" + iniNum + "E+" + power + "/" + roundFolderName;

                File roundFolder = new File(roundFolderPath);
                if (!roundFolder.exists()) {
                    roundFolder.mkdirs();
                }

                long startTime=System.currentTimeMillis();

                Misc.idealPoint = new ArrayList<>();
                Misc.idealPoint.add(0.0);
                Misc.idealPoint.add(0.0);

                Misc.nadirPoint = new ArrayList<>();
                Misc.nadirPoint.add(1.0);
                Misc.nadirPoint.add(1.0);

                // Step 1: Initialization
                Random random = new Random(round);
                int seed = random.nextInt();

                VectorMethod.setSeed(seed);

                Solucao inisolucao = Solucao.constructRandomSolucao(instancia, leitor, instancia.getNumRotasMin(), seed);
                inisolucao.findF2AndCalculateFitness();

                Archive iniArchive = new Archive();
                iniArchive.updateArchive(inisolucao);

                finalResult.updateArchive(inisolucao);

                ArrayList<Double> oldFVs;
                ArrayList<Double> newFVs = new ArrayList<>();
                ArrayList<AILS_1D> pplsdList = new ArrayList<>();

                for (int i = 0; i < vectorNum; i++) {
                    AILS_1D pplsd = new AILS_1D(instancia, leitor.getConfig(), leitor.getBest(), runtimePerProcs, evaBoundFor1D, seed);
                    pplsdList.add(pplsd);
                }

                ArrayList<Solucao> currentPop = new ArrayList<>();
                for (int i = 0; i < vectorNum; i++) {
                    Solucao sol = new Solucao(instancia, leitor.getConfig(), seed);
                    sol.clone(inisolucao);
                    Misc.weightVector = vectors.get(i);
                    sol.setScalarFunctionValue(Misc.scalarFuncP(sol.getFitness()));
                    currentPop.add(sol);
                    newFVs.add(sol.scalarFunctionValue);
                }

                oldFVs = new ArrayList<>(newFVs);

                ArrayList<Double> pi = new ArrayList<>();
                ArrayList<Integer> selectedSubproblemsID = new ArrayList<>();

                int iter = 0;

                for (int procsId = 0; procsId < vectorNum; procsId++) {
                    pi.add(1.0);
                    selectedSubproblemsID.add(procsId);
                }


                while (AILS_1D.evaTimes <= evaTotal) {
                    // Step 2: Allocation of Computing Resources

                    selectSubproblems(selectedSubproblemsID, pi, oldFVs, newFVs, iter, selectInterval, selectSubproblemsNum);

                    oldFVs = new ArrayList<>(newFVs);

                    // Step 3: Evolution
                    System.out.println();
                    System.out.println("Iter: " + iter);

                    for (int procsId = 0; procsId < selectedSubproblemsID.size(); procsId++) {
                        System.out.println();
                        System.out.println("Now processing process " + procsId + " / " + selectedSubproblemsID.size() + " in round " + round + " / " + numRounds);

                        int chosenIndex = selectedSubproblemsID.get(procsId);

                        List<Double> currentVector = vectors.get(chosenIndex);
                        System.out.println("Current vector: " + currentVector);

                        Solucao currentSol = currentPop.get(chosenIndex);

                        AILS_1D igas=pplsdList.get(chosenIndex);
                        igas.procurar(currentSol, currentVector, scalarFuncType, finalResult);

                        Archive archiveFor1D = igas.thisDirectionArchive;

                        currentPop.set(chosenIndex, igas.melhorSolucao);
                        newFVs.set(chosenIndex, igas.melhorSolucao.scalarFunctionValue);

                        for (Solucao itSol : archiveFor1D.getSolList()) {
                            if (!finalResult.judgeBeDomd(itSol)) {
                                finalResult.updateArchive(itSol);
                            }
                        }

                        if (AILS_1D.evaTimes > evaTotal) {
                            break;
                        }
                    }

                    iter += Integer.parseInt(args[9]);

                    // Step 4: Adaptive Weight Adjustment
                    if (AILS_1D.evaTimes > evaTotal) {
                        break;
                    }
                    updateCurrentEvolutionalPopulationWithArchiveWithoutReset(currentPop, vectors, newFVs, finalResult);
                }

                double roundTimeInterval = (double)(System.currentTimeMillis()-startTime)/1000;
                timeRecords[fileCount][round] = roundTimeInterval;

                String finalResultFilename = roundFolderPath + "/" + "result_final.txt";
                finalResult.printToFile_OnlyObj(fileName, finalResultFilename, roundTimeInterval);


                System.out.println("Round " + round + " finished, final archive size = " + finalResult.getSolList().size() + ", output file :  result_final.txt");
                System.out.println();

            }
        }
        calculateAverageRuntimeAndPrintToFile(fileNames, timeRecords);
    }
    private static void calculateAverageRuntimeAndPrintToFile(String[] fileNames, double[][] timeRecords) {
        String printFileName = "Results/" + "Average Time.txt";
        try (PrintWriter resultSolFile = new PrintWriter(printFileName)) {
            for (int i=0; i<fileNames.length; i++){
                double sum = 0;
                for (double num : timeRecords[i]) {
                    sum += num;
                }
                double average = sum / timeRecords[i].length;
                resultSolFile.println(fileNames[i].substring(0, fileNames[i].length()-4) + ": " + average);
            }
        } catch (IOException e) {
            System.err.println("ERROR: Cannot write to file records Average Time");
            e.printStackTrace();
        }
    }

}

