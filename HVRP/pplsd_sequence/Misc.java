package pplsd_sequence;

import java.util.*;


public class Misc {

    public static List<Double> idealPoint;
    public static List<Double> weightVector;
    public static String scalarFuncType;
    public static List<Double> nadirPoint;

    // Calculate Chebyshev scalarization
    public static double scalarFuncChebyshev(List<Double> fitness) {
        int m = Misc.weightVector.size();
        double maxWeiFitness = -Double.MAX_VALUE;
        double theWeiFitness;

        double WeiSum = 0;
        for (int mi = 0; mi < m; ++mi) {
            if (Misc.weightVector.get(mi) != 0) {
                WeiSum += 1.0 / Misc.weightVector.get(mi);
            }
        }

        for (int mi = 0; mi < m; ++mi) {
            if (Misc.weightVector.get(mi) != 0) {
                theWeiFitness = 1.0 / Misc.weightVector.get(mi) / WeiSum * (fitness.get(mi) - idealPoint.get(mi));
                if (theWeiFitness > maxWeiFitness) {
                    maxWeiFitness = theWeiFitness;
                }
            }
        }
        return maxWeiFitness;
    }

    // Calculate WS scalarization
    public static double scalarFuncWeightedSum(List<Double> fitness) {
        int m = Misc.weightVector.size();
        double theWeiFitness;
        double scalarValue = 0;

        double WeiSum = 0;
        for (int mi = 0; mi < m; ++mi) {
            if (Misc.weightVector.get(mi) != 0) {
                WeiSum += 1.0 / Misc.weightVector.get(mi);
            }
        }

        for (int mi = 0; mi < m; ++mi) {
            if (Misc.weightVector.get(mi) != 0) {
                theWeiFitness = 1.0 / Misc.weightVector.get(mi) / WeiSum * (fitness.get(mi) - idealPoint.get(mi));
                scalarValue+=theWeiFitness;
            }
        }
        return scalarValue;
    }

    public static double scalarFuncP(List<Double> fitness) {
        double scalarValue = 0;
        if (Misc.scalarFuncType.equals("ws")){
            scalarValue = scalarFuncWeightedSum(fitness);
        } else if (Misc.scalarFuncType.equals("tch")) {
            scalarValue = scalarFuncChebyshev(fitness);
        }
        return scalarValue;
    }
}
