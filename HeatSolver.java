/*  HeatSolver.java  -------------------------------------------------------
 *  Liest Parameter aus "config.properties" und schreibt das Ergebnis in
 *  "output.csv".  Die Gleichung lautet ∂T/∂t = α·∂²T/∂x².
 * ----------------------------------------------------------------------- */
import java.io.*;
import java.util.*;

public class HeatSolver {

    // Parameter (Standardwerte, werden ggf. aus Datei überschrieben)
    private double alpha = 1.0e-4;   // Wärmeleitkoeffizient
    private double L      = 1.0;    // Stablänge [m]
    private double T0     = 100.0;  // Anfangstemperatur im Innern
    private double TL     = 0.0;    // Randwert x=L
    private double TR     = 0.0;    // Randwert x=0
    private int    Nx     = 51;     // Gitterpunkte inkl. Grenzen
    private double dt     = 0.01;   // Zeitschritt [s]
    private double tEnd   = 10.0;   // Simulationsende [s]

    private double[] T;             // Temperaturfeld

    public static void main(String[] args) throws Exception {
        new HeatSolver().run();
    }

    private void run() throws IOException {
        loadConfig();                     // 1. Parameter einlesen
        initField();                      // 2. Anfangszustand setzen
        solve();                          // 3. Zeitintegration
        writeOutput();                    // 4. Ergebnis exportieren
    }

    /* ---------- 1. Konfigurationsdatei  ----------------------------------- */
    private void loadConfig() throws IOException {
        Properties p = new Properties();
        try (FileReader r = new FileReader("config.properties")) {
            p.load(r);
        }
        alpha = Double.parseDouble(p.getProperty("alpha",  Double.toString(alpha)));
        L     = Double.parseDouble(p.getProperty("L",      Double.toString(L)));
        T0    = Double.parseDouble(p.getProperty("T0",     Double.toString(T0)));
        TL    = Double.parseDouble(p.getProperty("TL",     Double.toString(TL)));
        TR    = Double.parseDouble(p.getProperty("TR",     Double.toString(TR)));
        Nx    = Integer.parseInt(p.getProperty("Nx",        Integer.toString(Nx)));
        dt    = Double.parseDouble(p.getProperty("dt",     Double.toString(dt)));
        tEnd  = Double.parseDouble(p.getProperty("tEnd",   Double.toString(tEnd)));
    }

    /* ---------- 2. Initialisierung ---------------------------------------- */
    private void initField() {
        T = new double[Nx];
        // lineare Interpolation zwischen den Randwerten, Innenbereich = T0
        for (int i = 0; i < Nx; i++) {
            double x = i * L / (Nx - 1);
            T[i] = (i == 0) ? TR : (i == Nx - 1) ? TL : T0;
        }
    }

    /* ---------- 3. Explizites Euler‑Schema -------------------------------- */
    private void solve() {
        double dx = L / (Nx - 1);
        double r  = alpha * dt / (dx * dx);   // Stabilitätsparameter (r ≤ 0.5)

        if (r > 0.5) System.err.println("WARNUNG: r = " + r + " > 0.5 → Instabil!");

        double[] Tnew = new double[Nx];
        for (double t = 0; t < tEnd; t += dt) {
            // Randbedingungen erhalten
            Tnew[0]      = TR;
            Tnew[Nx - 1] = TL;
            // Innenpunkte
            for (int i = 1; i < Nx - 1; i++) {
                Tnew[i] = T[i] + r * (T[i - 1] - 2.0 * T[i] + T[i + 1]);
            }
            // Zeitschritt übernehmen
            System.arraycopy(Tnew, 0, T, 0, Nx);
        }
    }

    /* ---------- 4. Ausgabe in CSV ---------------------------------------- */
    private void writeOutput() throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter("output.csv"))) {
            pw.println("x,T");
            double dx = L / (Nx - 1);
            for (int i = 0; i < Nx; i++) {
                pw.printf(Locale.US, "%.6f,%.6f%n", i * dx, T[i]);
            }
        }
    }
}