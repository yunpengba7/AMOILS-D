package pplsd_sequence;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

import AjusteOmega.AODistObj;
import AjusteOmega.AjusteOmega;
import BuscaLocal.BuscaLocal;
import BuscaLocalIntra.BuscaLocalIntra;
import CriterioAceitacao.CA;
import CriterioAceitacao.CALimiar;
import Dados.Instancia;
import Factibilizadores.Factibilizador;
import Pertubacao.HeuristicaAdicao;
import Pertubacao.Perturbacao;
import Pertubacao.PerturbacaoBuild;

import Metaheuristicas.*;

public class AILS_1D
{
    Solucao solucao,solucaoReferencia;
    Solucao melhorSolucao;

    Instancia instancia;
    Distancia distEntreSolucoes;
    double melhorScalar;
    double MAX;
    double otimo;

    Config config;

    int numIterUpdate;
    int iterador;
    long inicio,inicioLastBestSol;
    long ini;
    double tempoMF,tempoFinal;
    int iteradorMF;

    Media mFBL;

    DecimalFormat deci=new DecimalFormat("0.0000");
    Random rand;


    HashMap<String,AjusteOmega>configuradoresOmega=new HashMap<String,AjusteOmega>();

    double distanciaBLEdge;

    PerturbacaoBuild perturbacaoBuild;
    Perturbacao[] perturbadores;
    Perturbacao perturbacaoEscolhida;

    Factibilizador factibilizador;

    BuscaLocal buscaLocal;
    int numRotasMin;
    int numRotasMax;

    boolean aceitoCriterio,isMelhorSolucao;
    HeuristicaAdicao heuristicaAdicao;
    BuscaLocalIntra buscaLocalIntra;
    CA criterioAceitacao;

    boolean print=true;
    boolean factibilizou;

    double epsilon;
    private StoppingCriterion stoppingCriterion;

    public static int evaTimes;
    public static int evaBound;

    public Archive thisDirectionArchive;
    int seed;
    public ArrayList<Integer> PD = new ArrayList<>();

    public AILS_1D(Instancia instancia, Config config, double d, double MAX, int evaBoundInput, int seed)
    {
        this.instancia=instancia;

        this.buscaLocalIntra=new BuscaLocalIntra(instancia,config);
        this.epsilon=config.getEpsilon();

        this.solucao =new Solucao(instancia,config,seed);
        this.solucaoReferencia =new Solucao(instancia,config,seed);
        this.melhorSolucao =new Solucao(instancia,config,seed);
        this.stoppingCriterion=config.getStoppingCriterion();
        this.numIterUpdate=config.getGamma();
        this.config=config;
        this.otimo=d;
        this.MAX=MAX;
        this.melhorScalar=Integer.MAX_VALUE;

        this.mFBL=new Media(numIterUpdate);

        this.perturbacaoBuild=new PerturbacaoBuild();
        this.numRotasMin=instancia.getNumRotasMin();
        this.numRotasMax=instancia.getNumRotasMax();
        this.factibilizador=new Factibilizador(instancia,config,buscaLocalIntra);
        this.buscaLocal=new BuscaLocal(instancia,config,buscaLocalIntra);

        this.criterioAceitacao=new CALimiar(config);

        this.distEntreSolucoes=new Distancia(instancia,config);

        this.perturbadores=new Perturbacao[config.getPerturbacao().length];

        this.seed=seed;
        rand=new Random(seed);

        AjusteOmega novo;
        for (int i = 0; i < config.getPerturbacao().length; i++)
        {
            for (int K = numRotasMin; K <= numRotasMax; K++)
            {
                novo=new AODistObj(config,instancia.getSize());
                configuradoresOmega.put(config.getPerturbacao()[i]+""+K, novo);
            }
        }

        for (int i = 0; i < perturbadores.length; i++)
        {
            this.perturbadores[i]=perturbacaoBuild.ConstruirPerturbacao(instancia, config,
                    config.getPerturbacao()[i],configuradoresOmega,
                    seed
            );
        }

        evaBound = evaBoundInput;
        thisDirectionArchive = new Archive();
    }

    public void procurar(Solucao iniSolInput, List<Double> current_vector, String scalarFuncType, Archive finaAarchive)

    {

        inicio=System.currentTimeMillis();
        inicioLastBestSol=inicio;

        Misc.weightVector = current_vector;
        Misc.scalarFuncType = scalarFuncType;

        iniSolInput.findF2AndCalculateFitness();
        Solucao inisolucao = new Solucao(instancia,config,seed);
        inisolucao.clone(iniSolInput);
        inisolucao.setScalarFunctionValue(Misc.scalarFuncP(inisolucao.getFitness()));

        solucaoReferencia = inisolucao;

        if (inisolucao.scalarFunctionValue < melhorScalar) {
            melhorScalar = inisolucao.scalarFunctionValue;
            melhorSolucao.clone(solucaoReferencia);
        }

        if (!thisDirectionArchive.judgeBeDomd(inisolucao)) {
            Solucao nonDominatedSol = new Solucao(instancia, config, seed);
            nonDominatedSol.clone(inisolucao);
            thisDirectionArchive.updateArchive(nonDominatedSol);
        }

        do {
            isMelhorSolucao=false;
            iterador++;

            perturbacao();

            buscaLocalFor1D();

            update();

            criterioAceitacao(solucao, finaAarchive);

        }while(!stoppingCriterion());

        tempoFinal=(double)(System.currentTimeMillis()-inicio)/1000;

        System.out.println("Evaluation Times of this Direction: " + evaTimes);
    }

    private void perturbacao()
    {
        do
        {
            solucao.clone(solucaoReferencia);
            perturbacaoEscolhida=perturbadores[rand.nextInt(perturbadores.length)];
            perturbacaoEscolhida.perturbar(solucao);

            solucao.clearNotUsedRouteCosts();

            solucao.findF2AndCalculateFitness();
            solucao.setScalarFunctionValue(Misc.scalarFuncP(solucao.getFitness()));

            factibilizou=factibilizador.factibilizarScalar(solucao);

        }
        while (!factibilizou);

        PD.add((int) perturbacaoEscolhida.omega);

        solucao.findF2AndCalculateFitness();
        solucao.setScalarFunctionValue(Misc.scalarFuncP(solucao.getFitness()));

    }

    private void buscaLocal()
    {
        buscaLocal.buscaLocal(solucao,true);
        mFBL.setValor(solucao.f);
        distanciaBLEdge=distEntreSolucoes.distanciaEdge(solucao,solucaoReferencia);
    }

    private void buscaLocalFor1D()
    {
        buscaLocal.buscaLocal_scalar(solucao, true);

        mFBL.setValor(solucao.getScalarFunctionValue());
        distanciaBLEdge=distEntreSolucoes.distanciaPBIAbs(solucao,solucaoReferencia);
    }

    private void update()
    {
        if (!thisDirectionArchive.judgeBeDomd(solucao)) {
            Solucao nonDominatedSol = new Solucao(instancia, config, seed);
            nonDominatedSol.clone(solucao);
            thisDirectionArchive.updateArchive(nonDominatedSol);
        }

        analisaSolucaoAlto(false,"",solucao);

        perturbacaoEscolhida.getConfiguradorOmegaEscolhido().setDistancia(distanciaBLEdge);
    }

    public void criterioAceitacao(Solucao solucao, Archive archive)
    {
        if(criterioAceitacao.aceitaSolucao(solucao,distanciaBLEdge, archive))
        {
            aceitoCriterio=true;
            solucaoReferencia.clone(solucao);
        }
        else
            aceitoCriterio=false;
    }

    public void analisaSolucao(boolean PR,String metodo,Solucao solucao2)
    {

        if((solucao2.getScalarFunctionValue()-melhorScalar)<-epsilon)
        {
            isMelhorSolucao=true;
            melhorScalar=solucao2.getScalarFunctionValue();

            inicioLastBestSol=System.currentTimeMillis();
            tempoMF=(double)(System.currentTimeMillis()-inicio)/1000;
            iteradorMF=iterador;

            melhorSolucao.clone(solucao2);


            if(print)
                System.out.println("melhorScalar: "+melhorScalar
//                        +" K: "+solucao2.NumRotas
                        +" Obj: "+melhorSolucao.obj
                        +" tempoMF: "+tempoMF+" gap: "+deci.format(getGap())
                        +" metodo: "+metodo
                        +" iteradorMF: "+iteradorMF
//                        +" HeuAdd: "+perturbacaoEscolhida.heuristicaAdicaoEscolhida
                        +" Eva Times: " + evaTimes
                );
        }
    }
    private boolean stoppingCriterion()

    {
        switch(stoppingCriterion)
        {
            case Time: 	if(evaTimes > evaBound || MAX<=(System.currentTimeMillis()-inicio)/1000)
                return true;
                break;

            case Iteration: if(evaTimes > evaBound || iterador % MAX == 0)
                return true;
                break;

            case IterationWithoutImprovement: 	if(evaTimes > evaBound || MAX<=(iterador-iteradorMF))
                return true;
                break;
        }
        return false;
    }

    public static void main(String[] args)
    {
        LeituraParametros leitor=new LeituraParametros();
        leitor.lerParametros(args);

        Instancia instancia=new Instancia(leitor.getFile(),leitor.getConfig(),leitor.isRounded(),leitor.getVariant());
//        AILS_1D igas=new AILS_1D(instancia,leitor.getConfig(),leitor.getBest(),leitor.getTimeLimit());
//        igas.procurar();
    }

    public Solucao getMelhorSolucao() {
        return melhorSolucao;
    }

    public double getmelhorScalar() {
        return melhorScalar;
    }

    public double getTempoMF() {
        return tempoMF;
    }

    public double getTempoFinal() {
        return tempoFinal;
    }

    public int getIteradorMF() {
        return iteradorMF;
    }

    public Media getMediaBL() {
        return mFBL;
    }

    public double getGap()
    {
        return 100*(double)((double)melhorScalar-otimo)/otimo;
    }

    public double getGapMBLDinan()
    {
        return 100*(double)(mFBL.mediaDinam-(double)melhorScalar)/(double)melhorScalar;
    }

    public double getGapMBLGlobal()
    {
        return 100*(double)(mFBL.mediaGlobal-(double)melhorScalar)/(double)melhorScalar;
    }

    public boolean isPrint() {
        return print;
    }

    public void setPrint(boolean print)
    {
        this.print = print;
    }

    public Solucao getSolucao() {
        return solucao;
    }

    public int getIterador() {
        return iterador;
    }

    public void analisaSolucaoAlto(boolean PR,String sufixo,Solucao solucao2)
    {
        analisaSolucao(PR,perturbacaoEscolhida.getTipoPerturbacao()+sufixo,solucao2);
    }

    public CA getCriterioAceitacao() {
        return criterioAceitacao;
    }

    public Perturbacao[] getPerturbadores() {
        return perturbadores;
    }
}
