package CriterioAceitacao;

import Metaheuristicas.Config;
import Metaheuristicas.Solucao;
import pplsd_sequence.Archive;

public class CALimiar extends CA
{
	public CALimiar(Config config)
	{
		super(config);
	}
	
	public boolean aceitaSolucao(Solucao solucao, double distanciaBLEdge, Archive archive)
	{
		update(solucao.getScalarFunctionValue());

		limiarF=(int)(teto+(eta*(mFBL.getMediaDinam()-teto)));
		if(solucao.getScalarFunctionValue()<=limiarF)
		{
			qtnPassouReal++;
			return true;
		} else if (!archive.judgeBeDomd(solucao)) {
			qtnPassouReal++;
			return true;
		} else {
			return false;
		}
	}
	
	@Override
	public double getEta() {
		return eta;
	}

	@Override
	public double getLimiarF() {
		return limiarF;
	}
	
	public void setEta(double eta) {
		this.eta = eta;
	}
	
	public void setFluxoIdeal(double fluxoIdeal) {}
}
