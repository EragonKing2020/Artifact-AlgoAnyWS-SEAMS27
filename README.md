# Install and lauch container
Docker is needed to run this artifact. You can install it at this [link](https://www.docker.com).

Once docker is installed, pull this repository and build the image using the following command (takes some time) </br>
`docker build . -t algoany:latest`

After building the image, launch a container with: </br>
`docker run -it -p 8888:8888 --mount type=bind,src=<GUROBI_LIC>,dst=/opt/gurobi/gurobi.lic algoany:latest` </br>
where `<GUROBI_LIC>` must be remplaced by the path to your Gurobi license (free for academics : [link](https://www.gurobi.com/academics)) (usualy /opt/gurobi/gurobi.lic). </br>
If you don't have a Gurobi license, simply run
`docker run -it -p 8888:8888 algoany:latest` </br>
The size of the image is 1.65GB. </br>
An option (in the notebook) is availlable to avoid all the experiments using Gurobi when running the experiments inside the container (it will allow only heuristics and CP, not ILP models nor VPSolver).

Then copy the url to access the Jupyter instance that is launched inside the container (the url should look like `http://127.0.0.1:8888/lab?token=<randomToken>`).

When inside the Jupyter instance, open `00-main.ipynb` and follow what is indicated.

The container needs an internet connexion to use Gurobi, due to the license. If you want to run some experiments, skip thoses with gurobi.

When you are done with Jupyter and the Docker container, do not forget to exit properly and kill the container (Ctrl-c in the terminal is used to stop the container (but can be run again using `docker start -a <name or hash of the container>`), `docker rm <name or hash of the container>` is used to totaly delete the container).
