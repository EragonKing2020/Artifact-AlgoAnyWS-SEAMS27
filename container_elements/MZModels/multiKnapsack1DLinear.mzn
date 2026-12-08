% Datas
int : nbBins;
int : nbTypesItems;
set of int : bins = 1..nbBins;
set of int : allBins = bins union {nbBins + 1};
set of int : typesItems = 1..nbTypesItems;
array[typesItems] of int : weight;
array[typesItems] of int : value;
array[typesItems] of int : maxOcc;
array[bins] of int : capacities;
int : ubValue;
int : maxMaxOcc = max(maxOcc);

array[allBins, typesItems] of opt int : warmStart;

% Variables
array[allBins, typesItems] of var 0..maxMaxOcc: occTypeItemInBin;
var 0..ubValue : valTot;

% Constraints
constraint forall (typeItem in typesItems) ((sum (bin in allBins) (occTypeItemInBin[bin, typeItem])) = maxOcc[typeItem]);
constraint forall (bin in bins) ((sum (typeItem in typesItems) (weight[typeItem] * occTypeItemInBin[bin, typeItem])) <= capacities[bin]);
constraint valTot = sum (bin in bins, typeItem in typesItems) (value[typeItem] * occTypeItemInBin[bin, typeItem]);
constraint valTot = sum (typeItem in typesItems) (value[typeItem] * (maxOcc[typeItem] - occTypeItemInBin[nbBins + 1, typeItem]));
constraint valTot <= ubValue;

% Resolution
solve :: warm_start_array( [
    warm_start( [occTypeItemInBin[b, i] | b in allBins], [warmStart[b, i] | b in allBins] ) | i in typesItems
  ] ) maximize valTot;