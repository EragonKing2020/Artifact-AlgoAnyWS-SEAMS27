from execo_engine import HashableDict, ParamSweeper, sweep
from os import listdir, environ, sep
from os.path import isfile, join
from typing import Callable, Dict, Tuple, List
from copy import deepcopy
import sys
import subprocess





def gen_dict_extract(key, var):
    if hasattr(var,'items'):
        for k, v in var.items():
            if k == key:
                return v
            if isinstance(v, dict):
                res = gen_dict_extract(key, v)
                if (res != None):
                    return res

###############################################################################
#                            JSON Templates                                   #
###############################################################################



template_conf : str = """{
    "dataSource": {
        <dataSource>
    },
    "dataFilter": {
    	"DataFilterFromFileNameResults" : {
    		"directoryResults" : "<namePB>/results-<prefix><algoName><shortNameWS><suffix>/dataBrut",
            "prefixFileName" : "",
            "suffixFileName" : "<suffixDataName>"
    	}
    },
    "warmStartBuilder": {
        <warmStartBuilder>
    },
    "preprocessorTypeString": <preprocessors>,
    "configAlgo": {
        <algo>
    },
    "limitTime": {
        <limitTime>
    },
    "resultsTypeString": "<resultsType>",
    "fileResults": "<namePB>/results-<prefix><algoName><shortNameWS><suffix>/dataBrut/<dataName><suffixDataName>.json",
    "timestampResult": false,
    "resultInstanceAlgoTypeString": "<resultInstanceAlgoType>",
    "resultSolutionTypeString" : "<resultSolutionType>",
    "warmUp": true
}"""

                # "ResultsSourceCutTimeConstant": {
                #     "sourceUnder": {
                #         "ResultsSourceFromFile":{
                #             "fileResult":"MultiKnapsack1D/results-<prefix><algoName>1-0.7/dataBrut/<dataName>.json"
                #         }
                #     },
                #     "timeCutSecond": 300
                # }
                # "ResultsSourceFromFile":{
                #     "fileResult":"BinPacking/results-VPSolver-Gurobi/dataBrut/<dataName>.json"
                # }


template_algoCP : str = """"ConfigAlgoCP": {
            "modelTypeString": "<model>",
            "constraintTypeString": <constraints>,
            "strategyTypeString": <strategies>,
            "resolutionTypeString": "ResolutionDefault"
        }"""

template_algoMZ : str = """"ConfigAlgoMZ": {
            "minizincSolver": "<solver>",
            "additionalParams": "<additionalParams>",
            "minizincModelPathString": "<model>",
            "dataConverterTypeString": "<dataConverter>"
        }"""

template_algoVPSolver : str = """"ConfigAlgoVPSolver": {
            "pathVPSolverString": "/app/VPSolver"
        }"""

template_algoPackingICHeuristic : str = """"ConfigAlgoPackingICHeuristic": {
            "itemSelector": "<itemSelector>",
            "binSelector": "<binSelector>",
            "packingProblem": "<packingProblem>"
        }"""

def applyParamsCP(params : dict):
    return (template_algoCP.replace('<model>', params['model'])
                        .replace('<constraints>', params['constraints'])
                        .replace('<strategies>', params['strategies']))

def applyParamsMZ(params : dict):
    return (template_algoMZ.replace('<model>', params['model'])
                        .replace('<solver>', params['solver'])
                        .replace('<additionalParams>', params['additionalParams'])
                        .replace('<dataConverter>', params['dataConverter']))

def applyParamsVPSolver(params : dict):
    return template_algoVPSolver

def applyParamsPackingICHeuristic(params : dict):
    return (template_algoPackingICHeuristic.replace('<itemSelector>', params['itemSelector'])
                                        .replace('<binSelector>', params['binSelector'])
                                        .replace('<packingProblem>', params['packingProblem']))

mapConfAlgo = {'algoCP' : applyParamsCP, 'algoMZ' : applyParamsMZ, 'algoVPSolver' : applyParamsVPSolver, 'algoPackingICHeuristic' : applyParamsPackingICHeuristic}


template_MKP1DNBMaxFromBP1DLB : str = """"MKP1DNBMaxFromBP1DLB":{
                "factor" : <factorNBMax>
            }"""

def applyParamsMKP1DNBMaxFromBP1DLB(params : dict):
    return template_MKP1DNBMaxFromBP1DLB.replace('<factorNBMax>', params['factorNBMax'])

mapConfMKP1DNBMaxFromBP1D = {'MKP1DNBMaxFromBP1DLB' : applyParamsMKP1DNBMaxFromBP1DLB}



template_dataSourceBPPLib : str = """"DataSourceBPPLib": {
            "dataPathString": <data>
        }"""

def applyParamsBPPLib(params : dict):
    return (template_dataSourceBPPLib.replace('<data>', params['data']))


template_dataSourceMZ : str = """"DataSourceMinizincBP1D": {
            "dataPathString": <data>
        }"""

def applyParamsMZData(params : dict):
    return (template_dataSourceMZ.replace('<data>', params['data']))


template_dataSourceHuawei : str = """"DataSourceHuaweiBP1D": {
            "dataPathString": <data>,
            "factorCapacity": <factorCapa>,
            "factorSize": <factorSize>
        }"""

def applyParamsHuawei(params : dict):
    return (template_dataSourceHuawei.replace('<data>', params['data'])
                        .replace('<factorCapa>', params['factorCapa'])
                        .replace('<factorSize>', params['factorSize']))


template_dataSourceAzurePacking : str = """"DataSourceAzurePackingMKP1D": {
            "dataPathString" : <data>,
		    "nbMaxBins" : {
                <nbMaxBins>
            },
            "dimension" : <dim>,
            "fractionalTime" : <fracTime>,
            "typeMachine" : <typeMachine>,
            "nbVMs" : <nbVMs>,
            "resolution" : <resolution>,
            "factorPriority" : <factorPrio>,
            "randomSeed" : <randomSeed>
        }
"""

def applyParamsAzurePacking(params : dict):
    return (template_dataSourceAzurePacking.replace('<data>', params['data'])
                        .replace('<nbMaxBins>', mapConfMKP1DNBMaxFromBP1D.get(params['nbMaxBins'])(params))
                        .replace('<dim>', params['dim'])
                        .replace('<fracTime>', params['fracTime'])
                        .replace('<typeMachine>', params['typeMachine'])
                        .replace('<nbVMs>', params['nbVMs'])
                        .replace('<resolution>', params['resolution'])
                        .replace('<factorPrio>', params['factorPrio'])
                        .replace('<randomSeed>', params['randomSeed']))


template_dataSourceMKP1DFromBP1DRandTriplePrio : str = """"DataSourceMKP1DFromBP1DRandTriplePrio": {
		    "nbMaxBins" : {
                <nbMaxBins>
            },
		    "proportionHigh" : <pHigh>,
		    "factorHigh" : <fHigh>,
		    "proportionLow" : <pLow>,
		    "factorLow" : <fLow>,
		    "randomSeed" : <randomSeed>,
		    "dataSourceUnder" : {
                <dataSourceUnderMKP1DFromBP1DRandTriplePrio>
            }
		}"""

def applyParamsMKP1DFromBP1DRandTriplePrio(params : dict):
    return (template_dataSourceMKP1DFromBP1DRandTriplePrio.replace('<nbMaxBins>', mapConfMKP1DNBMaxFromBP1D.get(params['nbMaxBins'])(params))
                        .replace('<dataSourceUnderMKP1DFromBP1DRandTriplePrio>', mapConfDataSource.get(params['dataSourceUnderMKP1DFromBP1DRandTriplePrio'])(params))
                        .replace('<pHigh>', params['pHigh'])
                        .replace('<fHigh>', params['fHigh'])
                        .replace('<pLow>', params['pLow'])
                        .replace('<fLow>', params['fLow'])
                        .replace('<randomSeed>', params['randomSeed']))


template_dataSourceMKPSSP1DFromBP1D : str = """"DataSourceMKPSSP1DFromBP1D": {
            "nbMaxBins" : {
                <nbMaxBins>
            },
            "dataSourceUnder" : {
                <dataSourceUnderMKPSSP1DFromBP1D>
            }
        }"""

def applyParamsMKPSSP1DFromBP1D(params : dict):
    return (template_dataSourceMKPSSP1DFromBP1D.replace('<nbMaxBins>', mapConfMKP1DNBMaxFromBP1D.get(params['nbMaxBins'])(params))
                        .replace('<dataSourceUnderMKPSSP1DFromBP1D>', mapConfDataSource.get(params['dataSourceUnderMKPSSP1DFromBP1D'])(params)))


template_dataSourceMKP1DLimitToMaxBin : str = """"DataSourceMKP1DLimitToMaxBin": {
            "dataSourceUnder" : {
                <dataSourceUnderMKP1DLimitToMaxBin>
            }
        }"""

def applyParamsMKP1DLimitToMaxBin(params : dict):
    return (template_dataSourceMKP1DLimitToMaxBin.replace('<dataSourceUnderMKP1DLimitToMaxBin>', mapConfDataSource.get(params['dataSourceUnderMKP1DLimitToMaxBin'])(params)))



mapConfDataSource = {'DataSourceBPPLib' : applyParamsBPPLib,
                     'DataSourceMinizincBP1D' : applyParamsMZData,
                     'DataSourceHuaweiBP1D' : applyParamsHuawei,
                     'DataSourceAzurePacking' : applyParamsAzurePacking,
                     'DataSourceMKP1DFromBP1DRandTriplePrio' : applyParamsMKP1DFromBP1DRandTriplePrio,
                     'DataSourceMKPSSP1DFromBP1D' : applyParamsMKPSSP1DFromBP1D,
                     'DataSourceMKP1DLimitToMaxBin' : applyParamsMKP1DLimitToMaxBin}


template_warmStartBuilderFromResults = """"WarmStartBuilderFromResults": {
            "resultsSource" : {
                "ResultsSourceFromFile":{
                    "fileResult":"<namePBWS>/results-<directoryWS>/dataBrut/<dataName><suffixDataName>.json"
                }
            }
        }"""

def applyParamsWarmStartBuilderFromResults(params : dict):
    return (template_warmStartBuilderFromResults.replace('<namePBWS>', params['namePBWS'])
                                            .replace('<directoryWS>', params['directoryWS'])
                                            .replace('<dataName>', getDataName(params))
                                            .replace('<suffixDataName>', getSuffixDataName(params)))


mapWarmStartBuilder = {'warmStartBuilderFromResults' : applyParamsWarmStartBuilderFromResults, 'WarmStartBuilderNull' : lambda params : '"WarmStartBuilderNull" : {}' }

# <dataName> the name of the file from which data is taken. Used to specify the name of the result.
def getDataName(params : dict):
    name = params['data'].split('/')[-1]
    print( name[0:len(name) - 1])
    return name[0:len(name) - 1]

# <prefixName> : Prefix for the directory name of the results
def getPrefixName(params : dict):
    return ""

# <suffixName> : Suffix for the directory name of the results
def getSuffixName(params : dict):
    if params['dataSource'] == "DataSourceHuaweiBP1D":
        return f"-{params['factorCapa']}-{params['factorSize']}"
    return params['suffix'] if params.get('suffix') else ""

# <suffixDataName> : Suffix applied for both the warm start data file and the result file
def getSuffixDataName(params : dict):
    if params['data'] != '"BinPacking2D/azurevmallocation_dataset2020_AzurePackingTraceV1/packing_trace_zone_a_v1.sqlite"' : return ""
    return f"-t{params['fracTime']}-M{params['typeMachine']}-d{params['dim'].replace('"', '')}-n{params['nbVMs']}-c{params['resolution']}-r{params['randomSeed']}"


template_limitTimeConstant = """"LimitTimeConstant": {
            "limitTimeSecond": <limitTimeSecond>
        }"""

def applyParamsLimitTimeConstant(params : dict):
    return template_limitTimeConstant.replace('<limitTimeSecond>', params['limitTimeSecond'])

mapLimitTime = {'limitTimeConstant' : applyParamsLimitTimeConstant}


def applyParams(params : dict):
    return (template_conf.replace('<dataSource>', mapConfDataSource.get(params['dataSource'])(params))
                        .replace('<dataName>', getDataName(params))
                        .replace('<suffixDataName>', getSuffixDataName(params))
                        .replace('<prefix>', getPrefixName(params))
                        .replace('<suffix>', getSuffixName(params))
                        .replace('<warmStartBuilder>', mapWarmStartBuilder.get(params['warmStartBuilder'] if 'warmStartBuilder' in params else "WarmStartBuilderNull")(params))
                        .replace('<preprocessors>', params['preprocessors'] if 'preprocessors' in params else "null")
                        .replace('<namePB>', params['namePB'])
                        .replace('<algoName>', params['algoName'])
                        .replace('<shortNameWS>', "-From" + params['shortNameWS'] if 'shortNameWS' in params else "")
                        .replace('<algo>', mapConfAlgo.get(params['algoType'])(params))
                        .replace('<limitTime>', mapLimitTime.get(params['limitTime'])(params))
                        .replace('<resultsType>', params['resultsType'])
                        .replace('<resultInstanceAlgoType>', params['resultInstanceAlgoType'])
                        .replace('<resultSolutionType>', params['resultSolutionType']))

###############################################################################
#                                 DATA                                        #
###############################################################################

dataSweepAzureBPcore34 = {
    'data' : ['"BinPacking2D/azurevmallocation_dataset2020_AzurePackingTraceV1/packing_trace_zone_a_v1.sqlite"'],
    'namePB' : ['BinPacking'],
    'dataSource' : {
        'DataSourceAzurePacking' : {
            'dim' : ['"core"'],
            'fracTime' : [f"{i}" for i in range(15)],
            'typeMachine' : ['34'],
            'nbVMs' : ['1000'],
            'resolution' : ['100'],
            'factorPrio' : ['3'],
            'nbMaxBins' : {
                'MKP1DNBMaxFromBP1DLB' : {
                    'factorNBMax' : ['1']
                }
            }
        }
    },
    'randomSeed' : ['0', '15', '42', '69', '1024']
}

dataSweepAzureBPcore16 = deepcopy(dataSweepAzureBPcore34)
dataSweepAzureBPcore16['dataSource']['DataSourceAzurePacking']['typeMachine'][0] = '16'

dataSweepAzureBPcore28 = deepcopy(dataSweepAzureBPcore34)
dataSweepAzureBPcore28['dataSource']['DataSourceAzurePacking']['typeMachine'][0] = '28'

dataSweepAzureMKPcore347 = {
    'data' : ['"BinPacking2D/azurevmallocation_dataset2020_AzurePackingTraceV1/packing_trace_zone_a_v1.sqlite"'],
    'namePB' : ['MultiKnapsack1DAzure'],
    'dataSource' : {
        'DataSourceMKP1DLimitToMaxBin' : {
            'dataSourceUnderMKP1DLimitToMaxBin' : {
                'DataSourceMKP1DFromBP1DRandTriplePrio' : {
                    'pHigh' : ['0.1'],
                    'fHigh' : ['5'],
                    'pLow' : ['0.2'],
                    'fLow' : ['3'],
                    'nbMaxBins' : {
                        'MKP1DNBMaxFromBP1DLB' : {
                            'factorNBMax' : ['0.7']
                        }
                    },
                    'dataSourceUnderMKP1DFromBP1DRandTriplePrio' : {
                        'DataSourceAzurePacking' : {
                            'dim' : ['"core"'],
                            'fracTime' : [f"{i}" for i in range(15)],
                            'typeMachine' : ['34'],
                            'nbVMs' : ['1000'],
                            'resolution' : ['100'],
                            'factorPrio' : ['3']
                        }
                    }
                }
            }
        }
    },
    'randomSeed' : ['0', '15', '42', '69', '1024']
}

dataSweepAzureMKPcore167 = deepcopy(dataSweepAzureMKPcore347)
(dataSweepAzureMKPcore167['dataSource']['DataSourceMKP1DLimitToMaxBin']['dataSourceUnderMKP1DLimitToMaxBin']
    ['DataSourceMKP1DFromBP1DRandTriplePrio']['dataSourceUnderMKP1DFromBP1DRandTriplePrio']['DataSourceAzurePacking']['typeMachine'][0]) = '16'

dataSweepAzureMKPcore287 = deepcopy(dataSweepAzureMKPcore347)
(dataSweepAzureMKPcore287['dataSource']['DataSourceMKP1DLimitToMaxBin']['dataSourceUnderMKP1DLimitToMaxBin']
    ['DataSourceMKP1DFromBP1DRandTriplePrio']['dataSourceUnderMKP1DFromBP1DRandTriplePrio']['DataSourceAzurePacking']['typeMachine'][0]) = '28'


dataSweepAzureMKPcore349 = deepcopy(dataSweepAzureMKPcore347)
(dataSweepAzureMKPcore349['dataSource']['DataSourceMKP1DLimitToMaxBin']['dataSourceUnderMKP1DLimitToMaxBin']
    ['DataSourceMKP1DFromBP1DRandTriplePrio']['nbMaxBins']['MKP1DNBMaxFromBP1DLB']['factorNBMax'][0]) = '0.9'

dataSweepAzureMKPcore169 = deepcopy(dataSweepAzureMKPcore349)
(dataSweepAzureMKPcore169['dataSource']['DataSourceMKP1DLimitToMaxBin']['dataSourceUnderMKP1DLimitToMaxBin']
    ['DataSourceMKP1DFromBP1DRandTriplePrio']['dataSourceUnderMKP1DFromBP1DRandTriplePrio']['DataSourceAzurePacking']['typeMachine'][0]) = '16'

dataSweepAzureMKPcore289 = deepcopy(dataSweepAzureMKPcore349)
(dataSweepAzureMKPcore289['dataSource']['DataSourceMKP1DLimitToMaxBin']['dataSourceUnderMKP1DLimitToMaxBin']
    ['DataSourceMKP1DFromBP1DRandTriplePrio']['dataSourceUnderMKP1DFromBP1DRandTriplePrio']['DataSourceAzurePacking']['typeMachine'][0]) = '28'




###############################################################################
#                                Warm Start                                   #
###############################################################################


# BFD-Size initial state
warmStartSweepHeurBFDSize = {
    'warmStartBuilder' : ['warmStartBuilderFromResults'],
    'namePBWS' : ['BinPacking'],
    'directoryWS' : ['Heur-BFDSize'],
    'shortNameWS' : ['BFDSize']
}

# BFD-Eff initial state
warmStartSweepHeurBFDEff = {
    'warmStartBuilder' : ['warmStartBuilderFromResults'],
    'namePBWS' : ['BinPacking'],
    'directoryWS' : ['Heur-BFDEff'],
    'shortNameWS' : ['BFDEff']
}

# VP initial state
warmStartSweepVP = {
    'warmStartBuilder' : ['warmStartBuilderFromResults'],
    'namePBWS' : ['BinPacking'],
    'directoryWS' : ['VPSolver'],
    'shortNameWS' : ['VP']
}

def warmStartSweepAzure(warmStartSweep : dict, dataSweep : dict) -> dict :
    warmStartSweepAzure = deepcopy(warmStartSweep)
    warmStartSweepAzure['directoryWS'] = [d + f"-{gen_dict_extract('dim',dataSweep)[0].replace('"', '')}-{gen_dict_extract('typeMachine',dataSweep)[0]}-{gen_dict_extract('resolution',dataSweep)[0]}"
                                            for d in warmStartSweepAzure['directoryWS']]
    return warmStartSweepAzure

warmStartSweepNull = {
    'warmStartBuilder' : ['WarmStartBuilderNull']
}


###############################################################################
#                               Limit Time                                    #
###############################################################################


limitTimeSweep10 = {
    'limitTime' : ['limitTimeConstant'],
    'limitTimeSecond' : ['600']
}

limitTimeSweep5 = {
    'limitTime' : ['limitTimeConstant'],
    'limitTimeSecond' : ['300']
}

limitTimeSweep1 = {
    'limitTime' : ['limitTimeConstant'],
    'limitTimeSecond' : ['60']
}

limitTimeSweep20s = {
    'limitTime' : ['limitTimeConstant'],
    'limitTimeSecond' : ['20']
}

limitTimeSweepNull = {
    'limitTime' : ['limitTimeConstant'],
    'limitTimeSecond' : ['-1']
}



###############################################################################
#                                ALGOS                                        #
###############################################################################


algoSweepMKPCPWSP = {
    'preprocessors' : ['["PreprocessorOrderWarmStartPacking1D"]'],
    'algoName' : ['CP-WStartPriority'],
    'algoType' : {
        'algoCP' : {
            'model' : {
                'ModelMultiKnapsack1DMOWKP' : {
                    'strategies' : ['["StrategyLNSCP", "StrategyBinaryLDS", "StrategyWarmStartPrioritaryPacking", "StrategyCDBFMKP"]'],
                    'constraints' : ['["ConstraintMKP1DSymBreak"]']
                }
            }
        }
    },
    'resultsType' : {
        'ResultsPacking1DCP' : {
            'resultInstanceAlgoType' : {
                'ResultInstanceAlgoCPPacking1D' : {
                    'resultSolutionType' : ['ResultSolutionPackingCP']
                }
            }
        }
    }
}

algoSweepMKPCPWWS = deepcopy(algoSweepMKPCPWSP)
algoSweepMKPCPWWS.update(algoName=['CP-WithoutWS'])
algoSweepMKPCPWWS['algoType']['algoCP']['model']['ModelMultiKnapsack1DMOWKP']['strategies'] = ['["StrategyLNSCP", "StrategyBinaryLDS", "StrategyCDBFMKP"]']
algoSweepMKPCPWWS['preprocessors'] = ['null']


algoSweepMKPCPWSEP = deepcopy(algoSweepMKPCPWSP)
algoSweepMKPCPWSEP.update(algoName=['CP-WSearchPriority'])
algoSweepMKPCPWSEP['algoType']['algoCP']['model']['ModelMultiKnapsack1DMOWKP']['strategies'] = ['["StrategyLNSCP", "StrategyBinaryLDS", "StrategyWarmStartEternalPrioritaryPacking", "StrategyCDBFMKP"]']

algoSweepMKPCPWS = deepcopy(algoSweepMKPCPWSP)
algoSweepMKPCPWS.update(algoName=['CP-WStart'])
algoSweepMKPCPWS['algoType']['algoCP']['model']['ModelMultiKnapsack1DMOWKP']['strategies'] = ['["StrategyLNSCP", "StrategyBinaryLDS", "StrategyWarmStartPacking", "StrategyCDBFMKP"]']

algoSweepMKPCPWSE = deepcopy(algoSweepMKPCPWSP)
algoSweepMKPCPWSE.update(algoName=['CP-WSearch'])
algoSweepMKPCPWSE['algoType']['algoCP']['model']['ModelMultiKnapsack1DMOWKP']['strategies'] = ['["StrategyLNSCP", "StrategyBinaryLDS", "StrategyWarmStartEternalPacking", "StrategyCDBFMKP"]']



algoSweepMKPMZGubWS = {
    'preprocessors' : ['["PreprocessorOrderWarmStartPacking1D"]'],
    'algoName' : ['ILP-WStart'],
    'algoType' : {
        'algoMZ' : {
            'model' : ["/app/MZModels/multiKnapsack1DLinear.mzn"],
            'solver' : {
                'Gurobi' : {
                    'additionalParams' : ["-r 0 --relGap 0"]
                }
            },
            'dataConverter' : ["DataConverterMZMKP1D"],
        }
    },
    'resultsType' : {
        'ResultsPacking1DMZ' : {
            'resultInstanceAlgoType' : {
                'ResultInstanceAlgoMZPacking1D' : {
                    'resultSolutionType' : ['ResultSolutionPackingMZ']
                }
            }
        }
    }
}

algoSweepMKPMZGubWWS = deepcopy(algoSweepMKPMZGubWS)
algoSweepMKPMZGubWWS.update(algoName=['ILP-WithoutWS'])
algoSweepMKPMZGubWWS['preprocessors'] = ['null']



algoSweepHeurBFDSize = {
    'algoName' : ['Heur-BFDSize'],
    'algoType' : {
        'algoPackingICHeuristic' : {
            'packingProblem' : ["BPPackingProblem"],
            'itemSelector' : ["DecreasingSizePackingSelectorItem"],
            'binSelector' : ["BestFitPackingSelectorBin"]
        }
    },
    'resultsType' : {
        'ResultsPacking1DHeuristic' : {
            'resultInstanceAlgoType' : {
                'ResultInstanceAlgo' : {
                    'resultSolutionType' : ['ResultSolutionPackingHeuristic']
                }
            }
        }
    }
}

algoSweepHeurBFDeff = deepcopy(algoSweepHeurBFDSize)
algoSweepHeurBFDeff.update(algoName=['Heur-BFDEff'])
algoSweepHeurBFDeff['algoType']['algoPackingICHeuristic']['itemSelector'] = ['DecreasingEfficiencyPackingSelectorItem']

algoSweepVP = {
    'algoName' : ['VPSolver'],
    'algoType' : ['algoVPSolver'],
    'resultsType' : {
        'ResultsVPSolver' : {
            'resultInstanceAlgoType' : {
                'ResultInstanceAlgoVPSolver' : {
                    'resultSolutionType' : ['ResultSolutionVPSolver']
                }
            }
        }
    }
}    




###############################################################################
#                              Running Expe                                   #
###############################################################################


class ConfSweep :
    dirSweeps = "/home/nrabier/Thèse/Code/sandbox-internship/Résultats"
    def __init__(self, sweep : list[HashableDict], dirSweep : str = dirSweeps):
        self.sweep = sweep
        self.dirSweeps = dirSweep


class ConfExpes :
    def __init__(self, validateSweeps : bool = False, showConfs : bool = True):
        self.lstSweeps : List[ConfSweep] = []
        self.validateSweeps = validateSweeps
        self.showConfs = showConfs
    
    def addSweep(self, confSweep : ConfSweep):
        self.lstSweeps.append(confSweep)
    
    def getSweep(self, i : int) -> list[HashableDict]:
        return self.lstSweeps[i]
    
    def getNbSweep(self) -> int:
        return len(self.lstSweeps)
        


def runAllExpe(confExpes : ConfExpes):
    for i in range(confExpes.getNbSweep()):
        print()
        print("num expe : ",i)
        runExpe(confExpes.getSweep(i), confExpes.validateSweeps, confExpes.showConfs)


def runExpe(confSweep : ConfSweep, validateSweeps = False, showConfs=True):
    print("nbSweeps : " + str(len(confSweep.sweep)))
    pSweep = ParamSweeper(confSweep.dirSweeps, sweeps=confSweep.sweep, name="Expe")
    print("nbRemainingSweeps : " + str(len(pSweep.get_remaining())))
    if validateSweeps :
        parameters = pSweep.get_next()
        if (parameters != None and showConfs) :
            print(applyParams(parameters))
        pSweep.cancel(parameters)
        return
    if len(pSweep.get_remaining()) <= 0 : 
        print("No Sweep remaining, nothing done")
        return

    parameter = pSweep.get_next()
    while parameter:
        print(parameter)
        config = applyParams(parameter)
        if showConfs: print(config)
        try:
            bench(config)
            pSweep.done(parameter)
        except KeyboardInterrupt:
            pSweep.cancel(parameter)
            sys.exit()
        except Exception:
            print("Pas bon !!!!!!")
            pSweep.skip(parameter)
        finally:
            parameter = pSweep.get_next()
    return


def bench(config):
    with open("/tmp/conf.conf", "w") as f:
        f.write(config)
    print(subprocess.getoutput("java -cp ./algo_any-0.0.1-SNAPSHOT-jar-with-dependencies.jar org.nrabier.algoany.algo_any.App /tmp/conf.conf"))

def analyseDirResults(dirRes : str, pb : str, moveCurve : bool = True, initState : str = None, refOpti : str = None):
    cmdAna = ("java -cp ./algo_any-0.0.1-SNAPSHOT-jar-with-dependencies.jar org.nrabier.algoany.algo_any.AnalyseResultsPacking " +
                               f"{pb} {dirRes} " + ("--noMoveCurve " if not moveCurve else "") + (f"--initState {initState} " if initState != None else "") +
                               (f"--refOpti {refOpti}" if refOpti != None else ""))
    print(cmdAna)
    print(subprocess.getoutput(cmdAna))

###############################################################################
#                                Confs                                        #
###############################################################################


def expeTest(gub=True, validateSweeps=False, showConfs=True):
    dirRes = environ['ALGOANY_RESULTS']

    # BP resolution
    sDataBP = deepcopy(dataSweepAzureBPcore28)
    sDataBP['dataSource']['DataSourceAzurePacking']['fracTime'] = ['5']
    sDataBP['namePB'] = ['TestBP']
    sDataBP['randomSeed'] = ['42']
    if (gub):
        sAlgoBP = deepcopy(algoSweepVP)
    else:
        sAlgoBP = deepcopy(algoSweepHeurBFDSize)
    confExpeBP : ConfExpes = ConfExpes(validateSweeps=validateSweeps, showConfs=showConfs)
    confExpeBP.addSweep(ConfSweep(sweep({**sDataBP, **sAlgoBP, **limitTimeSweep20s}), dirSweep=dirRes + sep + "TestBP"))
    runAllExpe(confExpeBP)

    # MKP Experimentations
    sDataMKP = deepcopy(dataSweepAzureMKPcore287)
    sDataMKP['dataSource']['DataSourceMKP1DLimitToMaxBin']['dataSourceUnderMKP1DLimitToMaxBin']\
    ['DataSourceMKP1DFromBP1DRandTriplePrio']['dataSourceUnderMKP1DFromBP1DRandTriplePrio']['DataSourceAzurePacking']['fracTime'] = ['5']
    sDataMKP['namePB'] = ['TestMKP']
    sDataMKP['randomSeed'] = ['42']

    sWStart = deepcopy(warmStartSweepVP if gub else warmStartSweepHeurBFDSize)
    sWStart['namePBWS'] = ['TestBP']

    sAlgoMKPCPWWS = deepcopy(algoSweepMKPCPWWS)
    sAlgoMKPCPWSP = deepcopy(algoSweepMKPCPWSP)
    sAlgoMKPCPWSEP = deepcopy(algoSweepMKPCPWSEP)

    if gub:
        sAlgoMKPMZGubWWS = deepcopy(algoSweepMKPMZGubWWS)
        sAlgoMKPMZGubWS = deepcopy(algoSweepMKPMZGubWS)


    confExpeMKP : ConfExpes = ConfExpes(validateSweeps=validateSweeps, showConfs=showConfs)
    confExpeMKP.addSweep(ConfSweep(sweep({**sDataMKP, **sAlgoMKPCPWWS, **sWStart, **limitTimeSweep20s}), dirSweep=dirRes + sep + "TestMKP"))
    confExpeMKP.addSweep(ConfSweep(sweep({**sDataMKP, **sAlgoMKPCPWSP, **sWStart, **limitTimeSweep20s}), dirSweep=dirRes + sep + "TestMKP"))
    confExpeMKP.addSweep(ConfSweep(sweep({**sDataMKP, **sAlgoMKPCPWSEP, **sWStart, **limitTimeSweep20s}), dirSweep=dirRes + sep + "TestMKP"))
    if gub:
        confExpeMKP.addSweep(ConfSweep(sweep({**sDataMKP, **sAlgoMKPMZGubWWS, **sWStart, **limitTimeSweep20s}), dirSweep=dirRes + sep + "TestMKP"))
        confExpeMKP.addSweep(ConfSweep(sweep({**sDataMKP, **sAlgoMKPMZGubWS, **sWStart, **limitTimeSweep20s}), dirSweep=dirRes + sep + "TestMKP"))
    runAllExpe(confExpeMKP)
    if validateSweeps: return
    analyseDirResults("TestBP" + sep + "results-" + sAlgoBP['algoName'][0] + sep, "BP", moveCurve=False, refOpti="PaperResults" + sep +
                      "BinPacking" + sep + "results-VPSolver" + sep + "dataBrut")
    
    analyseDirResults("TestMKP" + sep + "results-" + sAlgoMKPCPWWS['algoName'][0] + "-From" + sWStart['shortNameWS'][0] + sep, "MKP")
    analyseDirResults("TestMKP" + sep + "results-" + sAlgoMKPCPWSP['algoName'][0] + "-From" + sWStart['shortNameWS'][0] + sep, "MKP")
    analyseDirResults("TestMKP" + sep + "results-" + sAlgoMKPCPWSEP['algoName'][0] + "-From" + sWStart['shortNameWS'][0] + sep, "MKP")
    if gub:
        analyseDirResults("TestMKP" + sep + "results-" + sAlgoMKPMZGubWWS['algoName'][0] + "-From" + sWStart['shortNameWS'][0] + sep, "MKP")
        analyseDirResults("TestMKP" + sep + "results-" + sAlgoMKPMZGubWS['algoName'][0] + "-From" + sWStart['shortNameWS'][0] + sep, "MKP")

def expeSmallBP(gub=True, validateSweeps=False, showConfs=True):
    dirRes = environ['ALGOANY_RESULTS'] 
    sDataBP = deepcopy(dataSweepAzureBPcore28)
    sDataBP['dataSource']['DataSourceAzurePacking']['fracTime'] = [f"{i}" for i in range(5, 10)]
    sDataBP['namePB'] = ['SmallBP']
    sDataBP['randomSeed'] = ['42', '69']
    confExpe : ConfExpes = ConfExpes(validateSweeps=validateSweeps, showConfs=showConfs)
    if gub:
        sAlgoBPVP = deepcopy(algoSweepVP)
        confExpe.addSweep(ConfSweep(sweep({**sDataBP, **sAlgoBPVP, **limitTimeSweep1}), dirSweep=dirRes + sep + "SmallBP"))
    sAlgoBPBFDEff = deepcopy(algoSweepHeurBFDeff)
    confExpe.addSweep(ConfSweep(sweep({**sDataBP, **sAlgoBPBFDEff, **limitTimeSweep1}), dirSweep=dirRes + sep + "SmallBP"))
    runAllExpe(confExpe)
    if validateSweeps: return
    if gub:
        analyseDirResults("SmallBP" + sep + "results-" + sAlgoBPVP['algoName'][0] + sep, "BP", moveCurve=False, refOpti="PaperResults" + sep + "BinPacking" + sep + "results-VPSolver" + sep + "dataBrut")
    analyseDirResults("SmallBP" + sep + "results-" + sAlgoBPBFDEff['algoName'][0] + sep, "BP", moveCurve=False, refOpti="PaperResults" + sep + "BinPacking" + sep + "results-VPSolver" + sep + "dataBrut")
    return

def expeFullBP(gub=True, validateSweeps=False, showConfs=True):
    dirRes = environ['ALGOANY_RESULTS'] 
    sDataBP = deepcopy(dataSweepAzureBPcore28)
    sDataBP['namePB'] = ['BinPacking']
    confExpe : ConfExpes = ConfExpes(validateSweeps=validateSweeps, showConfs=showConfs)
    if (gub):
        sAlgoBPVP = deepcopy(algoSweepVP)
        confExpe.addSweep(ConfSweep(sweep({**sDataBP, **sAlgoBPVP, **limitTimeSweep5}), dirSweep=dirRes + sep + "BinPacking"))
    sAlgoBPBFDEff = deepcopy(algoSweepHeurBFDeff)
    confExpe.addSweep(ConfSweep(sweep({**sDataBP, **sAlgoBPBFDEff, **limitTimeSweep5}), dirSweep=dirRes + sep + "BinPacking"))
    sAlgoBPBFDSize = deepcopy(algoSweepHeurBFDSize)
    confExpe.addSweep(ConfSweep(sweep({**sDataBP, **sAlgoBPBFDSize, **limitTimeSweep5}), dirSweep=dirRes + sep + "BinPacking"))
    runAllExpe(confExpe)
    if validateSweeps: return
    if gub:
        analyseDirResults("BinPacking" + sep + "results-" + sAlgoBPVP['algoName'][0] + sep, "BP", moveCurve=False, refOpti="PaperResults" + sep + "BinPacking" + sep + "results-VPSolver" + sep + "dataBrut")
    analyseDirResults("BinPacking" + sep + "results-" + sAlgoBPBFDEff['algoName'][0] + sep, "BP", moveCurve=False, refOpti="PaperResults" + sep + "BinPacking" + sep + "results-VPSolver" + sep + "dataBrut")
    analyseDirResults("BinPacking" + sep + "results-" + sAlgoBPBFDSize['algoName'][0] + sep, "BP", moveCurve=False, refOpti="PaperResults" + sep + "BinPacking" + sep + "results-VPSolver" + sep + "dataBrut")
    return

def expeSmallMKP(gub=True, validateSweeps=False, showConfs=True):
    dirRes = environ['ALGOANY_RESULTS'] 
    sDataMKP = deepcopy(dataSweepAzureMKPcore287)
    sDataMKP['dataSource']['DataSourceMKP1DLimitToMaxBin']['dataSourceUnderMKP1DLimitToMaxBin']\
    ['DataSourceMKP1DFromBP1DRandTriplePrio']['dataSourceUnderMKP1DFromBP1DRandTriplePrio']['DataSourceAzurePacking']['fracTime'] = [f"{i}" for i in range(5, 10)]
    sDataMKP['namePB'] = ['SmallMKP']
    sDataMKP['randomSeed'] = ['42', '69']

    sWStart = list()
    if gub:
        sWStartVP = deepcopy(warmStartSweepVP)
        sWStartVP['namePBWS'] = ['SmallBP']
        sWStart.append(sWStartVP)
    sWStartBFDEff = deepcopy(warmStartSweepHeurBFDEff)
    sWStartBFDEff['namePBWS'] = ['SmallBP']
    sWStart.append(sWStartBFDEff)

    sAlgo = list()
    sAlgoMKPCPWSP = deepcopy(algoSweepMKPCPWSP)
    sAlgo.append(sAlgoMKPCPWSP)

    sAlgoMKPCPWSEP = deepcopy(algoSweepMKPCPWSEP)
    sAlgo.append(sAlgoMKPCPWSEP)

    if gub:
        sAlgoMKPMZGubWS = deepcopy(algoSweepMKPMZGubWS)
        sAlgo.append(sAlgoMKPMZGubWS)

    confExpe : ConfExpes = ConfExpes(validateSweeps=validateSweeps, showConfs=showConfs)
    for sWS in sWStart:
        for sA in sAlgo:
            confExpe.addSweep(ConfSweep(sweep({**sDataMKP, **sA, **sWS, **limitTimeSweep1}), dirSweep=dirRes + sep + "SmallMKP"))
    runAllExpe(confExpe)
    if validateSweeps: return
    for sWS in sWStart:
        for sA in sAlgo:
            analyseDirResults("SmallMKP" + sep + "results-" + sA['algoName'][0] + "-From" + sWS['shortNameWS'][0] + sep, "MKP")
    return



def expeFullMKP(gub=True, validateSweeps=False, showConfs=True):
    #!! Up to 210 hours to run !
    dirRes = environ['ALGOANY_RESULTS']
    sDataMKP = deepcopy(dataSweepAzureMKPcore287)
    sDataMKP['namePB'] = ['MultiKnapsack']

    sWStart = list()
    if gub:
        sWStartVP = deepcopy(warmStartSweepVP)
        sWStart.append(sWStartVP)
    sWStartBFDEff = deepcopy(warmStartSweepHeurBFDEff)
    sWStart.append(sWStartBFDEff)
    sWStartBFDSize = deepcopy(warmStartSweepHeurBFDSize)
    sWStart.append(sWStartBFDSize)

    sAlgoWS = list()
    sAlgoWWS = list()

    sAlgoMKPCPWWS = deepcopy(algoSweepMKPCPWWS)
    sAlgoWWS.append(sAlgoMKPCPWWS)

    sAlgoMKPCPWSP = deepcopy(algoSweepMKPCPWSP)
    sAlgoWS.append(sAlgoMKPCPWSP)

    sAlgoMKPCPWSEP = deepcopy(algoSweepMKPCPWSEP)
    sAlgoWS.append(sAlgoMKPCPWSEP)

    sAlgoMKPCPWS = deepcopy(algoSweepMKPCPWS)
    sAlgoWS.append(sAlgoMKPCPWS)

    sAlgoMKPCPWSE = deepcopy(algoSweepMKPCPWSE)
    sAlgoWS.append(sAlgoMKPCPWSE)

    if gub:
        sAlgoMKPMZGubWWS = deepcopy(algoSweepMKPMZGubWWS)
        sAlgoWWS.append(sAlgoMKPMZGubWWS)

        sAlgoMKPMZGubWS = deepcopy(algoSweepMKPMZGubWS)
        sAlgoWS.append(sAlgoMKPMZGubWS)

    confExpe : ConfExpes = ConfExpes(validateSweeps=validateSweeps, showConfs=showConfs)
    for sWS in sWStart:
        for sA in sAlgoWS:
            confExpe.addSweep(ConfSweep(sweep({**sDataMKP, **sA, **sWS, **limitTimeSweep10}), dirSweep=dirRes + sep + "MultiKnapsack"))

    for sA in sAlgoWWS:
        confExpe.addSweep(ConfSweep(sweep({**sDataMKP, **sA, **limitTimeSweep10}), dirSweep=dirRes + sep + "MultiKnapsack"))

    runAllExpe(confExpe)

    if validateSweeps: return
    for sWS in sWStart:
        for sA in sAlgoWS:
            analyseDirResults("MultiKnapsack" + sep + "results-" + sA['algoName'][0] + "-From" + sWS['shortNameWS'][0] + sep, "MKP")
        
        for sA in sAlgoWWS:
            subprocess.getstatusoutput("cp -R " + dirRes + sep + "MultiKnapsack" + sep + "results-" + sA['algoName'][0] + " " +
                            dirRes + sep + "MultiKnapsack" + sep + "results-" + sA['algoName'][0] + "-From" + sWS['shortNameWS'][0])
            analyseDirResults("MultiKnapsack" + sep + "results-" + sA['algoName'][0] + "-From" + sWS['shortNameWS'][0] + sep, "MKP",
                    initState=sWS['namePBWS'][0] + sep + "results-" + sWS['directoryWS'][0] + sep + "dataBrut")
    return

def analysePaperMKP():
    dirRes = environ['ALGOANY_RESULTS']
    namesWS = ['BFDEff', 'BFDSize', 'VP']
    dirsWS = ['Heur-BFDEff', 'Heur-BFDSize', 'VPSolver']
    nameAlgosWS = ['CP-WStart', 'CP-WSearch', 'CP-WStartPriority', 'CP-WSearchPriority', 'ILP-WStart']
    nameAlgosWWS = ['CP-WithoutWS', 'ILP-WithoutWS']
    for i in range(len(namesWS)):
        nameWS = namesWS[i]
        dirWS = dirsWS[i]
        for sA in nameAlgosWS:
            analyseDirResults("PaperResults" + sep + "MultiKnapsack" + sep + "results-" + sA + "-From" + nameWS + sep, "MKP",
                    initState= "PaperResults" + sep + "BinPacking" + sep + "results-" + dirWS + sep + "dataBrut")
        
        for sA in nameAlgosWWS:
            subprocess.getstatusoutput("cp -R " + dirRes + sep + "PaperResults" + sep + "MultiKnapsack" + sep + "results-" + sA + " " +
                            dirRes + sep + "PaperResults" + sep + "MultiKnapsack" + sep + "results-" + sA + "-From" + nameWS)
            analyseDirResults("PaperResults" + sep + "MultiKnapsack" + sep + "results-" + sA + "-From" + nameWS + sep, "MKP",
                    initState= "PaperResults" + sep + "BinPacking" + sep + "results-" + dirWS + sep + "dataBrut")

lstArgsExpe = {'test' : expeTest, 'smallBP' : expeSmallBP, 'fullBP': expeFullBP, 'smallMKP' : expeSmallMKP, 'fullMKP' : expeFullMKP}
lstArgsOptions = {'noGurobi', 'validate', 'notShowConfs'}
lstArgsAnalyse = {'paperMKP' : analysePaperMKP}

def main():
    lstExpes = list()
    lstAnalyses = list()
    gub = True
    validate = False
    showConfs = True
    for i in range(1, len(sys.argv)) :
        arg = sys.argv[i]
        if arg in lstArgsExpe:
            lstExpes.append(arg)
        elif arg in lstArgsAnalyse:
            lstAnalyses.append(lstArgsAnalyse.get(arg))
        elif arg in lstArgsOptions:
            if arg == 'noGurobi' : gub = False
            if arg == 'validate' : validate = True
            if arg == 'notShowConfs' : showConfs = False
        else:
            print(f"Argument found is not allowed ({arg}). Must be one of theses values {lstArgsExpe.keys()} or {lstArgsOptions}.")
            return
    for expe in lstExpes:
        print()
        print("Run " + expe)
        lstArgsExpe.get(expe)(gub=gub, validateSweeps=validate, showConfs=showConfs)
    for analyse in lstAnalyses:
        analyse()


if __name__ == '__main__':
    main()

