FROM maven:4.0.0-rc-7-eclipse-temurin-25 AS maven-builder
WORKDIR /appJava
# Get source code
ADD ./container_elements/algo-any .
RUN mvn compile assembly:single

FROM debian:13 AS cmake-builder
RUN apt update && apt install -y g++ make cmake git
# Get source Code VPSolver
RUN git clone --depth 1 https://github.com/EragonKing2020/vpsolver ./VPSolver && mkdir ./VPSolver/build
RUN cmake -S ./VPSolver -B ./VPSolver/build && cmake --build ./VPSolver/build --config Release

FROM quay.io/jupyter/minimal-notebook:python-3.12.11
USER root
# Install Java 25 and install execo, pandas and plotly packages for python
RUN apt update && apt install -y openjdk-25-jre && pip install execo==2.8.2 pandas plotly --break-system-packages

WORKDIR /app
# VPSolver
COPY --from=cmake-builder /VPSolver/build/vbp2afg ./VPSolver/
COPY --from=cmake-builder /VPSolver/build/afg2mps ./VPSolver/
COPY --from=cmake-builder /VPSolver/build/vbpsol ./VPSolver/
# Minizinc
ADD https://github.com/MiniZinc/MiniZincIDE/releases/download/2.9.4/MiniZincIDE-2.9.4-bundle-linux-x86_64.tgz .
RUN tar xf ./MiniZincIDE-2.9.4-bundle-linux-x86_64.tgz -C .
# Gurobi
ADD https://packages.gurobi.com/12.0/gurobi12.0.3_linux64.tar.gz .
RUN tar xfz gurobi12.0.3_linux64.tar.gz -C .
ENV GUROBI_HOME=/app/gurobi1203/linux64
ENV PATH="${PATH}:$GUROBI_HOME/bin:/app/MiniZincIDE-2.9.4-bundle-linux-x86_64/bin" LD_LIBRARY_PATH="$GUROBI_HOME/lib:/app/MiniZincIDE-2.9.4-bundle-linux-x86_64/lib" QT_PLUGIN_PATH="/app/MiniZincIDE-2.9.4-bundle-linux-x86_64/plugins"

# ENV Variables (important, used in both java and python script/notebook)
ENV ALGOANY_DATA=/app/Instances ALGOANY_RESULTS=/app/Results ALGOANY_TMP=/tmp
# The java code
COPY --from=maven-builder /appJava/target/algo_any-0.0.1-SNAPSHOT-jar-with-dependencies.jar .

# Instances
ADD https://github.com/Azure/AzurePublicDataset/releases/download/dataset-packing-2020/azurevmallocation_dataset2020_AzurePackingTraceV1.zip Instances/BinPacking2D/
RUN unzip Instances/BinPacking2D/azurevmallocation_dataset2020_AzurePackingTraceV1.zip -d Instances/BinPacking2D/azurevmallocation_dataset2020_AzurePackingTraceV1

# Minizinc models
ADD ./container_elements/MZModels MZModels/

ADD ./container_elements/PaperResults Results/PaperResults/
# Python script and notebooks to launch the expes
ADD ./container_elements/expeDocker.py .
ADD ./container_elements/traitementDocker.ipynb .
ADD ./container_elements/00-main.ipynb .
ADD ./container_elements/01-figuresPaper.ipynb .
ADD ./container_elements/02-expesFromScratch.ipynb .


# Authorisations for jupyter
RUN chmod -R 777 .