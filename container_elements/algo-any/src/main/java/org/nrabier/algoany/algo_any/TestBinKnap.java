package org.nrabier.algoany.algo_any;

import java.util.Arrays;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solution;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.search.limits.FailCounter;
import org.chocosolver.solver.search.loop.lns.INeighborFactory;
import org.chocosolver.solver.search.strategy.Search;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.util.tools.ArrayUtils;
import org.nrabier.algoany.algo_any.data.DataBinPacking1D;

public class TestBinKnap {
	public static IntVar obj;
	
	public static void main(String[] args) {
		
		//testBinCP(DataBinPacking1D.data0());
		//testBin();
		//testKnap();
	}
	
	/*
	public static String[] testBinPacking(DataBin dataBin, BinPackingModel bpMod, Strategy<BinPackingModel> strategy, Resolution<BinPackingModel> resolution, String limitTime, Results results) {
		Model model = new Model(); //Create model object.
		Solver solver = model.getSolver(); //Get solver object.
		//solver.showContradiction();
		//solver.showDecisions();
		bpMod.setConstraints(model, dataBin); //Create variables and set constraints.
		strategy.setStrategy(model, bpMod); // Set search strategy
		solver.showShortStatistics();
		String[] stringStats = resolution.solve(bpMod, limitTime); // Solve the instance.
		results.addResult(new ResultInstanceAlgo(dataBin, bpMod, strategy, resolution, solver));
		return stringStats;
	}*/
	
	
	
	
	
	
	//////////////////////////////////////////////////////////////////////
	// Legacy and Knapsack (at the moment).
	//////////////////////////////////////////////////////////////////////
	
	
	
	
	public static void testBinCP(DataBinPacking1D dataBin) {
		testBinCP(dataBin, null);
	}
	
	public static Solver testBinCP(DataBinPacking1D dataBin, String limitTime) {
		Model model = new Model();
		Solver solver = model.getSolver();
		
		
		IntVar[] itemBin = binPacking(model, dataBin);
		//IntVar[] itemBin = binPackingALAMANO(model, dataBin);
		
		//solver.setSearch(Search.minDomLBSearch(itemBin));
		solver.setSearch(Search.inputOrderLBSearch(itemBin));
		//solver.showDecisions();
		solver.showShortStatistics();
		if (limitTime != null) solver.limitTime(limitTime);
		Solution solution = solver.findOptimalSolution(obj, false);
		
		System.out.println(solution.getIntVal(obj));
		System.out.println(solution);
		return solver;
	}
	
	public static void testBinLNS(DataBinPacking1D dataBin) {
		testBinLNS(dataBin, null);
	}
	
	public static Solver testBinLNS(DataBinPacking1D dataBin, String limitTime) {
		Model model = new Model();
		Solver solver = model.getSolver();
		
		
		IntVar[] itemBin = binPacking(model, dataBin);
		
		//solver.setSearch(Search.minDomLBSearch(itemBin));
		solver.setSearch(Search.inputOrderLBSearch(itemBin));
		//solver.showDecisions();
		solver.showShortStatistics();
		if (limitTime != null) solver.limitTime(limitTime);
		solver.setLNS(INeighborFactory.random(itemBin), new FailCounter(solver, 100));
		Solution solution = solver.findOptimalSolution(obj, false);
		//System.out.println(solution.getIntVal(obj));
		//System.out.println(solution);
		return solver;
	}
	
	public static IntVar[] binPacking(Model model, DataBinPacking1D dataBin) {
		int nbBins = dataBin.getNbBins();
		int nbItems = dataBin.getNbItems();
		int[] capacities = dataBin.getCapacitiesBins();
		Arrays.sort(capacities);
		//Reverse the order to have descending order.
		for (int i = 0; i < capacities.length / 2; i ++) {int temp = capacities[i]; capacities[i] = capacities[nbBins - 1 - i]; capacities[nbBins - 1 - i] = temp;}
		int[] sizes = dataBin.getSizesItems();
		Arrays.sort(sizes);
		IntVar[] binLoads = new IntVar[nbBins];
		for (int i = 0; i < nbBins; i ++) binLoads[i] = model.intVar("binLoads[" + i + "]", 0, dataBin.getCapacitiesBins()[i]);
		IntVar[] itemBin = model.intVarArray("itemBin", nbItems, 0, nbBins - 1);
		model.binPacking(itemBin, sizes, binLoads, 0).post();
		obj = model.intVar("obj", 1, nbBins);
		model.nValues(itemBin, obj).post();
		//for (int i = 0; i < nbBins - 1; i ++) model.arithm(binLoads[i], ">=", binLoads[i + 1]).post();
		return itemBin;
	}
	
	public static IntVar[] binPackingALAMANO(Model model, DataBinPacking1D dataBin) {
		int nbBins = dataBin.getNbBins();
		int nbItems = dataBin.getNbItems();
		int[] sizesItems = dataBin.getSizesItems();
		IntVar[] binLoads = new IntVar[nbBins];
		for (int i = 0; i < nbBins; i ++) binLoads[i] = model.intVar("binLoads[" + i + "]", 0, dataBin.getCapacitiesBins()[i]);
		IntVar[] itemBin = model.intVarArray("itemBin", nbItems, 0, nbBins);
		
		IntVar[][] itemLoad = new IntVar[nbBins][nbItems];
		for (int j = 0; j < nbItems; j ++) {
			int[] vals = new int[] {0, sizesItems[j]};
			for (int i = 0; i < nbBins; i ++) 
				itemLoad[i][j] = model.intVar("itemLoad[" + i + "][" + j + "]", vals);
		}
		
		for (int i = 0; i < nbBins; i ++)
			model.sum(itemLoad[i], "=", binLoads[i]).post();
		
		
		IntVar[] occs = new IntVar[] {model.intVar(nbBins - 1), model.intVar(1)};
		for (int j = 0; j < nbItems; j ++) {
			IntVar[] vars = new IntVar[nbBins];
			for (int i = 0; i < nbBins; i ++) vars[i] = itemLoad[i][j];
			model.element(model.intVar(sizesItems[j]), vars, itemBin[j], 0).post();
			model.globalCardinality(vars, new int[] {0, sizesItems[j]}, occs, true).post();
		}
		int sum = 0;
		for (int size : sizesItems) sum += size;
		model.sum(binLoads, "=", sum).post();
		obj = model.intVar("obj", 1, nbBins);
		model.nValues(itemBin, obj).post();
		return itemBin;
	}
	
	public static void testKnap() {
		Model model = new Model();
		Solver solver = model.getSolver();
		
		int[] capacityKnapsacks = new int[] {5,4,6,7};
		int[] sizeItems = new int[] {5,2,3,4};
		int[] occMaxItems = new int[] {2,2,2,2};
		int[] valueItems = new int[] {7,1,2,2};

		//IntVar[][] occItems = knapsack(model, capacityKnapsacks, occMaxItems, sizeItems, valueItems);
        IntVar[][] occItems = knapsackALAMANO(model, capacityKnapsacks, occMaxItems, sizeItems, valueItems);

		solver.setSearch(Search.minDomLBSearch(ArrayUtils.flatten(occItems)));
		solver.showDecisions();
		solver.showShortStatistics();
		Solution solution = solver.findOptimalSolution(obj, true);
		
		System.out.println(solution.getIntVal(obj));
		System.out.println(solution);
	}
	
	public static IntVar[][] knapsack(Model model, int[] capacityKnapsacks, int[] occMaxItems, int[] sizeItems, int[] valueItems) {
		int nbKnapsacks = capacityKnapsacks.length;
		int nbDifferentsItems = sizeItems.length;
		int totalValue = 0;
		for (int j = 0; j < nbDifferentsItems; j ++) totalValue += occMaxItems[j] * valueItems[j];
		IntVar[] knapsacksLoads = new IntVar[nbKnapsacks];
		IntVar[] knapsacksValues = new IntVar[nbKnapsacks];
		for (int i = 0; i < nbKnapsacks; i ++) {
			knapsacksLoads[i] = model.intVar("knapsacksLoads[" + i + "]", 0, capacityKnapsacks[i]);
			knapsacksValues[i] = model.intVar("knapsacksValues[" + i + "]", 0, totalValue);
		}
		
		IntVar[][] occItems = new IntVar[nbKnapsacks][nbDifferentsItems];
		for (int i = 0; i < nbKnapsacks; i ++) for (int j = 0; j < nbDifferentsItems; j ++)
			occItems[i][j] = model.intVar("OccItem", 0, occMaxItems[j]);
		for (int i = 0; i < nbKnapsacks; i ++) {
			model.knapsack(occItems[i], knapsacksLoads[i], knapsacksValues[i], sizeItems, valueItems).post();
		}
		for (int j = 0; j < nbDifferentsItems; j ++) {
			IntVar[] vars = new IntVar[nbKnapsacks];
			for (int i = 0; i < nbKnapsacks; i ++) vars[i] = occItems[i][j];
			model.sum(vars, "<=", occMaxItems[j]).post();
		}
		obj = model.sum("Obj", knapsacksValues);
		return occItems;
	}
	
	public static IntVar[][] knapsackALAMANO(Model model, int[] capacityKnapsacks, int[] occMaxItems, int[] sizeItems, int[] valueItems){
		int nbKnapsacks = capacityKnapsacks.length;
		int nbDifferentsItems = sizeItems.length;
		int totalValue = 0;
		for (int j = 0; j < nbDifferentsItems; j ++) totalValue += occMaxItems[j] * valueItems[j];
		IntVar[] knapsacksValues = new IntVar[nbKnapsacks];
		for (int i = 0; i < nbKnapsacks; i ++) {
			knapsacksValues[i] = model.intVar("knapsacksValues[" + i + "]", 0, totalValue);
		}
		
		IntVar[][] occItems = new IntVar[nbKnapsacks][nbDifferentsItems];
		for (int i = 0; i < nbKnapsacks; i ++) for (int j = 0; j < nbDifferentsItems; j ++)
			occItems[i][j] = model.intVar("OccItem", 0, occMaxItems[j]);
		for (int i = 0; i < nbKnapsacks; i ++) {
			model.scalar(occItems[i], sizeItems, "<=", capacityKnapsacks[i]).post();
			model.scalar(occItems[i], valueItems, "=", knapsacksValues[i]).post();
		}
		for (int j = 0; j < nbDifferentsItems; j ++) {
			IntVar[] vars = new IntVar[nbKnapsacks];
			for (int i = 0; i < nbKnapsacks; i ++) vars[i] = occItems[i][j];
			model.sum(vars, "<=", occMaxItems[j]).post();
		}
		obj = model.sum("Obj", knapsacksValues);
		return occItems;
	}
}
