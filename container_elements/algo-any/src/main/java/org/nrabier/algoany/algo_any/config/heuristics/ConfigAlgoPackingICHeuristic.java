package org.nrabier.algoany.algo_any.config.heuristics;

import org.nrabier.algoany.algo_any.algo.heuristics.AlgoPackingICHeuristic;
import org.nrabier.algoany.algo_any.config.ConfigForAlgo;
import org.nrabier.algoany.algo_any.heuristics.packing.IPackingProblem;
import org.nrabier.algoany.algo_any.heuristics.packing.IPackingSelectorBin;
import org.nrabier.algoany.algo_any.heuristics.packing.IPackingSelectorItem;
import org.nrabier.algoany.algo_any.utils.Utils;

import java.util.HashMap;
import java.util.Map;

@ConfigForAlgo(AlgoPackingICHeuristic.class)
public class ConfigAlgoPackingICHeuristic extends ConfigAlgoHeuristic {
    @SuppressWarnings("rawtypes")
    private static final Class<IPackingSelectorItem> itemSelectorSuperType = IPackingSelectorItem.class;
    @SuppressWarnings("rawtypes")
    private static final Map<String, Class<? extends IPackingSelectorItem>> itemSelectorStrToCls;
    @SuppressWarnings("rawtypes")
    private static final Class<IPackingSelectorBin> binSelectorSuperType = IPackingSelectorBin.class;
    @SuppressWarnings("rawtypes")
    private static final Map<String, Class<? extends IPackingSelectorBin>> binSelectorStrToCls;
    @SuppressWarnings("rawtypes")
    private static final Class<IPackingProblem> packingProblemSuperType = IPackingProblem.class;
    @SuppressWarnings("rawtypes")
    private static final Map<String, Class<? extends IPackingProblem>> packingProblemStrToCls;

    static {
        itemSelectorStrToCls = new HashMap<String, Class<? extends IPackingSelectorItem>>();
        Utils.initStrToCls(itemSelectorSuperType, itemSelectorStrToCls);

        binSelectorStrToCls = new HashMap<String, Class<? extends IPackingSelectorBin>>();
        Utils.initStrToCls(binSelectorSuperType, binSelectorStrToCls);

        packingProblemStrToCls = new HashMap<String, Class<? extends IPackingProblem>>();
        Utils.initStrToCls(packingProblemSuperType, packingProblemStrToCls);
    }


    private String itemSelector;
    private String binSelector;
    private String packingProblem;


    public ConfigAlgoPackingICHeuristic() {
        super();
    }

    public ConfigAlgoPackingICHeuristic(String itemSelector, String binSelector, String packingProblem) {
        this();
        this.itemSelector = itemSelector;
        this.binSelector = binSelector;
        this.packingProblem = packingProblem;
    }

    public String getItemSelector() {
        return itemSelector;
    }

    public void setItemSelector(String itemSelector) {
        this.itemSelector = itemSelector;
    }

    @SuppressWarnings("unchecked")
    public Class<? extends IPackingSelectorItem<?>> itemSelectorType() {
        return (Class<? extends IPackingSelectorItem<?>>) Utils.getClassOf(itemSelectorStrToCls, itemSelector, Utils.msgErrorClass(itemSelectorStrToCls, itemSelector, "itemSelector", "itemSelectors"));
    }

    public void setItemSelectorType(Class<? extends IPackingSelectorItem<?>> selectorItemType) {
        this.itemSelector = selectorItemType.getSimpleName();
    }

    public String getBinSelector() {
        return binSelector;
    }

    public void setBinSelector(String binSelector) {
        this.binSelector = binSelector;
    }

    @SuppressWarnings("unchecked")
    public Class<? extends IPackingSelectorBin<?>> binSelectorType() {
        return (Class<? extends IPackingSelectorBin<?>>) Utils.getClassOf(binSelectorStrToCls, binSelector, Utils.msgErrorClass(binSelectorStrToCls, binSelector, "binSelector", "binSelectors"));
    }

    public void setBinSelectorType(Class<? extends IPackingSelectorBin<?>> selectorBinType) {
        this.binSelector = selectorBinType.getSimpleName();
    }

    public String getPackingProblem() {
        return packingProblem;
    }

    public void setPackingProblem(String packingProblem) {
        this.packingProblem = packingProblem;
    }

    @SuppressWarnings("unchecked")
    public Class<? extends IPackingProblem<?>> packingProblemType() {
        return (Class<? extends IPackingProblem<?>>) Utils.getClassOf(packingProblemStrToCls, packingProblem, Utils.msgErrorClass(packingProblemStrToCls, packingProblem, "packingProblem", "packingProblems"));
    }

    public void setPackingProblemType(Class<? extends IPackingProblem<?>> packingProblemType) {
        this.packingProblem = packingProblemType.getSimpleName();
    }
}
