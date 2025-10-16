package pplsd_sequence;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

import Metaheuristicas.No;
import Metaheuristicas.Rota;
import Metaheuristicas.Solucao;

public class Archive {
    private List<Solucao> solList;
    private int unexploredSolNum;
    private int inBoundSolNum;
    private double bestScalarFuncValue;
    private boolean finishFlag;

    public Archive() {
        solList = new ArrayList<>();
        unexploredSolNum = 0;
        inBoundSolNum = 0;
        bestScalarFuncValue = Double.NEGATIVE_INFINITY;
        finishFlag = false;
    }

    public Archive clone() {
        Archive clonedArchive=new Archive();

        clonedArchive.unexploredSolNum=this.unexploredSolNum;
        clonedArchive.inBoundSolNum=this.inBoundSolNum;
        clonedArchive.bestScalarFuncValue=this.bestScalarFuncValue;
        clonedArchive.finishFlag=this.finishFlag;

        clonedArchive.solList.addAll(this.solList);

        return clonedArchive;
    }

    public void addToArchive(Solucao theSol) {
        solList.add(theSol);
    }

    public void deleteFromArchive(int index) {
        solList.remove(index);
    }


    public boolean judgeRepeatition(Solucao theSol) {
        if (solList.isEmpty()) {
            return false;
        }

        for (Solucao sol : solList) {
            if (sol.judgeSameSol(theSol)) {
                return true;
            }
        }
        return false;
    }

    public boolean judgeBeDomd(Solucao theSol) {
        if (solList.isEmpty()) {
            return false;
        }

        for (Solucao sol : solList) {
            if (sol.judgeDominate(theSol)) {
                return true;
            }
        }
        return false;
    }

    public void updateArchive(Solucao theSol) {

        List<Integer> toBeDelete = new ArrayList<>();
        boolean bestChangeFlag = false;

        ListIterator<Solucao> it = solList.listIterator();
        int index = 0;
        while (it.hasNext()) {
            Solucao sol = it.next();

            if (theSol.judgeDominate(sol)) {
                toBeDelete.add(index);
            }
            index++;
        }

        for (int i = toBeDelete.size() - 1; i >= 0; i--) {
            int deleteIndex = toBeDelete.get(i);
            Solucao sol = solList.get(deleteIndex);
            if (sol.isInBoundFlag()) {
                inBoundSolNum--;
            }
            if (sol.getScalarFunctionValue() == bestScalarFuncValue) {
                bestChangeFlag = true;
            }
            deleteFromArchive(deleteIndex);
        }

        if (bestChangeFlag) {
            getBestScalarFuncValue();
        }

        addToArchive(theSol);
        if (theSol.isInBoundFlag()) {
            inBoundSolNum++;
        }
        if (theSol.getScalarFunctionValue() > bestScalarFuncValue) {
            bestScalarFuncValue = theSol.getScalarFunctionValue();
        }
    }

    public int countUnexploredSolNum() {
        unexploredSolNum = 0;
        for (Solucao sol : solList) {
            if (!sol.isExplored()) {
                unexploredSolNum++;
            }
        }
        return unexploredSolNum;
    }

    public int countInBoundSolNum() {
        inBoundSolNum = 0;
        for (Solucao sol : solList) {
            if (sol.isInBoundFlag()) {
                inBoundSolNum++;
            }
        }
        return inBoundSolNum;
    }

    public double getBestScalarFuncValue() {
        bestScalarFuncValue = Double.NEGATIVE_INFINITY;
        for (Solucao sol : solList) {
            if (sol.getScalarFunctionValue() > bestScalarFuncValue) {
                bestScalarFuncValue = sol.getScalarFunctionValue();
            }
        }
        return bestScalarFuncValue;
    }

    public boolean printToFile_OnlyObj(String instanceName, String filename, double time) {
        try (PrintWriter resultSolFile = new PrintWriter(filename)) {

            if (!solList.isEmpty()) {
                for (Solucao sol : solList) {

                    resultSolFile.print(sol.f + " ");
                    resultSolFile.print(sol.f2 + " ");
                    resultSolFile.println();
                }
            }
        } catch (IOException e) {
            System.err.println("ERROR: Cannot write to file " + filename);
            e.printStackTrace();
            return false;
        }
        return true;
    }

    public List<Solucao> getSolList() {
        return solList;
    }

    public int getInBoundSolNum() {
        return inBoundSolNum;
    }

    public void setInBoundSolNum(int inBoundSolNum) {
        this.inBoundSolNum = inBoundSolNum;
    }

    public int getUnexploredSolNum() {
        return unexploredSolNum;
    }

    public void setFinishFlag(boolean finishFlag) {
        this.finishFlag = finishFlag;
    }

    public boolean isFinishFlag() {
        return finishFlag;
    }
}
