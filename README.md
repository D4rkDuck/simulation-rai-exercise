**HeatSolver – 1‑D heat equation solver (Java)**

**Summary**  
`HeatSolver` reads physical and numerical parameters from a `config.properties` file, solves the one‑dimensional heat conduction equation  
\[
\frac{\partial T}{\partial t}= \alpha \,\frac{\partial^2 T}{\partial x^2}
\]  
with an explicit Euler scheme, and writes the final temperature profile to `output.csv`.

**How to run**

1. Place `HeatSolver.java` and a `config.properties` (example below) in the same directory.
2. Compile: `javac HeatSolver.java`.
3. Execute: `java HeatSolver`.

**Configuration (example)**
```properties
alpha=1.0e-4
L=1.0
T0=100.0
TL=0.0
TR=0.0
Nx=51
dt=0.01
tEnd=10.0
```  

**Expected output**  
`output.csv` contains two columns (`x,T`) with the spatial coordinate and the temperature at the final simulation time (`t = tEnd`). The file can be visualised with any CSV‑compatible plot tool (e.g., Python matplotlib, Excel).