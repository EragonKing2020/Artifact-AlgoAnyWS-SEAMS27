package org.nrabier.algoany.algo_any.cp.strategy;

import org.chocosolver.memory.IStateInt;
import org.chocosolver.solver.search.strategy.assignments.DecisionOperatorFactory;
import org.chocosolver.solver.search.strategy.decision.Decision;
import org.chocosolver.solver.search.strategy.decision.IntDecision;
import org.chocosolver.solver.search.strategy.strategy.AbstractStrategy;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.util.PoolManager;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

public class ChocoStratOptiMoves extends AbstractStrategy<IntVar> {
    // enables to recycle decision objects (good practice)
    PoolManager<IntDecision> pool = new PoolManager<IntDecision>();

    List<List<Integer>> orderedChoices;
    int[][] avoidedCosts;
    int first0;

    IStateInt iNextChoice;

    public ChocoStratOptiMoves(IntVar[] association, int[][] avoidedCosts) {
        super(association);
        iNextChoice = association[0].getModel().getEnvironment().makeInt(0);
        this.avoidedCosts = avoidedCosts;
        calculateOrderedByCosts();
    }

    protected void calculateOrderedByCosts() {
        orderedChoices = IntStream.range(0, avoidedCosts.length * avoidedCosts[0].length).boxed().sorted(Comparator.comparingInt(i -> -avoidedCosts[i / avoidedCosts[0].length][i % avoidedCosts[0].length]))
                .map(i -> Arrays.stream(new int[]{i / avoidedCosts[0].length,  i % avoidedCosts[0].length}).boxed().toList()).toList();
        //System.out.println("ordered choices: " + orderedChoices);
        //System.out.println(Arrays.deepToString(avoidedCosts));
        for (first0 = 0; avoidedCosts[orderedChoices.get(first0).getFirst()][orderedChoices.get(first0).getLast()] > 0; first0++);
        //System.out.println("first0 : " + first0);
    }

    @Override
    public Decision<IntVar> getDecision() {
        IntDecision d = pool.getE();
        if(d==null) d = new IntDecision(pool);

        for(;iNextChoice.get() < orderedChoices.size() && !vars[orderedChoices.get(iNextChoice.get()).getFirst()].contains(orderedChoices.get(iNextChoice.get()).getLast()); iNextChoice.add(1));

        if (iNextChoice.get() >= orderedChoices.size()) return null;
        IntVar nextVar = vars[orderedChoices.get(iNextChoice.get()).getFirst()];
        int nextValue = orderedChoices.get(iNextChoice.get()).getLast();
        d.set(nextVar, nextValue, DecisionOperatorFactory.makeIntEq());
        if (iNextChoice.get() >= first0) d.setRefutable(false);
        iNextChoice.add(1);
        /*System.out.println("iNextChoice : " + iNextChoice.get());
        System.out.println("Decision : " + d.toString());*/
        return d;
    }
}
