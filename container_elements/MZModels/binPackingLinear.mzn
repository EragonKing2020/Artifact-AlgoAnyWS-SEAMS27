% Datas
int : nbBins;
int : nbItems;
set of int : bins = 1..nbBins;
set of int : items = 1..nbItems;
array[items] of int : weight;
array[bins] of int : capacities;
int : minUsedBins;

array[bins, items] of opt int : warmStart;


array[bins, items] of var 0..1: itemInBin;
array[bins] of var 0..1: binUsed;
var minUsedBins..nbBins : nbUsedBins;

constraint forall (item in items) ((sum (bin in bins) (itemInBin[bin, item])) = 1);
constraint forall (bin in bins) ((sum (item in items) (weight[item] * itemInBin[bin, item])) <= capacities[bin]*binUsed[bin]);

constraint nbUsedBins = sum (bin in bins) (binUsed[bin]);


solve :: warm_start_array( [
    warm_start( [itemInBin[b, i] | b in bins], [warmStart[b, i] | b in bins] ) | i in items
  ] ) minimize nbUsedBins;

%output ["nbUsedBins : \(nbUsedBins)"]