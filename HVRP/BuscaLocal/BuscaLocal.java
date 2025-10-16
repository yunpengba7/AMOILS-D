package BuscaLocal;

import java.util.*;

import Avaliadores.AvaliadorCusto;
import Avaliadores.AvaliadorFac;
import Avaliadores.ExecutaMovimento;
import BuscaLocalIntra.BuscaLocalIntra;
import Dados.Instancia;
import Metaheuristicas.*;
import pplsd_sequence.Misc;

public class BuscaLocal
{
	private Rota rotas[];
	private  NoPosMel melhoras[];
	private  NoPosMel matrixMelhoras[][];
	private NoPosMel noMelhora;
	private NoPosMel tempNoMelhora;
	private int topMelhores=0;
	private int NumRotas;

	int iterador;
	double f=0;

	//	MO
	public double f2=0;
	public int f2_idx=0;
	public List<Double> fitness;
	public List<Double> obj;

	List<Double> routeCostList;
	double scalarFunctionValue;


	double tempF2=0;
	List<Double> tempFitness;
	List<Double> tempObj;
	
	double custo;
	No auxRotaI,auxRotaJ;
	No testAuxRotaI,testAuxRotaJ;
	boolean trocou=false,trocouGloboal=true;
	double antF;
	Rota rotaA,rotaB;
	int pos;
	AvaliadorCusto avaliadorCusto;
	AvaliadorFac avaliadorFac;
	ExecutaMovimento executaMovimento;
	No solucao[];
	int limiteAdj;
	BuscaLocalIntra buscaLocalIntra;
	double epsilon;

	List<Double> copiedList;

	double[] deltaRotaCosts;
	double deltaCostRotaI, deltaCostRotaJ;
	tempF2AndTempF2Idx infoF2;
	double tempScalar;
	double deltaScalar;
	Instancia instancia_input;

	public BuscaLocal(Instancia instancia,Config config, BuscaLocalIntra buscaLocalIntra)
	{
		this.avaliadorCusto=new AvaliadorCusto(instancia);
		this.avaliadorFac=new AvaliadorFac();
		this.executaMovimento=new ExecutaMovimento(instancia);
		this.rotas=new Rota[instancia.getNumRotasMax()];
		this.melhoras=new NoPosMel[instancia.getNumRotasMax()*(instancia.getNumRotasMax()-1)/2];
		this.matrixMelhoras=new NoPosMel[instancia.getNumRotasMax()][instancia.getNumRotasMax()];
		
		for (int i = 0; i < matrixMelhoras.length; i++)
		{
			for (int j = i+1; j < matrixMelhoras.length; j++) 
			{
				matrixMelhoras[i][j]=new NoPosMel(avaliadorCusto);
				matrixMelhoras[j][i]=matrixMelhoras[i][j];
			}
		}
		
		this.limiteAdj=Math.min(config.getVarphi(), instancia.getSize()-1);
		this.buscaLocalIntra=buscaLocalIntra;
		this.epsilon=config.getEpsilon();


		this.instancia_input=instancia;
		this.routeCostList=new ArrayList<>();

		tempObj = new ArrayList<>();
		tempFitness = new ArrayList<>();

		obj = new ArrayList<>();
		fitness = new ArrayList<>();
	}

	public BuscaLocal(Instancia instancia,Config config, BuscaLocalIntra buscaLocalIntra, List<Double> nadirPoint, List<Double> idealPoint)
	{
		this.avaliadorCusto=new AvaliadorCusto(instancia);
		this.avaliadorFac=new AvaliadorFac();
		this.executaMovimento=new ExecutaMovimento(instancia);
		this.rotas=new Rota[instancia.getNumRotasMax()];
		this.melhoras=new NoPosMel[instancia.getNumRotasMax()*(instancia.getNumRotasMax()-1)/2];
		this.matrixMelhoras=new NoPosMel[instancia.getNumRotasMax()][instancia.getNumRotasMax()];

		for (int i = 0; i < matrixMelhoras.length; i++)
		{
			for (int j = i+1; j < matrixMelhoras.length; j++)
			{
				matrixMelhoras[i][j]=new NoPosMel(avaliadorCusto);
				matrixMelhoras[j][i]=matrixMelhoras[i][j];
			}
		}

		this.limiteAdj=Math.min(config.getVarphi(), instancia.getSize()-1);
		this.buscaLocalIntra=buscaLocalIntra;
		this.epsilon=config.getEpsilon();


		this.noMelhora = new NoPosMel(avaliadorCusto);
		this.tempNoMelhora = new NoPosMel(avaliadorCusto);

		this.routeCostList=new ArrayList<>();
		this.tempObj=new ArrayList<>();
		this.tempFitness=new ArrayList<>();
	}
	
	private void setSolucao(Solucao solucao) 
	{
		this.NumRotas=solucao.NumRotas;
		this.solucao=solucao.getSolucao();
		this.f=solucao.f;
		for (int i = 0; i < rotas.length; i++) 
			this.rotas[i]=solucao.rotas[i];
	}

	private void setSolucaoScalar(Solucao solucao)
	{
		this.NumRotas=solucao.NumRotas;
		this.solucao=solucao.getSolucao();
		this.f=solucao.f;
		for (int i = 0; i < rotas.length; i++)
			this.rotas[i]=solucao.rotas[i];

		this.f2=solucao.f2;
		this.f2_idx=solucao.f2_idx;
		this.scalarFunctionValue=solucao.getScalarFunctionValue();



		this.routeCostList=new ArrayList();

		for (int i = 0; i < NumRotas; i++) {
			this.routeCostList.add(rotas[i].fRota);
		}


		tempObj.clear();
		tempFitness.clear();
	}

	private void passaResultado(Solucao solucao) 
	{
		solucao.NumRotas=this.NumRotas;
		solucao.f=this.f;
		for (int i = 0; i < rotas.length; i++) 
			solucao.rotas[i]=this.rotas[i];
	}

	private void passaResultadoScalar(Solucao solucao)
	{
		solucao.NumRotas=this.NumRotas;
		solucao.f=this.f;
		for (int i = 0; i < rotas.length; i++)
			solucao.rotas[i]=this.rotas[i];

		solucao.f2=this.f2;
		solucao.f2_idx=this.f2_idx;


		solucao.setScalarFunctionValue(this.scalarFunctionValue);

		solucao.findF2AndCalculateFitness();

	}

	public void imprimirSolucao()
	{
		for (int i = 0; i < NumRotas; i++) 
		{
			System.out.println(rotas[i].toString());
		}
	}
	
	public void buscaLocal(Solucao solucao,boolean removerRotasVazias)
	{
		setSolucao(solucao);

		trocouGloboal=true;
		iterador=0;
		
		topMelhores=0;
		trocouGloboal=false;
		iterador++;
			
		for (int i = 0; i < NumRotas; i++) 
			rotas[i].setDemandaAcumulada();
		
		for (int i = 0; i < NumRotas; i++) 
		{
			if(rotas[i].numElements>1&&rotas[i].alterada)
				varrerRotas(rotas[i]);
		}
		
		if(topMelhores>0)
			executa();
		
		passaResultado(solucao);
		if(removerRotasVazias)
			solucao.removeRotasVazias();
	}

	public void buscaLocalOnlyIntra(Solucao solucao,boolean removerRotasVazias)
	{
		setSolucao(solucao);

		for (int i = 0; i < NumRotas; i++) {
			rotas[i].setDemandaAcumulada();
			BuscaLocalIntra(rotas[i]);
			rotas[i].setDemandaAcumulada();
		}

		passaResultado(solucao);
		if(removerRotasVazias)
			solucao.removeRotasVazias();
	}

	public void buscaLocal_scalar(Solucao solucao,boolean removerRotasVazias)
	{
		setSolucaoScalar(solucao);

		iterador=0;

		topMelhores=0;
		trocouGloboal=false;
		iterador++;

		for (int i = 0; i < NumRotas; i++)
			rotas[i].setDemandaAcumulada();

		for (int i = 0; i < NumRotas; i++)
		{
			if(rotas[i].numElements>1&&rotas[i].alterada)
				varrerRotasScalar(rotas[i]);
		}

		if(topMelhores>0)
			executa_scalar();

		passaResultadoScalar(solucao);
		if(removerRotasVazias)
			solucao.removeRotasVaziasMO();
	}

	//-----------------------------------Factibilizando com o Best Improviment-------------------------------------------
	
	private void executa() 
	{
		while(topMelhores>0)
		{
			pos= 0;

			Arrays.sort(melhoras,0,topMelhores);
			rotaA=melhoras[pos].rotaA;
			rotaB=melhoras[pos].rotaB;
			
			f+=executaMovimento.aplicar(melhoras[pos]);
			
			BuscaLocalIntra(rotaA);
			BuscaLocalIntra(rotaB);
			
			rotaA.setDemandaAcumulada();
			rotaB.setDemandaAcumulada();
			
			int contAtivos=0;
			for (int k = 0; k < topMelhores; k++) 
			{
				if(melhoras[k].rotaA==rotaA||melhoras[k].rotaB==rotaA||melhoras[k].rotaA==rotaB||melhoras[k].rotaB==rotaB)
				{
					melhoras[k].limpar();
					contAtivos++;
				}
			}
	
			Arrays.sort(melhoras,0,topMelhores);
			topMelhores-=contAtivos;
			
			varrerRotas(rotaA);
			varrerRotas(rotaB);
			
		}
	}

	private void executa_scalar()
	{
		while(topMelhores>0)
		{
			pos= 0;

			Arrays.sort(melhoras,0,topMelhores);
			rotaA=melhoras[pos].rotaA;
			rotaB=melhoras[pos].rotaB;

			f+=executaMovimento.aplicar(melhoras[pos]);

			f2=melhoras[pos].f2;
			f2_idx=melhoras[pos].f2_idx;

			scalarFunctionValue+=melhoras[pos].deltaScalarFV;

			routeCostList.set(rotaA.nomeRota, rotaA.fRota);
			routeCostList.set(rotaB.nomeRota, rotaB.fRota);


			BuscaLocalIntraScalar(rotaA);
			BuscaLocalIntraScalar(rotaB);

			calculateFitness();
			scalarFunctionValue=Misc.scalarFuncP(fitness);

			rotaA.setDemandaAcumulada();
			rotaB.setDemandaAcumulada();

			for (int k = 0; k < topMelhores; k++)
			{
				melhoras[k].limpar();
				melhoras[k] = null;
			}

			topMelhores=0;

			for (int i = 0; i < NumRotas; i++)
			{
				varrerRotasScalar(rotas[i]);
			}

		}
	}
	
	public void varrerRotas(Rota rota)
	{
		if(rota.numElements>1)
		{
			procuraBestCross(rota);
			procuraBestSHIFT(rota);
			procuraBestSWAP(rota);
		}
	}

	public void varrerRotasScalar(Rota rota)
	{
		if(rota.numElements>1)
		{
			procuraBestCrossScalar(rota);
			procuraBestSHIFTScalar(rota);
			procuraBestSWAPScalar(rota);
		}
	}
	
	private void procuraBestSWAP(Rota rota)
	{
		auxRotaI=rota.inicio.prox;
		do
		{
			for (int j = 0; j < limiteAdj; j++) 
			{
				if(auxRotaI.getKnn()[j]!=0&&solucao[auxRotaI.getKnn()[j]-1].rota!=rota)
				{
					auxRotaJ=solucao[auxRotaI.getKnn()[j]-1];
					if(avaliadorFac.ganhoSWAP(auxRotaI, auxRotaJ)>=0)
					{
						custo=avaliadorCusto.custoSWAP(auxRotaI,auxRotaJ);
						noMelhora=matrixMelhoras[auxRotaI.rota.nomeRota][auxRotaJ.rota.nomeRota];
						
						if(((custo-noMelhora.custo)<-epsilon)&&((custo-0)<-epsilon))
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 4, auxRotaI, auxRotaJ,custo);
						}
					}
				}
			}
			
			auxRotaI=auxRotaI.prox;
		}
		while(auxRotaI!=rota.inicio);
	}

	private void procuraBestSWAPScalar(Rota rota)
	{
		auxRotaI=rota.inicio.prox;
		do
		{
			for (int j = 0; j < limiteAdj; j++)
			{
				if(auxRotaI.getKnn()[j]!=0&&solucao[auxRotaI.getKnn()[j]-1].rota!=rota)
				{
					auxRotaJ=solucao[auxRotaI.getKnn()[j]-1];
					if(avaliadorFac.ganhoSWAP(auxRotaI, auxRotaJ)>=0)
					{
						deltaRotaCosts = avaliadorCusto.custoSWAPRouteApart(auxRotaI, auxRotaJ);
						deltaCostRotaI = deltaRotaCosts[0];
						deltaCostRotaJ = deltaRotaCosts[1];

						custo=deltaCostRotaI+deltaCostRotaJ;

						infoF2 = calculateTempF2(rota.nomeRota, auxRotaJ.rota.nomeRota, deltaCostRotaI, deltaCostRotaJ);
						tempF2 = infoF2.tempF2;

						calculateTempFitness();

						tempScalar = Misc.scalarFuncP(tempFitness);

						deltaScalar = tempScalar - scalarFunctionValue;

						noMelhora=matrixMelhoras[auxRotaI.rota.nomeRota][auxRotaJ.rota.nomeRota];

						if(((deltaScalar-noMelhora.deltaScalarFV)<-epsilon)&&((deltaScalar-0)<-epsilon))
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 4, auxRotaI, auxRotaJ,deltaScalar, tempF2, infoF2.tempF2Idx, deltaScalar,
									deltaCostRotaI+rota.fRota, deltaCostRotaJ+auxRotaJ.rota.fRota);

						}
					}
				}
			}

			auxRotaI=auxRotaI.prox;
		}
		while(auxRotaI!=rota.inicio);
	}

	private void checkEmptyRouteFixedCost(Rota Rota, Rota clonedRota) {
		if (Rota.numElements==1 && clonedRota.numElements!=1) {
			clonedRota.fRota+= clonedRota.getVeiculo().getF();
		}
		if (Rota.numElements!=1 && clonedRota.numElements==1) {
			clonedRota.fRota=0;
		}
	}

	private void procuraBestSHIFT(Rota rota)
	{
		auxRotaI=rota.inicio.prox;
		do
		{
			for (int j = 0; j < limiteAdj; j++) 
			{
				if(auxRotaI.getKnn()[j]==0)
				{
					for (int i = 0; i < NumRotas; i++) 
					{
						if(rotas[i]!=rota)
						{
							auxRotaJ=rotas[i].inicio;
							if(avaliadorFac.ganhoSHIFT(auxRotaI, auxRotaJ)>=0)
							{
								custo=avaliadorCusto.custoSHIFT(auxRotaI,auxRotaJ);
								noMelhora=matrixMelhoras[auxRotaI.rota.nomeRota][auxRotaJ.rota.nomeRota];
								
								if(((custo-noMelhora.custo)<-epsilon)&&((custo-0)<-epsilon))
								{
									if(!noMelhora.ativo)
										melhoras[topMelhores++]=noMelhora;

									noMelhora.setNoMelhora(custo, 7, auxRotaI, auxRotaJ,custo);
								}
							}
						}
					}
				}
				else if(solucao[auxRotaI.getKnn()[j]-1].rota!=rota)
				{
					auxRotaJ=solucao[auxRotaI.getKnn()[j]-1];
					if(avaliadorFac.ganhoSHIFT(auxRotaI, auxRotaJ)>=0)
					{
						custo=avaliadorCusto.custoSHIFT(auxRotaI,auxRotaJ);
						noMelhora=matrixMelhoras[auxRotaI.rota.nomeRota][auxRotaJ.rota.nomeRota];
						
						if(((custo-noMelhora.custo)<-epsilon)&&((custo-0)<-epsilon))
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 7, auxRotaI, auxRotaJ,custo);
						}
					}
					
					if(avaliadorFac.ganhoSHIFT(auxRotaJ, auxRotaI)>=0)
					{
						custo=avaliadorCusto.custoSHIFT(auxRotaJ, auxRotaI);
						noMelhora=matrixMelhoras[auxRotaI.rota.nomeRota][auxRotaJ.rota.nomeRota];
						
						if(((custo-noMelhora.custo)<-epsilon)&&((custo-0)<-epsilon))
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 7, auxRotaJ,auxRotaI, custo);
						}
					}
				}
			}
			
			auxRotaI=auxRotaI.prox;
		}
		while(auxRotaI!=rota.inicio);
	}

	private void procuraBestSHIFTScalar(Rota rota)
	{
		auxRotaI=rota.inicio.prox;
		do
		{
			for (int j = 0; j < limiteAdj; j++)
			{
				if(auxRotaI.getKnn()[j]==0)
				{
					for (int i = 0; i < NumRotas; i++)
					{
						if(rotas[i]!=rota)
						{
							auxRotaJ=rotas[i].inicio;
							if(avaliadorFac.ganhoSHIFT(auxRotaI, auxRotaJ)>=0)
							{
								deltaRotaCosts = avaliadorCusto.custoSHIFTRouteApart(auxRotaI, auxRotaJ);
								deltaCostRotaI = deltaRotaCosts[0];
								deltaCostRotaJ = deltaRotaCosts[1];

								custo=deltaCostRotaI+deltaCostRotaJ;

								infoF2 = calculateTempF2(rota.nomeRota, auxRotaJ.rota.nomeRota, deltaCostRotaI, deltaCostRotaJ);
								tempF2 = infoF2.tempF2;

								calculateTempFitness();

								tempScalar = Misc.scalarFuncP(tempFitness);

								deltaScalar = tempScalar - scalarFunctionValue;

								noMelhora=matrixMelhoras[auxRotaI.rota.nomeRota][auxRotaJ.rota.nomeRota];


								if(((deltaScalar-noMelhora.deltaScalarFV)<-epsilon)&&((deltaScalar-0)<-epsilon))
								{
									if(!noMelhora.ativo)
										melhoras[topMelhores++]=noMelhora;

									noMelhora.setNoMelhora(custo, 7, auxRotaI, auxRotaJ,deltaScalar, tempF2, infoF2.tempF2Idx, deltaScalar,
											deltaCostRotaI+rota.fRota, deltaCostRotaJ+auxRotaJ.rota.fRota);
								}
							}
						}
					}
				}
				else if(solucao[auxRotaI.getKnn()[j]-1].rota!=rota)
				{
					auxRotaJ=solucao[auxRotaI.getKnn()[j]-1];
					if(avaliadorFac.ganhoSHIFT(auxRotaI, auxRotaJ)>=0)
					{
						deltaRotaCosts = avaliadorCusto.custoSHIFTRouteApart(auxRotaI, auxRotaJ);
						deltaCostRotaI = deltaRotaCosts[0];
						deltaCostRotaJ = deltaRotaCosts[1];

						custo=deltaCostRotaI+deltaCostRotaJ;

						infoF2 = calculateTempF2(rota.nomeRota, auxRotaJ.rota.nomeRota, deltaCostRotaI, deltaCostRotaJ);
						tempF2 = infoF2.tempF2;

						calculateTempFitness();

						tempScalar = Misc.scalarFuncP(tempFitness);

						deltaScalar = tempScalar - scalarFunctionValue;

						noMelhora=matrixMelhoras[auxRotaI.rota.nomeRota][auxRotaJ.rota.nomeRota];

						if(((deltaScalar-noMelhora.deltaScalarFV)<-epsilon)&&((deltaScalar-0)<-epsilon))
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 7, auxRotaI, auxRotaJ,deltaScalar, tempF2, infoF2.tempF2Idx, deltaScalar,
									deltaCostRotaI+rota.fRota, deltaCostRotaJ+auxRotaJ.rota.fRota);
						}
					}

					if(avaliadorFac.ganhoSHIFT(auxRotaJ, auxRotaI)>=0)
					{
						deltaRotaCosts = avaliadorCusto.custoSHIFTRouteApart(auxRotaJ, auxRotaI);
						deltaCostRotaI = deltaRotaCosts[1];
						deltaCostRotaJ = deltaRotaCosts[0];

						custo=deltaCostRotaI+deltaCostRotaJ;

						infoF2 = calculateTempF2(rota.nomeRota, auxRotaJ.rota.nomeRota, deltaCostRotaI, deltaCostRotaJ);
						tempF2 = infoF2.tempF2;

						calculateTempFitness();

						tempScalar = Misc.scalarFuncP(tempFitness);

						deltaScalar = tempScalar - scalarFunctionValue;

						noMelhora=matrixMelhoras[auxRotaI.rota.nomeRota][auxRotaJ.rota.nomeRota];

						if(((deltaScalar-noMelhora.deltaScalarFV)<-epsilon)&&((deltaScalar-0)<-epsilon))
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 7, auxRotaJ, auxRotaI,deltaScalar, tempF2, infoF2.tempF2Idx, deltaScalar,
									deltaCostRotaJ+auxRotaJ.rota.fRota, deltaCostRotaI+rota.fRota);
						}
					}
				}
			}

			auxRotaI=auxRotaI.prox;
		}
		while(auxRotaI!=rota.inicio);
	}
	
	private void procuraBestCross(Rota rota)
	{
		auxRotaI=rota.inicio;
		do
		{
			for (int j = 0; j < limiteAdj; j++) 
			{
				if(auxRotaI.getKnn()[j]==0)
				{
					for (int i = 0; i < NumRotas; i++) 
					{
						if(rotas[i]!=rota)
						{
							auxRotaJ=rotas[i].inicio;
							if(avaliadorFac.ganhoCross(auxRotaI, auxRotaJ)>=0)
							{
								custo=avaliadorCusto.custoCross(auxRotaI,auxRotaJ);
								noMelhora=matrixMelhoras[auxRotaI.rota.nomeRota][auxRotaJ.rota.nomeRota];
								
								if(((custo-noMelhora.custo)<-epsilon)&&((custo-0)<-epsilon))
								{
									if(!noMelhora.ativo)
										melhoras[topMelhores++]=noMelhora;

									noMelhora.setNoMelhora(custo, 11, auxRotaI, auxRotaJ,custo);
								}
							}
							
							if(avaliadorFac.ganhoCrossInvertido(auxRotaI, auxRotaJ)>=0)
							{
								custo=avaliadorCusto.custoCrossInvertido(auxRotaI,auxRotaJ);
								noMelhora=matrixMelhoras[auxRotaI.rota.nomeRota][auxRotaJ.rota.nomeRota];
								
								if(((custo-noMelhora.custo)<-epsilon)&&((custo-0)<-epsilon))
								{
									if(!noMelhora.ativo)
										melhoras[topMelhores++]=noMelhora;

									noMelhora.setNoMelhora(custo, 12, auxRotaI, auxRotaJ,custo);
								}
							}
						}
					}
				}
				else if(solucao[auxRotaI.getKnn()[j]-1].rota!=rota)
				{
					auxRotaJ=solucao[auxRotaI.getKnn()[j]-1];
					if(avaliadorFac.ganhoCross(auxRotaI, auxRotaJ)>=0)
					{
						custo=avaliadorCusto.custoCross(auxRotaI,auxRotaJ);
						noMelhora=matrixMelhoras[auxRotaI.rota.nomeRota][auxRotaJ.rota.nomeRota];
						
						if(((custo-noMelhora.custo)<-epsilon)&&((custo-0)<-epsilon))
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 11, auxRotaI, auxRotaJ,custo);
						}
					}
					if(avaliadorFac.ganhoCrossInvertido(auxRotaI, auxRotaJ)>=0)
					{
						custo=avaliadorCusto.custoCrossInvertido(auxRotaI,auxRotaJ);
						noMelhora=matrixMelhoras[auxRotaI.rota.nomeRota][auxRotaJ.rota.nomeRota];
						
						if(((custo-noMelhora.custo)<-epsilon)&&((custo-0)<-epsilon))
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 12, auxRotaI, auxRotaJ,custo);
						}
					}
				}
			}
			
			auxRotaI=auxRotaI.prox;
		}
		while(auxRotaI!=rota.inicio);
	}

	private void procuraBestCrossScalar(Rota rota)
	{
		auxRotaI=rota.inicio;
		do
		{
			for (int j = 0; j < limiteAdj; j++)
			{
				if(auxRotaI.getKnn()[j]==0)
				{
					for (int i = 0; i < NumRotas; i++)
					{
						if(rotas[i]!=rota)
						{
							auxRotaJ=rotas[i].inicio;
							if(avaliadorFac.ganhoCross(auxRotaI, auxRotaJ)>=0)
							{
								deltaRotaCosts = avaliadorCusto.custoCrossRouteApart(auxRotaI, auxRotaJ);
								deltaCostRotaI = deltaRotaCosts[0];
								deltaCostRotaJ = deltaRotaCosts[1];

								custo=deltaCostRotaI+deltaCostRotaJ;

								infoF2 = calculateTempF2(rota.nomeRota, auxRotaJ.rota.nomeRota, deltaCostRotaI, deltaCostRotaJ);
								tempF2 = infoF2.tempF2;

								calculateTempFitness();

								tempScalar = Misc.scalarFuncP(tempFitness);

								deltaScalar = tempScalar - scalarFunctionValue;

								noMelhora=matrixMelhoras[auxRotaI.rota.nomeRota][auxRotaJ.rota.nomeRota];

								if(((deltaScalar-noMelhora.deltaScalarFV)<-epsilon)&&((deltaScalar-0)<-epsilon))
								{
									if(!noMelhora.ativo)
										melhoras[topMelhores++]=noMelhora;

									noMelhora.setNoMelhora(custo, 11, auxRotaI, auxRotaJ,deltaScalar, tempF2, infoF2.tempF2Idx, deltaScalar,
											deltaCostRotaI+rota.fRota, deltaCostRotaJ+auxRotaJ.rota.fRota);
								}
							}

							if(avaliadorFac.ganhoCrossInvertido(auxRotaI, auxRotaJ)>=0)
							{
								deltaRotaCosts = avaliadorCusto.custoCrossInvertidoRouteApart(auxRotaI, auxRotaJ);
								deltaCostRotaI = deltaRotaCosts[0];
								deltaCostRotaJ = deltaRotaCosts[1];

								custo=deltaCostRotaI+deltaCostRotaJ;

								infoF2 = calculateTempF2(rota.nomeRota, auxRotaJ.rota.nomeRota, deltaCostRotaI, deltaCostRotaJ);
								tempF2 = infoF2.tempF2;

								calculateTempFitness();

								tempScalar = Misc.scalarFuncP(tempFitness);

								deltaScalar = tempScalar - scalarFunctionValue;

								noMelhora=matrixMelhoras[auxRotaI.rota.nomeRota][auxRotaJ.rota.nomeRota];

								if(((deltaScalar-noMelhora.deltaScalarFV)<-epsilon)&&((deltaScalar-0)<-epsilon))
								{
									if(!noMelhora.ativo)
										melhoras[topMelhores++]=noMelhora;

									noMelhora.setNoMelhora(custo, 12, auxRotaI, auxRotaJ,deltaScalar, tempF2, infoF2.tempF2Idx, deltaScalar,
											deltaCostRotaI+rota.fRota, deltaCostRotaJ+auxRotaJ.rota.fRota);

								}
							}
						}
					}
				}
				else if(solucao[auxRotaI.getKnn()[j]-1].rota!=rota)
				{
					auxRotaJ=solucao[auxRotaI.getKnn()[j]-1];
					if(avaliadorFac.ganhoCross(auxRotaI, auxRotaJ)>=0)
					{
						deltaRotaCosts = avaliadorCusto.custoCrossRouteApart(auxRotaI, auxRotaJ);
						deltaCostRotaI = deltaRotaCosts[0];
						deltaCostRotaJ = deltaRotaCosts[1];

						custo=deltaCostRotaI+deltaCostRotaJ;

						infoF2 = calculateTempF2(rota.nomeRota, auxRotaJ.rota.nomeRota, deltaCostRotaI, deltaCostRotaJ);
						tempF2 = infoF2.tempF2;

						calculateTempFitness();

						tempScalar = Misc.scalarFuncP(tempFitness);

						deltaScalar = tempScalar - scalarFunctionValue;

						noMelhora=matrixMelhoras[auxRotaI.rota.nomeRota][auxRotaJ.rota.nomeRota];

						if(((deltaScalar-noMelhora.deltaScalarFV)<-epsilon)&&((deltaScalar-0)<-epsilon))
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 11, auxRotaI, auxRotaJ,deltaScalar, tempF2, infoF2.tempF2Idx, deltaScalar,
									deltaCostRotaI+rota.fRota, deltaCostRotaJ+auxRotaJ.rota.fRota);

						}
					}
					if(avaliadorFac.ganhoCrossInvertido(auxRotaI, auxRotaJ)>=0)
					{
						deltaRotaCosts = avaliadorCusto.custoCrossInvertidoRouteApart(auxRotaI, auxRotaJ);
						deltaCostRotaI = deltaRotaCosts[0];
						deltaCostRotaJ = deltaRotaCosts[1];

						custo=deltaCostRotaI+deltaCostRotaJ;

						infoF2 = calculateTempF2(rota.nomeRota, auxRotaJ.rota.nomeRota, deltaCostRotaI, deltaCostRotaJ);
						tempF2 = infoF2.tempF2;

						calculateTempFitness();
						tempScalar = Misc.scalarFuncP(tempFitness);

						deltaScalar = tempScalar - scalarFunctionValue;

						noMelhora=matrixMelhoras[auxRotaI.rota.nomeRota][auxRotaJ.rota.nomeRota];

						if(((deltaScalar-noMelhora.deltaScalarFV)<-epsilon)&&((deltaScalar-0)<-epsilon))
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 12, auxRotaI, auxRotaJ,deltaScalar, tempF2, infoF2.tempF2Idx, deltaScalar,
									deltaCostRotaI+rota.fRota, deltaCostRotaJ+auxRotaJ.rota.fRota);

						}
					}
				}
			}

			auxRotaI=auxRotaI.prox;
		}
		while(auxRotaI!=rota.inicio);
	}
	
	private void BuscaLocalIntra(Rota rota)
	{
		f+=buscaLocalIntra.buscaLocalIntra(rota, solucao);
	}

	private void BuscaLocalIntraScalar(Rota rota)
	{
		f+=buscaLocalIntra.buscaLocalIntra(rota, solucao);
		routeCostList.set(rota.nomeRota, rota.fRota);

		if (rota.nomeRota==f2_idx) {
			f2=Collections.max(routeCostList);
			f2_idx=routeCostList.indexOf(f2);
		}

	}

	public No[] cloneSolucaoOnlyPonto() {
		No[] clonedSolucao = new No[solucao.length];
		for (int i = 0; i < solucao.length; i++)
		{
			clonedSolucao[i]=solucao[i].cloneOnlyPonto();
		}

		return clonedSolucao;
	}

	public void cloneSolucaoRouteInfo(No[] clonedSolucao, Rota copiedRota1, Rota copiedRota2) {
		for (int i = 0; i < solucao.length; i++)
		{
			solucao[i].cloneRouteInfo(clonedSolucao[i], copiedRota1, copiedRota2, clonedSolucao);
		}

	}

	class tempF2AndTempF2Idx {
		double tempF2;
		int tempF2Idx;
	}

	public tempF2AndTempF2Idx calculateTempF2(int i, int j, double deltaCostI, double deltaCostJ) {
		tempF2AndTempF2Idx temp = new tempF2AndTempF2Idx();

		double changedCostI = auxRotaI.rota.fRota + deltaCostI;
		double changedCostJ = auxRotaJ.rota.fRota + deltaCostJ;
		if (f2_idx != i && f2_idx != j) {
			if (f2 >= changedCostI && f2 >= changedCostJ) {
				temp.tempF2 = f2;
				temp.tempF2Idx = f2_idx;
			} else if (f2 < changedCostI && f2 >= changedCostJ) {
				temp.tempF2 = changedCostI;
				temp.tempF2Idx = i;
			} else if (f2 >= changedCostI && f2 < changedCostJ) {
				temp.tempF2 = changedCostJ;
				temp.tempF2Idx = j;
			} else {
				temp.tempF2 = Math.max(changedCostI, changedCostJ);
				temp.tempF2Idx = changedCostI > changedCostJ ? i : j;
			}
		}
		else {
			int theOtherIdx = f2_idx == i ? j : i;
			double thisChangedCost = f2_idx == i ? changedCostI : changedCostJ;
			double theOtherChangedCost = f2_idx == i ? changedCostJ : changedCostI;

			if (thisChangedCost >= f2) {
				if (thisChangedCost >= theOtherChangedCost) {
					temp.tempF2 = thisChangedCost;
					temp.tempF2Idx = f2_idx;
				} else {
					temp.tempF2 = theOtherChangedCost;
					temp.tempF2Idx = theOtherIdx;
				}
			}
			else {
				copiedList = new ArrayList<>(routeCostList);
				copiedList.set(f2_idx, thisChangedCost);
				copiedList.set(theOtherIdx, theOtherChangedCost);

				temp.tempF2 = Collections.max(copiedList);
				temp.tempF2Idx = copiedList.indexOf(temp.tempF2);
			}
		}

		return temp;

	}

	public void calculateTempFitness() {
		tempObj.clear();
		tempFitness.clear();

		tempObj.add(f+custo);
		tempObj.add(tempF2);

		tempFitness.add((tempObj.get(0) - Misc.idealPoint.get(0)) / (Misc.nadirPoint.get(0) - Misc.idealPoint.get(0)));
		tempFitness.add((tempObj.get(1) - Misc.idealPoint.get(1)) / (Misc.nadirPoint.get(1) - Misc.idealPoint.get(1)));
	}

	public void calculateFitness() {
		obj.clear();
		fitness.clear();

		obj.add(f);
		obj.add(f2);

		fitness.add((obj.get(0) - Misc.idealPoint.get(0)) / (Misc.nadirPoint.get(0) - Misc.idealPoint.get(0)));
		fitness.add((obj.get(1) - Misc.idealPoint.get(1)) / (Misc.nadirPoint.get(1) - Misc.idealPoint.get(1)));
	}

}
