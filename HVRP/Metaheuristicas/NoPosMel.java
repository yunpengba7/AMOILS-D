package Metaheuristicas;

import Avaliadores.AvaliadorCusto;

import java.util.List;

public class NoPosMel implements Comparable<NoPosMel>
{
	public boolean ativo;
	public double custo; //delta cost
	public double custoAvaliacao;
	public int tipoMov=0;
	public No a,b;
	public int indexARota, indexBRota;
	public Rota rotaA,rotaB;
	public boolean intra;
	public int ganho;
	AvaliadorCusto avaliadorCusto;

	public double f2;
	public int f2_idx;

	public double deltaScalarFV=Double.MAX_VALUE;

	public double changedRotaI, changedRotaJ;

	public List<Double> tempFitness;

	public NoPosMel(AvaliadorCusto avaliadorCusto)
	{
		this.avaliadorCusto=avaliadorCusto;
		limpar();
	}
	
	public void setNoMelhora(double custo, int tipoMov, No a, No b,int indexARota,int indexBRota,double custoAvaliacao) 
	{
		this.ativo = true;
		this.custo = custo;
		this.tipoMov = tipoMov;
		this.a = a;
		this.b = b;
		this.indexARota=indexARota;
		this.indexBRota=indexBRota;
		this.custoAvaliacao=custoAvaliacao;
	}
	
	public void setNoMelhora(double custo, int tipoMov, No a, No b,double custoAvaliacao) 
	{
		this.ativo = true;
		this.custo = custo;
		this.tipoMov = tipoMov;
		this.a = a;
		this.b = b;
		this.rotaA=a.rota;
		this.rotaB=b.rota;
		this.custoAvaliacao=custoAvaliacao;
	}
	
	public void setNoMelhora(double custo, int tipoMov, No a, No b,double custoAvaliacao,int ganho) 
	{
		this.ativo = true;
		this.custo = custo;
		this.tipoMov = tipoMov;
		this.a = a;
		this.b = b;
		this.rotaA=a.rota;
		this.rotaB=b.rota;
		this.custoAvaliacao=custoAvaliacao;
		this.ganho=ganho;

	}

	public void setNoMelhora(double custo, int tipoMov, No a, No b,double custoAvaliacao, double f2, int f2_idx, double deltaScalar)
	{
		this.ativo = true;
		this.custo = custo;
		this.tipoMov = tipoMov;
		this.a = a;
		this.b = b;
		this.rotaA=a.rota;
		this.rotaB=b.rota;
		this.custoAvaliacao=custoAvaliacao;
		this.f2 = f2;
		this.f2_idx = f2_idx;
		this.deltaScalarFV = deltaScalar;

	}


	public void setNoMelhora(double custo, int tipoMov, No a, No b,double custoAvaliacao, double f2, int f2_idx, double deltaScalarFV, double changedRotaI, double changedRotaJ)
	{
		this.ativo = true;
		this.custo = custo;
		this.tipoMov = tipoMov;
		this.a = a;
		this.b = b;
		this.rotaA=a.rota;
		this.rotaB=b.rota;
		this.custoAvaliacao=custoAvaliacao;
		this.f2 = f2;
		this.f2_idx = f2_idx;
		this.deltaScalarFV = deltaScalarFV;

		this.changedRotaI = changedRotaI;
		this.changedRotaJ = changedRotaJ;

	}

	public void setNoMelhora(double custo, int tipoMov, No a, No b,double custoAvaliacao,int ganho, double f2, int f2_idx, double deltaScalar)
	{
		this.ativo = true;
		this.custo = custo;
		this.tipoMov = tipoMov;
		this.a = a;
		this.b = b;
		this.rotaA=a.rota;
		this.rotaB=b.rota;
		this.custoAvaliacao=custoAvaliacao;
		this.ganho=ganho;

		this.f2 = f2;
		this.f2_idx = f2_idx;
		this.deltaScalarFV = deltaScalar;

	}


	public void setNoMelhora(double custo, int tipoMov, No a, No b,double custoAvaliacao,int ganho, double f2, int f2_idx, double deltaScalar, double changedRotaI, double changedRotaJ)
	{
		this.ativo = true;
		this.custo = custo;
		this.tipoMov = tipoMov;
		this.a = a;
		this.b = b;
		this.rotaA=a.rota;
		this.rotaB=b.rota;
		this.custoAvaliacao=custoAvaliacao;
		this.ganho=ganho;

		this.f2 = f2;
		this.f2_idx = f2_idx;
		this.deltaScalarFV = deltaScalar;

		this.changedRotaI = changedRotaI;
		this.changedRotaJ = changedRotaJ;

	}
	
	public void clone(NoPosMel x) 
	{
		this.ativo = x.ativo;
		this.custo = x.custo;
		this.tipoMov = x.tipoMov;
		this.a = x.a;
		this.b = x.b;
		this.rotaA=a.rota;
		this.rotaB=b.rota;
		this.indexARota=x.indexARota;
		this.indexBRota=x.indexBRota;
		this.custoAvaliacao=x.custoAvaliacao;
	}
	
	public void limpar()
	{
		this.custoAvaliacao=Integer.MAX_VALUE;
		this.custo=Integer.MAX_VALUE;
		this.ativo=false;
	}

	public void update2()
	{
		switch(tipoMov)
		{
			case 4: 
					if(b!=a&&b.prox!=a)
					{
						custo=avaliadorCusto.custoSWAP(a, b);	
						if(custo<0)
							this.ativo=true;
						else
							limpar();
					}
					else
						limpar();
					break;
				
			case 7: 
					if(a!=b&&a!=b.prox)
					{
						custo=avaliadorCusto.custoSHIFT(a, b);	
						if(custo<0)
							this.ativo=true;
						else
							limpar();
					}
					else
						limpar();
					break;
				
			case 10: 
					if(a!=b&&b!=a.prox) 
					{
						custo=avaliadorCusto.custo2Opt(a, b);	
						if(custo<0)
							this.ativo=true;
						else
							limpar();
					 }
					 else
						 limpar();
					 break;
					 
				
		}
	}


	@Override
	public String toString() 
	{
		if(ativo)
			return "NoPosMel [ativo=" + ativo + ", custo=" + custo + ", custoAvaliacao=" + custoAvaliacao + ", tipoMov="
				+ tipoMov + ", a=" + a + ", b=" + b + ", nomeRotaA=" + a.rota.nomeRota + ", nomeRotaB=" + b.rota.nomeRota
				+ ", intra=" + intra + ", ganho=" + ganho + "]";
		else
			return "NoPosMel [ativo=" + ativo + ", custo=" + custo + ", custoAvaliacao=" + custoAvaliacao;
	}

	public int compareTo(NoPosMel x) 
	{
		if(this.custoAvaliacao!=x.custoAvaliacao)
		{
			if( this.custoAvaliacao>x.custoAvaliacao)
				return 1;
			
			if( this.custoAvaliacao<x.custoAvaliacao)
				return -1;
		}
		else
		{
			if( this.ganho>x.ganho)
				return -1;
			
			if( this.ganho<x.ganho)
				return 1;
			
		}
		return 0;
	}
}
