package Factibilizadores;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import Avaliadores.AvaliadorCusto;
import Avaliadores.AvaliadorFac;
import Avaliadores.ExecutaMovimento;
import BuscaLocal.BuscaLocal;
import BuscaLocalIntra.BuscaLocalIntra;
import Dados.Instancia;
import Dados.Veiculo;
import Metaheuristicas.Config;
import Metaheuristicas.No;
import Metaheuristicas.NoPosMel;
import Metaheuristicas.Rota;
import Metaheuristicas.Solucao;
import Metaheuristicas.Variante;
import pplsd_sequence.Misc;

public class Factibilizador
{
	private Rota rotas[];
	private  NoPosMel melhoras[];
	private  NoPosMel matrixMelhoras[][];

	private NoPosMel noMelhora;

	private int topMelhores=0;
	private int NumRotas;
	
	double f=0;
	
	No auxSai,auxEntra;
	int ganho;
	double custo;
	double custoAvaliacao;
	Rota rotaA,rotaB;
	int pos;
	TipoCustoFac tipoCustoFac;
	
	TipoCustoFac tipoCustoFacs[]={TipoCustoFac.C_C, TipoCustoFac.C_CDG, 
	TipoCustoFac.CMG_C, TipoCustoFac.CMG_CDG, TipoCustoFac.G_CDG};
	
	AvaliadorCusto avaliadorCusto;
	AvaliadorFac avaliadorFac;
	ExecutaMovimento executaMovimento;
	No solucao[];
	int limiteAdj;
	BuscaLocalIntra buscaLocalIntra;
	double epsilon;
	Instancia instancia;

	public double f2=0;
	public int f2_idx=0;

	List<Double> nadirPoint;
	List<Double> idealPoint;
	List<Double> routeCostList;
	double scalarFunctionValue;

	double tempF2=0;
	int tempF2Idx=0;

	double[] deltaRotaCosts;
	double deltaCostRotaI, deltaCostRotaJ;
	tempF2AndTempF2Idx infoF2;
	double tempScalar;
	double deltaScalar;
	List<Double> copiedList;

	List<Double> tempFitness;
	List<Double> tempObj;
	List<Double> fitness;
	List<Double> obj;

	public Factibilizador(Instancia instancia,Config config, BuscaLocalIntra buscaLocalIntra)
	{
		this.instancia=instancia;
		this.avaliadorCusto=new AvaliadorCusto(instancia);
		this.avaliadorFac=new AvaliadorFac();
		this.executaMovimento=new ExecutaMovimento(instancia);
		this.rotas=new Rota[instancia.getNumRotasMax()];
		this.melhoras=new NoPosMel[instancia.getNumRotasMax()*(instancia.getNumRotasMax()-1)/2];
		this.matrixMelhoras=new NoPosMel[instancia.getNumRotasMax()][instancia.getNumRotasMax()];
		
		for (int i = 0; i < matrixMelhoras.length; i++)
		{
			for (int j = 0; j < matrixMelhoras.length; j++) 
			{
				matrixMelhoras[i][j]=new NoPosMel(avaliadorCusto);
				matrixMelhoras[j][i]=matrixMelhoras[i][j];
			}
		}
		
		this.tipoCustoFac=config.getTipoCustoFac();
		this.limiteAdj=Math.min(config.getVarphi(), instancia.getSize()-1);
		
		this.buscaLocalIntra=buscaLocalIntra;
		this.epsilon=config.getEpsilon();

		tempObj = new ArrayList<>();
		tempFitness = new ArrayList<>();

		obj = new ArrayList<>();
		fitness = new ArrayList<>();
	}
	
	private boolean factivel() 
	{
		for (int i = 0; i < NumRotas; i++)
		{
			if(rotas[i].espacoLivre()<0)
				return false;
		}
		return true;
	}
	
	private void setSolucao(Solucao solucao) 
	{
		this.NumRotas=solucao.NumRotas;
		this.solucao=solucao.getSolucao();
		this.f=solucao.f;
		for (int i = 0; i < rotas.length; i++) {

			this.rotas[i] = solucao.rotas[i];
		}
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
	
	public boolean factibilizar(Solucao solucao)
	{
		setSolucao(solucao);
		boolean factivel=false;
		boolean aumentouQ=false;
		Veiculo veiculo;
		boolean naoConseguiFactibilizar=false;
		
		do
		{
			topMelhores=0;
			for (int i = 0; i < NumRotas; i++) 
				rotas[i].setDemandaAcumulada();
			
			for (int i = 0; i < NumRotas; i++) 
			{
				if(rotas[i].alterada)
					varrerRotas(rotas[i]); //pode varrer somente infac
			}
			
			if(topMelhores>0)
				executa();

			if(factivel())
			{
				BuscaLocalIntra();
				factivel=true;
			}
			else
			{
				if(rotas.length==NumRotas&&
				(instancia.getVariante()==Variante.FSMD||instancia.getVariante()==Variante.FSMF||instancia.getVariante()==Variante.FSMFD))
				{
					aumentouQ=false;
					for (int i = 0; i < NumRotas&&!aumentouQ; i++) 
					{
						if(!rotas[i].isFactivel())
						{
							veiculo=solucao.getVeiculoMaisCapacidade(rotas[i].getVeiculo());
							if(veiculo.getQ()>rotas[i].getVeiculo().getQ())
							{
								f+=rotas[i].alterarVeiculo(veiculo);
								aumentouQ=true;
							}
						}
					}
					
					if(!aumentouQ)
					{
						for (int i = 0; i < NumRotas&&!aumentouQ; i++) 
						{
							veiculo=solucao.getVeiculoMaisCapacidade(rotas[i].getVeiculo());
							if(veiculo.getQ()>rotas[i].getVeiculo().getQ())
							{
								f+=rotas[i].alterarVeiculo(veiculo);
								aumentouQ=true;
							}
						}
					}
				}
				else
				{
					if(NumRotas==rotas.length)
						naoConseguiFactibilizar=true;
					else
					{
						NumRotas++;
						f+=rotas[NumRotas-1].limpar();
					}
				}
				
			}
		}
		while(!factivel&&!naoConseguiFactibilizar);

		for (int i = 0; i < NumRotas; i++)
			rotas[i].setDemandaAcumulada();
		
		passaResultado(solucao);
		solucao.removeRotasVazias();
		
		return factivel;
		
	}

	public boolean factibilizarScalar(Solucao solucao)
	{
		setSolucaoScalar(solucao);
		boolean factivel=false;
		boolean aumentouQ=false;
		Veiculo veiculo;
		boolean naoConseguiFactibilizar=false;

		do
		{
			topMelhores=0;
			for (int i = 0; i < NumRotas; i++)
				rotas[i].setDemandaAcumulada();

			for (int i = 0; i < NumRotas; i++)
			{
				if(rotas[i].alterada)
					varrerRotasScalar(rotas[i]); //pode varrer somente infac
			}

			if(topMelhores>0)
				executa_scalar();

			if(factivel())
			{
				BuscaLocalIntraScalar();
				factivel=true;
			}
			else
			{
				if(rotas.length==NumRotas&&
						(instancia.getVariante()==Variante.FSMD||instancia.getVariante()==Variante.FSMF||instancia.getVariante()==Variante.FSMFD))
				{
					aumentouQ=false;
					for (int i = 0; i < NumRotas&&!aumentouQ; i++)
					{
						if(!rotas[i].isFactivel())
						{
							veiculo=solucao.getVeiculoMaisCapacidade(rotas[i].getVeiculo());
							if(veiculo.getQ()>rotas[i].getVeiculo().getQ())
							{
								f+=rotas[i].alterarVeiculo(veiculo);
								aumentouQ=true;

								routeCostList.set(i, rotas[i].fRota);
							}
						}
					}

					if(aumentouQ)
					{
						f2=Collections.max(routeCostList);
						f2_idx=routeCostList.indexOf(f2);
						calculateFitness();
						scalarFunctionValue=Misc.scalarFuncP(fitness);

					}

					if(!aumentouQ)
					{
						for (int i = 0; i < NumRotas&&!aumentouQ; i++)
						{
							veiculo=solucao.getVeiculoMaisCapacidade(rotas[i].getVeiculo());
							if(veiculo.getQ()>rotas[i].getVeiculo().getQ())
							{
								f+=rotas[i].alterarVeiculo(veiculo);
								aumentouQ=true;

								routeCostList.set(i, rotas[i].fRota);
							}
						}

						if(aumentouQ)
						{
							f2=Collections.max(routeCostList);
							f2_idx=routeCostList.indexOf(f2);
							calculateFitness();
							scalarFunctionValue=Misc.scalarFuncP(fitness);
						}
					}
				}
				else
				{
					if(NumRotas==rotas.length)
						naoConseguiFactibilizar=true;
					else
					{
						NumRotas++;
						f+=rotas[NumRotas-1].limpar();

						this.routeCostList.add(rotas[NumRotas-1].fRota);

						f2=Collections.max(routeCostList);
						f2_idx=routeCostList.indexOf(f2);
						calculateFitness();
						scalarFunctionValue=Misc.scalarFuncP(fitness);

					}
				}

			}
		}
		while(!factivel&&!naoConseguiFactibilizar);

		for (int i = 0; i < NumRotas; i++)
			rotas[i].setDemandaAcumulada();

		passaResultadoScalar(solucao);
		solucao.removeRotasVaziasMO();

		return factivel;

	}
	
	//-----------------------------------Factibilizando com o Best Improviment-------------------------------------------
	
	private void executa() 
	{
		while(topMelhores>0)
		{
			Arrays.sort(melhoras,0,topMelhores);
			
			pos= 0;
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
				if(melhoras[k].rotaA==rotaA||melhoras[k].rotaA==rotaB||melhoras[k].rotaB==rotaA||melhoras[k].rotaB==rotaB)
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

			Arrays.sort(melhoras,0,topMelhores);

			pos= 0;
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
		if(rota.getNumElements()>1)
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
	
	public void calcCusto()
	{
		switch(tipoCustoFac)
		{
			case C_C: 
						custoAvaliacao=custo;
						break;
			case C_CDG: 
						if(custo>=0)
							custoAvaliacao=((double)custo+1)/ganho;
						else
							custoAvaliacao=custo;
						break;
		
			case CMG_CDG:
						if(custo>=0)
							custoAvaliacao=((double)custo+1)/ganho;
						else
							custoAvaliacao=(double)custo*ganho;
						break;
			
			case CDG_CDG:
						if(custo>=0)
							custoAvaliacao=((double)custo+1)/ganho;
						else
							custoAvaliacao=(double)custo/ganho;
						break;
						
			case CMG_C: 
						if(custo<0)
							custoAvaliacao=(double)custo*ganho;
						else
							custoAvaliacao=custo;
						break;
			case G_CDG: 
						if(custo>=0)
							custoAvaliacao=((double)custo+1)/ganho;
						else
							custoAvaliacao=-ganho;
						break;
		}
	}

	public void calcCustoScalar()
	{
		switch(tipoCustoFac)
		{
			case C_C:
				custoAvaliacao=deltaScalar;
				break;
			case C_CDG:
				if(deltaScalar>=0)
					custoAvaliacao=((double)deltaScalar+1)/ganho;
				else
					custoAvaliacao=deltaScalar;
				break;

			case CMG_CDG:
				if(deltaScalar>=0)
					custoAvaliacao=((double)deltaScalar+1)/ganho;
				else
					custoAvaliacao=(double)deltaScalar*ganho;
				break;

			case CDG_CDG:
				if(deltaScalar>=0)
					custoAvaliacao=((double)deltaScalar+1)/ganho;
				else
					custoAvaliacao=(double)deltaScalar/ganho;
				break;

			case CMG_C:
				if(deltaScalar<0)
					custoAvaliacao=(double)deltaScalar*ganho;
				else
					custoAvaliacao=deltaScalar;
				break;
			case G_CDG:
				if(deltaScalar>=0)
					custoAvaliacao=((double)deltaScalar+1)/ganho;
				else
					custoAvaliacao=-ganho;
				break;
		}
	}
	
	private void procuraBestSWAP(Rota rota)
	{
		auxSai=rota.inicio.prox;
		do
		{
			for (int j = 0; j < limiteAdj; j++) 
			{
				if(auxSai.getKnn()[j]!=0&&auxSai.rota.isFactivel()^solucao[auxSai.getKnn()[j]-1].rota.isFactivel())
				{
					auxEntra=solucao[auxSai.getKnn()[j]-1];
					ganho=avaliadorFac.ganhoSWAP(auxSai, auxEntra);
					if(ganho>0)
					{
						custo=avaliadorCusto.custoSWAP(auxSai, auxEntra);
						calcCusto();
						
						noMelhora=matrixMelhoras[auxSai.rota.nomeRota][auxEntra.rota.nomeRota];
						
						if(custoAvaliacao<noMelhora.custoAvaliacao)
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 4, auxSai, auxEntra,custoAvaliacao,ganho);
						}
					}
				}
			}
			auxSai=auxSai.prox;
		}
		while(auxSai!=rota.inicio);
	}

	private void procuraBestSWAPScalar(Rota rota)
	{
		auxSai=rota.inicio.prox;
		do
		{
			for (int j = 0; j < limiteAdj; j++)
			{
				if(auxSai.getKnn()[j]!=0&&auxSai.rota.isFactivel()^solucao[auxSai.getKnn()[j]-1].rota.isFactivel())
				{
					auxEntra=solucao[auxSai.getKnn()[j]-1];
					ganho=avaliadorFac.ganhoSWAP(auxSai, auxEntra);
					if(ganho>0)
					{
						deltaRotaCosts = avaliadorCusto.custoSWAPRouteApart(auxSai, auxEntra);
						deltaCostRotaI = deltaRotaCosts[0];
						deltaCostRotaJ = deltaRotaCosts[1];

						custo=deltaCostRotaI+deltaCostRotaJ;

						infoF2 = calculateTempF2(rota.nomeRota, auxEntra.rota.nomeRota, deltaCostRotaI, deltaCostRotaJ);
						tempF2 = infoF2.tempF2;

						calculateTempFitness();

						tempScalar = Misc.scalarFuncP(tempFitness);

						deltaScalar = tempScalar - scalarFunctionValue;

						calcCustoScalar();

						noMelhora=matrixMelhoras[auxSai.rota.nomeRota][auxEntra.rota.nomeRota];

						if(custoAvaliacao<noMelhora.custoAvaliacao)
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 4, auxSai, auxEntra,custoAvaliacao,ganho, tempF2, infoF2.tempF2Idx, deltaScalar, deltaCostRotaI+rota.fRota, deltaCostRotaJ+auxEntra.rota.fRota);

						}
					}
				}
			}
			auxSai=auxSai.prox;
		}
		while(auxSai!=rota.inicio);
	}
	
	private void procuraBestSHIFT(Rota rota)
	{
		auxSai=rota.inicio.prox;
		do
		{
			for (int i = 0; i < NumRotas; i++) 
			{
				if(!auxSai.rota.isFactivel()&&rotas[i].isFactivel())
				{
					auxEntra=rotas[i].inicio;
					ganho=avaliadorFac.ganhoSHIFT(auxSai, auxEntra);
					if(ganho>0)
					{
						custo=avaliadorCusto.custoSHIFT(auxSai, auxEntra);
						calcCusto();
						noMelhora=matrixMelhoras[auxSai.rota.nomeRota][auxEntra.rota.nomeRota];
						
						if(custoAvaliacao<noMelhora.custoAvaliacao)
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 7, auxSai, auxEntra,custoAvaliacao,ganho);
						}
					}
				}
			}
			
			for (int j = 0; j < limiteAdj; j++) 
			{
				if(auxSai.getKnn()[j]!=0&&!auxSai.rota.isFactivel()&&solucao[auxSai.getKnn()[j]-1].rota.isFactivel())
				{
					auxEntra=solucao[auxSai.getKnn()[j]-1];
					ganho=avaliadorFac.ganhoSHIFT(auxSai, auxEntra);
					if(ganho>0)
					{
						custo=avaliadorCusto.custoSHIFT(auxSai, auxEntra);
						calcCusto();
						noMelhora=matrixMelhoras[auxSai.rota.nomeRota][auxEntra.rota.nomeRota];
						
						if(custoAvaliacao<noMelhora.custoAvaliacao)
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 7, auxSai, auxEntra,custoAvaliacao,ganho);
						}
					}
				}
				
				if(auxSai.getKnn()[j]!=0&&auxSai.rota.isFactivel()&&!solucao[auxSai.getKnn()[j]-1].rota.isFactivel())
				{
					auxEntra=solucao[auxSai.getKnn()[j]-1];
					ganho=avaliadorFac.ganhoSHIFT(auxEntra, auxSai);
					if(ganho>0)
					{
						custo=avaliadorCusto.custoSHIFT(auxEntra, auxSai);
						calcCusto();
						
						noMelhora=matrixMelhoras[auxSai.rota.nomeRota][auxEntra.rota.nomeRota];
						
						if(custoAvaliacao<noMelhora.custoAvaliacao)
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 7, auxEntra ,auxSai ,custoAvaliacao,ganho);
						}
					}
				}
				
			}
			auxSai=auxSai.prox;
		}
		while(auxSai!=rota.inicio);
	}

	private void procuraBestSHIFTScalar(Rota rota)
	{
		auxSai=rota.inicio.prox;
		do
		{
			for (int i = 0; i < NumRotas; i++)
			{
				if(!auxSai.rota.isFactivel()&&rotas[i].isFactivel())
				{
					auxEntra=rotas[i].inicio;
					ganho=avaliadorFac.ganhoSHIFT(auxSai, auxEntra);
					if(ganho>0)
					{
						deltaRotaCosts = avaliadorCusto.custoSHIFTRouteApart(auxSai, auxEntra);
						deltaCostRotaI = deltaRotaCosts[0];
						deltaCostRotaJ = deltaRotaCosts[1];

						custo=deltaCostRotaI+deltaCostRotaJ;

						infoF2 = calculateTempF2(rota.nomeRota, auxEntra.rota.nomeRota, deltaCostRotaI, deltaCostRotaJ);
						tempF2 = infoF2.tempF2;

						calculateTempFitness();

						tempScalar = Misc.scalarFuncP(tempFitness);

						deltaScalar = tempScalar - scalarFunctionValue;

						calcCustoScalar();
						noMelhora=matrixMelhoras[auxSai.rota.nomeRota][auxEntra.rota.nomeRota];

						if(custoAvaliacao<noMelhora.custoAvaliacao)
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 7, auxSai, auxEntra,custoAvaliacao,ganho, tempF2, infoF2.tempF2Idx, deltaScalar, deltaCostRotaI+rota.fRota, deltaCostRotaJ+auxEntra.rota.fRota);

						}
					}
				}
			}

			for (int j = 0; j < limiteAdj; j++)
			{
				if(auxSai.getKnn()[j]!=0&&!auxSai.rota.isFactivel()&&solucao[auxSai.getKnn()[j]-1].rota.isFactivel())
				{
					auxEntra=solucao[auxSai.getKnn()[j]-1];
					ganho=avaliadorFac.ganhoSHIFT(auxSai, auxEntra);
					if(ganho>0)
					{
						deltaRotaCosts = avaliadorCusto.custoSHIFTRouteApart(auxSai, auxEntra);
						deltaCostRotaI = deltaRotaCosts[0];
						deltaCostRotaJ = deltaRotaCosts[1];

						custo=deltaCostRotaI+deltaCostRotaJ;

						infoF2 = calculateTempF2(rota.nomeRota, auxEntra.rota.nomeRota, deltaCostRotaI, deltaCostRotaJ);
						tempF2 = infoF2.tempF2;

						calculateTempFitness();

						tempScalar = Misc.scalarFuncP(tempFitness);

						deltaScalar = tempScalar - scalarFunctionValue;

						calcCustoScalar();

						noMelhora=matrixMelhoras[auxSai.rota.nomeRota][auxEntra.rota.nomeRota];

						if(custoAvaliacao<noMelhora.custoAvaliacao)
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 7, auxSai, auxEntra,custoAvaliacao,ganho, tempF2, infoF2.tempF2Idx, deltaScalar, deltaCostRotaI+rota.fRota, deltaCostRotaJ+auxEntra.rota.fRota);

						}
					}
				}

				if(auxSai.getKnn()[j]!=0&&auxSai.rota.isFactivel()&&!solucao[auxSai.getKnn()[j]-1].rota.isFactivel())
				{
					auxEntra=solucao[auxSai.getKnn()[j]-1];
					ganho=avaliadorFac.ganhoSHIFT(auxEntra, auxSai);
					if(ganho>0)
					{
						deltaRotaCosts = avaliadorCusto.custoSHIFTRouteApart(auxEntra, auxSai);
						deltaCostRotaI = deltaRotaCosts[1];
						deltaCostRotaJ = deltaRotaCosts[0];

						custo=deltaCostRotaI+deltaCostRotaJ;

						infoF2 = calculateTempF2(rota.nomeRota, auxEntra.rota.nomeRota, deltaCostRotaI, deltaCostRotaJ);
						tempF2 = infoF2.tempF2;

						calculateTempFitness();

						tempScalar = Misc.scalarFuncP(tempFitness);

						deltaScalar = tempScalar - scalarFunctionValue;

						calcCustoScalar();

						noMelhora=matrixMelhoras[auxSai.rota.nomeRota][auxEntra.rota.nomeRota];

						if(custoAvaliacao<noMelhora.custoAvaliacao)
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 7, auxEntra,auxSai, custoAvaliacao,ganho, tempF2, infoF2.tempF2Idx, deltaScalar, deltaCostRotaJ+auxEntra.rota.fRota, deltaCostRotaI+rota.fRota);

						}
					}
				}

			}
			auxSai=auxSai.prox;
		}
		while(auxSai!=rota.inicio);
	}
	
	private void procuraBestCross(Rota rota)
	{
		auxSai=rota.inicio;
		do
		{
			for (int i = 0; i < NumRotas; i++) 
			{
				if(auxSai.rota.isFactivel()^rotas[i].isFactivel())
				{
					auxEntra=rotas[i].inicio;
					ganho=avaliadorFac.ganhoCross(auxSai, auxEntra);
					if(ganho>0)
					{
						custo=avaliadorCusto.custoCross(auxSai, auxEntra);
						calcCusto();
						
						noMelhora=matrixMelhoras[auxSai.rota.nomeRota][auxEntra.rota.nomeRota];
						
						if(custoAvaliacao<noMelhora.custoAvaliacao)
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 11, auxSai, auxEntra,custoAvaliacao,ganho);
						}
						
					}
					ganho=avaliadorFac.ganhoCrossInvertido(auxSai, auxEntra);
					if(ganho>0)
					{
						custo=avaliadorCusto.custoCrossInvertido(auxSai, auxEntra);
						calcCusto();
						
						noMelhora=matrixMelhoras[auxSai.rota.nomeRota][auxEntra.rota.nomeRota];
						
						if(custoAvaliacao<noMelhora.custoAvaliacao)
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 12, auxSai, auxEntra,custoAvaliacao,ganho);
						}
					}
				}
			}
			
			for (int j = 0; j < limiteAdj; j++) 
			{
				if(auxSai.getKnn()[j]!=0&&auxSai.rota.isFactivel()^solucao[auxSai.getKnn()[j]-1].rota.isFactivel())
				{
					auxEntra=solucao[auxSai.getKnn()[j]-1];
					ganho=avaliadorFac.ganhoCross(auxSai, auxEntra);
					if(ganho>0)
					{
						custo=avaliadorCusto.custoCross(auxSai, auxEntra);
						calcCusto();
						noMelhora=matrixMelhoras[auxSai.rota.nomeRota][auxEntra.rota.nomeRota];
						
						if(custoAvaliacao<noMelhora.custoAvaliacao)
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 11, auxSai, auxEntra,custoAvaliacao,ganho);
						}
					}
					ganho=avaliadorFac.ganhoCrossInvertido(auxSai, auxEntra);
					if(ganho>0)
					{
						custo=avaliadorCusto.custoCrossInvertido(auxSai, auxEntra);
						calcCusto();
						noMelhora=matrixMelhoras[auxSai.rota.nomeRota][auxEntra.rota.nomeRota];
						
						if(custoAvaliacao<noMelhora.custoAvaliacao)
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 12, auxSai, auxEntra,custoAvaliacao,ganho);
						}
					}
				}
			}
			auxSai=auxSai.prox;
		}
		while(auxSai!=rota.inicio);
	}

	private void procuraBestCrossScalar(Rota rota)
	{
		auxSai=rota.inicio;
		do
		{
			for (int i = 0; i < NumRotas; i++)
			{
				if(auxSai.rota.isFactivel()^rotas[i].isFactivel())
				{
					auxEntra=rotas[i].inicio;
					ganho=avaliadorFac.ganhoCross(auxSai, auxEntra);
					if(ganho>0)
					{
						deltaRotaCosts = avaliadorCusto.custoCrossRouteApart(auxSai, auxEntra);
						deltaCostRotaI = deltaRotaCosts[0];
						deltaCostRotaJ = deltaRotaCosts[1];

						custo=deltaCostRotaI+deltaCostRotaJ;

						infoF2 = calculateTempF2(rota.nomeRota, auxEntra.rota.nomeRota, deltaCostRotaI, deltaCostRotaJ);
						tempF2 = infoF2.tempF2;

						calculateTempFitness();

						tempScalar = Misc.scalarFuncP(tempFitness);

						deltaScalar = tempScalar - scalarFunctionValue;

						calcCustoScalar();

						noMelhora=matrixMelhoras[auxSai.rota.nomeRota][auxEntra.rota.nomeRota];

						if(custoAvaliacao<noMelhora.custoAvaliacao)
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 11, auxSai, auxEntra,custoAvaliacao,ganho, tempF2, infoF2.tempF2Idx, deltaScalar, deltaCostRotaI+rota.fRota, deltaCostRotaJ+auxEntra.rota.fRota);

						}

					}
					ganho=avaliadorFac.ganhoCrossInvertido(auxSai, auxEntra);
					if(ganho>0)
					{
						deltaRotaCosts = avaliadorCusto.custoCrossInvertidoRouteApart(auxSai, auxEntra);
						deltaCostRotaI = deltaRotaCosts[0];
						deltaCostRotaJ = deltaRotaCosts[1];

						custo=deltaCostRotaI+deltaCostRotaJ;

						infoF2 = calculateTempF2(rota.nomeRota, auxEntra.rota.nomeRota, deltaCostRotaI, deltaCostRotaJ);
						tempF2 = infoF2.tempF2;

						calculateTempFitness();

						tempScalar = Misc.scalarFuncP(tempFitness);

						deltaScalar = tempScalar - scalarFunctionValue;

						calcCustoScalar();

						noMelhora=matrixMelhoras[auxSai.rota.nomeRota][auxEntra.rota.nomeRota];

						if(custoAvaliacao<noMelhora.custoAvaliacao)
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 12, auxSai, auxEntra,custoAvaliacao,ganho, tempF2, infoF2.tempF2Idx, deltaScalar, deltaCostRotaI+rota.fRota, deltaCostRotaJ+auxEntra.rota.fRota);

						}
					}
				}
			}

			for (int j = 0; j < limiteAdj; j++)
			{
				if(auxSai.getKnn()[j]!=0&&auxSai.rota.isFactivel()^solucao[auxSai.getKnn()[j]-1].rota.isFactivel())
				{
					auxEntra=solucao[auxSai.getKnn()[j]-1];
					ganho=avaliadorFac.ganhoCross(auxSai, auxEntra);
					if(ganho>0)
					{
						deltaRotaCosts = avaliadorCusto.custoCrossRouteApart(auxSai, auxEntra);
						deltaCostRotaI = deltaRotaCosts[0];
						deltaCostRotaJ = deltaRotaCosts[1];

						custo=deltaCostRotaI+deltaCostRotaJ;

						infoF2 = calculateTempF2(rota.nomeRota, auxEntra.rota.nomeRota, deltaCostRotaI, deltaCostRotaJ);
						tempF2 = infoF2.tempF2;

						calculateTempFitness();

						tempScalar = Misc.scalarFuncP(tempFitness);

						deltaScalar = tempScalar - scalarFunctionValue;

						calcCustoScalar();
						noMelhora=matrixMelhoras[auxSai.rota.nomeRota][auxEntra.rota.nomeRota];

						if(custoAvaliacao<noMelhora.custoAvaliacao)
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 11, auxSai, auxEntra,custoAvaliacao,ganho, tempF2, infoF2.tempF2Idx, deltaScalar, deltaCostRotaI+rota.fRota, deltaCostRotaJ+auxEntra.rota.fRota);

						}
					}
					ganho=avaliadorFac.ganhoCrossInvertido(auxSai, auxEntra);
					if(ganho>0)
					{
						deltaRotaCosts = avaliadorCusto.custoCrossInvertidoRouteApart(auxSai, auxEntra);
						deltaCostRotaI = deltaRotaCosts[0];
						deltaCostRotaJ = deltaRotaCosts[1];

						custo=deltaCostRotaI+deltaCostRotaJ;

						infoF2 = calculateTempF2(rota.nomeRota, auxEntra.rota.nomeRota, deltaCostRotaI, deltaCostRotaJ);
						tempF2 = infoF2.tempF2;

						calculateTempFitness();

						tempScalar = Misc.scalarFuncP(tempFitness);

						deltaScalar = tempScalar - scalarFunctionValue;

						calcCustoScalar();
						noMelhora=matrixMelhoras[auxSai.rota.nomeRota][auxEntra.rota.nomeRota];

						if(custoAvaliacao<noMelhora.custoAvaliacao)
						{
							if(!noMelhora.ativo)
								melhoras[topMelhores++]=noMelhora;

							noMelhora.setNoMelhora(custo, 12, auxSai, auxEntra,custoAvaliacao,ganho, tempF2, infoF2.tempF2Idx, deltaScalar, deltaCostRotaI+rota.fRota, deltaCostRotaJ+auxEntra.rota.fRota);

						}
					}
				}
			}
			auxSai=auxSai.prox;
		}
		while(auxSai!=rota.inicio);
	}

	class tempF2AndTempF2Idx {
		double tempF2;
		int tempF2Idx;
	}

	public tempF2AndTempF2Idx calculateTempF2(int i, int j, double deltaCostI, double deltaCostJ) {
		tempF2AndTempF2Idx temp = new tempF2AndTempF2Idx();

		double changedCostI = auxSai.rota.fRota + deltaCostI;
		double changedCostJ = auxEntra.rota.fRota + deltaCostJ;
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
	
	private void BuscaLocalIntra()
	{
		for (int i = 0; i < NumRotas; i++)
		{
			if(rotas[i].alterada)
				f+=buscaLocalIntra.buscaLocalIntra(rotas[i], solucao);
		}
	}

	private void BuscaLocalIntraScalar()
	{
		boolean isChangedFlag = false;
		for (int i = 0; i < NumRotas; i++)
		{
			if(rotas[i].alterada) {
				f += buscaLocalIntra.buscaLocalIntra(rotas[i], solucao);
				routeCostList.set(i, rotas[i].fRota);
				isChangedFlag = true;
			}
		}


		if (isChangedFlag){
			f2=Collections.max(routeCostList);
			f2_idx=routeCostList.indexOf(f2);
		}

		calculateFitness();
		scalarFunctionValue=Misc.scalarFuncP(fitness);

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
