package AjusteOmega;

import Metaheuristicas.Config;
import Metaheuristicas.Media;

public class AODistObj implements AjusteOmega
{
	double omega,omegaMin,omegaMax;
	Media distBLMedia;
	int iterador=0;
	double distObtida;
	Media omegaMedio;
	double omegaReal;
	int numIterUpdate;
	double distIdeal;
	
	public AODistObj(Config config, int size)
	{
		this.omega = config.getOriginalDBeta();
		this.numIterUpdate = config.getPDgamma();
		this.omegaMin=1;
		this.omegaMax=size-2; // n
		this.omegaMedio=new Media(config.getPDgamma());
		this.distBLMedia=new Media(config.getPDgamma());

		this.distIdeal=config.getDBeta(); // d_beta
	}
	
	public void ajusteOmega(double distBL)
	{
		distObtida=distBLMedia.getMediaDinam(); // d_current

		omega=omega/log(distObtida,3)*log(distIdeal,3);

		omega=Math.min(omegaMax, Math.max(omega, omegaMin));
		
		omegaMedio.setValor(omega);
		
		iterador=0;
	}
	
	public void setDistancia(double distBL)
	{
		iterador++;

		distBLMedia.setValor(distBL);

		if(iterador%numIterUpdate==0) {
			ajusteOmega(distBL);
		}
	}
	
	public double getOmegaReal() 
	{
		omegaReal=omega;
		omegaReal=Math.min(omegaMax, Math.max(omegaReal, omegaMin));
		return omegaReal;
	}

	public static double log(double value, double base) {
		return Math.log(value) / Math.log(base);
	}

}
