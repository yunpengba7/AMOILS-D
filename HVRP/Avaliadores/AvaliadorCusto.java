package Avaliadores;

import Dados.Instancia;
import Metaheuristicas.No;
import Metaheuristicas.Rota;
import Metaheuristicas.Variante;
import static pplsd_sequence.AILS_1D.evaTimes;

public class AvaliadorCusto
{
	Instancia instancia;
	double custo, saldo;
	Rota aRota, bRota;
	public AvaliadorCusto(Instancia instancia)
	{
		this.instancia=instancia;
	}
	
//	-------------------------------SHIFT------------------------------
	
	public double custoSHIFT(No a, No b)
	{
		evaTimes++;

		 return instancia.dist(a.ant.nome,a.prox.nome,a.rota)-instancia.dist(a.nome,a.ant.nome,a.rota)-instancia.dist(a.nome,a.prox.nome,a.rota)+
				instancia.dist(a.nome,b.nome,b.rota)+instancia.dist(a.nome,b.prox.nome,b.rota)-instancia.dist(b.nome,b.prox.nome,b.rota);
	}

	public double[] custoSHIFTRouteApart(No a, No b)
	{
		evaTimes++;

		double[] cost=new double[2];
		cost[0]=instancia.dist(a.ant.nome,a.prox.nome,a.rota)-instancia.dist(a.nome,a.ant.nome,a.rota)-instancia.dist(a.nome,a.prox.nome,a.rota);
		cost[1]=instancia.dist(a.nome,b.nome,b.rota)+instancia.dist(a.nome,b.prox.nome,b.rota)-instancia.dist(b.nome,b.prox.nome,b.rota);

		return cost;
	}
		
//	-------------------------------SWAP------------------------------

	
	public double custoSWAP(No a, No b)
	{
		evaTimes++;

		if(a.prox!=b&&a.ant!=b)
		{
			return 	-(instancia.dist(a.nome,a.ant.nome,a.rota)+instancia.dist(a.nome,a.prox.nome,a.rota)+
					instancia.dist(b.nome,b.ant.nome,b.rota)+instancia.dist(b.nome,b.prox.nome,b.rota))+				
					(instancia.dist(a.nome,b.ant.nome,b.rota)+instancia.dist(a.nome,b.prox.nome,b.rota)+
					instancia.dist(b.nome,a.ant.nome,a.rota)+instancia.dist(b.nome,a.prox.nome,a.rota));
		}
		else
		{
			if(a.prox==b)//...b a ...
				return 	-(instancia.dist(a.nome,a.ant.nome,a.rota)+instancia.dist(b.nome,b.prox.nome,b.rota))+
					(instancia.dist(a.nome,b.prox.nome,b.rota)+instancia.dist(b.nome,a.ant.nome,a.rota));
			else//...a b...
				return 	-(instancia.dist(b.nome,b.ant.nome,b.rota)+instancia.dist(a.nome,a.prox.nome,a.rota))+
						(instancia.dist(b.nome,a.prox.nome,a.rota)+instancia.dist(a.nome,b.ant.nome,b.rota));
		}
	}

	public double[] custoSWAPRouteApart(No a, No b)
	{
		evaTimes++;

		double[] cost=new double[2];
		if(a.prox!=b&&a.ant!=b)
		{
			cost[0]=-(instancia.dist(a.nome,a.ant.nome,a.rota)+instancia.dist(a.nome,a.prox.nome,a.rota))+
					(instancia.dist(b.nome,a.ant.nome,a.rota)+instancia.dist(b.nome,a.prox.nome,a.rota));

			cost[1]=-(instancia.dist(b.nome,b.ant.nome,b.rota)+instancia.dist(b.nome,b.prox.nome,b.rota))+
					(instancia.dist(a.nome,b.ant.nome,b.rota)+instancia.dist(a.nome,b.prox.nome,b.rota));

			return cost;
		}
		else
		{
			if(a.prox==b)//...b a ...
			{
				cost[0] = -(instancia.dist(a.nome, a.ant.nome, a.rota) + instancia.dist(b.nome, b.prox.nome, b.rota)) +
						(instancia.dist(a.nome, b.prox.nome, b.rota) + instancia.dist(b.nome, a.ant.nome, a.rota));

				cost[1] = cost[0];
				return cost;
			}
			else//...a b...
			{
				cost[0] = -(instancia.dist(b.nome, b.ant.nome, b.rota) + instancia.dist(a.nome, a.prox.nome, a.rota)) +
						(instancia.dist(b.nome, a.prox.nome, a.rota) + instancia.dist(a.nome, b.ant.nome, b.rota));
				cost[1] = cost[0];
				return cost;
			}
		}
	}
	
//		-------------------------------CROSS------------------------------

	public double custoCross(No a, No b)
	{
		evaTimes++;

		if((instancia. getVariante()==Variante.HVRPFD||instancia. getVariante()==Variante.FSMD
		||instancia. getVariante()==Variante.HVRPD||instancia. getVariante()==Variante.FSMFD)
		&&Math.abs(a.rota.getVeiculo().getR()-b.rota.getVeiculo().getR())>=0.01)
		{
			custo=-(instancia.dist(a.nome,a.prox.nome,a.rota)+instancia.dist(b.nome,b.prox.nome,b.rota))
			+(instancia.dist(a.nome,b.prox.nome,a.rota)+instancia.dist(b.nome,a.prox.nome,b.rota));

			aRota=a.rota;
			bRota=b.rota;
			
			saldo=0;
			No aux=b.prox;
			while(aux!=bRota.inicio)
			{
				saldo+=instancia.dist(aux.nome,aux.prox.nome,b.rota);
				aux=aux.prox;
			}

			custo+=(saldo/b.rota.getVeiculo().getR()*a.rota.getVeiculo().getR())-saldo;

			saldo=0;
			aux=a.prox;
			while(aux!=aRota.inicio)
			{
				saldo+=instancia.dist(aux.nome,aux.prox.nome,a.rota);
				aux=aux.prox;
			}
			custo+=(saldo/a.rota.getVeiculo().getR()*b.rota.getVeiculo().getR())-saldo;

			return custo;
		}
		else
			return -(instancia.dist(a.nome,a.prox.nome,a.rota)+instancia.dist(b.nome,b.prox.nome,b.rota))
			+(instancia.dist(a.nome,b.prox.nome,a.rota)+instancia.dist(b.nome,a.prox.nome,b.rota));
	}

	public double[] custoCrossRouteApart(No a, No b)
	{
		evaTimes++;

		double[] cost=new double[2];

		cost[0]=-instancia.dist(a.nome,a.prox.nome,a.rota)+instancia.dist(a.nome,b.prox.nome,a.rota);
		cost[1]=-instancia.dist(b.nome,b.prox.nome,b.rota)+instancia.dist(b.nome,a.prox.nome,b.rota);

		aRota=a.rota;
		bRota=b.rota;

		saldo=0;
		No aux=b.prox;
		while(aux!=bRota.inicio)
		{
			saldo+=instancia.dist(aux.nome,aux.prox.nome,b.rota);
			aux=aux.prox;
		}

		if (instancia. getVariante()==Variante.FSMF) {
			cost[0]+=saldo;
			cost[1]+=-saldo;
		}
		else {
			cost[0] += (saldo / b.rota.getVeiculo().getR() * a.rota.getVeiculo().getR());
			cost[1] += -saldo;
		}
		saldo=0;
		aux=a.prox;
		while(aux!=aRota.inicio)
		{
			saldo+=instancia.dist(aux.nome,aux.prox.nome,a.rota);
			aux=aux.prox;
		}

		if (instancia. getVariante()==Variante.FSMF) {
			cost[0]+=-saldo;
			cost[1]+=saldo;
		}
		else {
			cost[0] += -saldo;
			cost[1] += (saldo / a.rota.getVeiculo().getR() * b.rota.getVeiculo().getR());
		}

		return cost;
	}

	private double[] correctEmptyFixedCosts(No a, No b, double[] cost) {
		if (Math.abs(cost[0]-a.rota.getVeiculo().getF())<1e-5) {
			cost[0]=0;
		}
		if (Math.abs(cost[1]-b.rota.getVeiculo().getF())<1e-5) {
			cost[1]=0;
		}

		return cost;
	}

	public double custoCrossInvertido(No a, No b)
	{
		evaTimes++;

		if((instancia. getVariante()==Variante.HVRPFD||instancia. getVariante()==Variante.FSMD
		||instancia. getVariante()==Variante.HVRPD||instancia. getVariante()==Variante.FSMFD)
		&&Math.abs(a.rota.getVeiculo().getR()-b.rota.getVeiculo().getR())>=0.01)
		{
			custo=-(instancia.dist(a.nome,a.prox.nome,a.rota)+instancia.dist(b.nome,b.prox.nome,b.rota))
			+(instancia.dist(a.nome,b.nome,a.rota)+instancia.dist(b.prox.nome,a.prox.nome,b.rota));

			aRota=a.rota;
			bRota=b.rota;
			
			saldo=0;
			No aux=b;
			while(aux!=bRota.inicio)
			{
				saldo+=instancia.dist(aux.nome,aux.ant.nome,b.rota);
				aux=aux.ant;
			}

			custo+=(saldo/b.rota.getVeiculo().getR()*a.rota.getVeiculo().getR())-saldo;

			saldo=0;
			aux=a.prox;
			while(aux!=aRota.inicio)
			{
				saldo+=instancia.dist(aux.nome,aux.prox.nome,a.rota);
				aux=aux.prox;
			}
			custo+=(saldo/a.rota.getVeiculo().getR()*b.rota.getVeiculo().getR())-saldo;

			return custo;
		}
		else
			return -(instancia.dist(a.nome,a.prox.nome,a.rota)+instancia.dist(b.nome,b.prox.nome,b.rota))
				 +(instancia.dist(a.nome,b.nome,a.rota)+instancia.dist(b.prox.nome,a.prox.nome,b.rota));
	}

	public double[] custoCrossInvertidoRouteApart(No a, No b)
	{
		evaTimes++;

		double[] cost=new double[2];

		cost[0]=-instancia.dist(a.nome,a.prox.nome,a.rota)+instancia.dist(a.nome,b.nome,a.rota);
		cost[1]=-instancia.dist(b.nome,b.prox.nome,b.rota)+instancia.dist(b.prox.nome,a.prox.nome,b.rota);

		aRota=a.rota;
		bRota=b.rota;

		saldo=0;
		No aux=b;
		while(aux!=bRota.inicio)
		{
			saldo+=instancia.dist(aux.nome,aux.ant.nome,b.rota);
			aux=aux.ant;
		}

		if (instancia. getVariante()==Variante.FSMF) {
			cost[0]+=saldo;
			cost[1]+=-saldo;
		}
		else {
			cost[0] += (saldo / b.rota.getVeiculo().getR() * a.rota.getVeiculo().getR());
			cost[1] += -saldo;
		}

		saldo=0;
		aux=a.prox;
		while(aux!=aRota.inicio)
		{
			saldo+=instancia.dist(aux.nome,aux.prox.nome,a.rota);
			aux=aux.prox;
		}

		if (instancia. getVariante()==Variante.FSMF) {
			cost[0]+=-saldo;
			cost[1]+=saldo;
		}
		else {
			cost[0] += -saldo;
			cost[1] += (saldo / a.rota.getVeiculo().getR() * b.rota.getVeiculo().getR());
		}

		return cost;
	}
	 
	public double custo2Opt(No a, No b)
	{
		evaTimes++;

		return 	-(instancia.dist(a.nome,a.prox.nome,a.rota)+instancia.dist(b.nome,b.prox.nome,a.rota))+				
				(instancia.dist(a.nome,b.nome,a.rota)+instancia.dist(a.prox.nome,b.prox.nome,a.rota));
	}
	 
}
