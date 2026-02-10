package primefinder;

import java.util.Scanner;

public class Control extends Thread {
    private final static int NTHREADS = 3;
    private final static int MAXVALUE = 30000000;
    private final static int TMILISECONDS = 3;

    private final int NDATA = MAXVALUE / NTHREADS;
    private PrimeFinderThread pft[];
    private Scanner scanner;
    private boolean todosTerminados;

    private Control() {
        super();
        this.scanner = new Scanner(System.in);
        this.todosTerminados = false;

        this.pft = new PrimeFinderThread[NTHREADS];
        int i;
        for(i = 0; i < NTHREADS - 1; i++) {
            pft[i] = new PrimeFinderThread(i * NDATA, (i + 1) * NDATA, TMILISECONDS);
            pft[i].setName("Hilo-" + i);
        }
        pft[i] = new PrimeFinderThread(i * NDATA, MAXVALUE + 1, TMILISECONDS);
        pft[i].setName("Hilo-" + i);
    }

    public static Control newControl() {
        return new Control();
    }

    @Override
    public void run() {
        System.out.println("Iniciando " + NTHREADS + " hilos...");

        for(int i = 0; i < NTHREADS; i++) {
            pft[i].start();
        }

        int fase = 1;

        while (!todosTerminados) {
            try {
                Thread.sleep(TMILISECONDS);

                for (int j = 0; j < NTHREADS; j++) {
                    pft[j].pausar();
                }

                Thread.sleep(100);

                System.out.println("\n=== FASE " + fase + " ===");

                int hilosVivos = 0;
                int totalPrimos = 0;
                int hilosTerminados = 0;

                for(int j = 0; j < NTHREADS; j++) {
                    int primosHilo = pft[j].getPrimes().size();
                    totalPrimos += primosHilo;

                    if (pft[j].isAlive()) {
                        hilosVivos++;
                    }

                    if (pft[j].isTerminado()) {
                        hilosTerminados++;
                    }

                    int progreso = pft[j].getProgreso();
                    System.out.println(pft[j].getName() + ": " + primosHilo +
                            " primos (" + progreso + "% completado)" +
                            (pft[j].isTerminado() ? " [TERMINADO]" : ""));
                }

                System.out.println("Total: " + totalPrimos + " primos");
                System.out.println("Hilos vivos: " + hilosVivos);
                System.out.println("Hilos terminados: " + hilosTerminados);

                if (hilosTerminados == NTHREADS) {
                    System.out.println("Todos los hilos han terminado.");
                    todosTerminados = true;
                } else {
                    System.out.println("\nPresione ENTER para continuar...");
                    scanner.nextLine();

                    System.out.println("Continuando...");
                    for (int j = 0; j < NTHREADS; j++) {
                        if (!pft[j].isTerminado()) {
                            pft[j].reanudar();
                        }
                    }

                    fase++;
                }

            } catch (Exception e) {
                e.printStackTrace();
                todosTerminados = true;
            }
        }

        for(int i = 0; i < NTHREADS; i++) {
            try {
                if (pft[i].isAlive()) {
                    if (!pft[i].isTerminado()) {
                        pft[i].reanudar();
                    }
                    pft[i].join();
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        System.out.println("\n=== COMPLETADO ===");
        int totalFinal = 0;
        for(int i = 0; i < NTHREADS; i++) {
            int primosHilo = pft[i].getPrimes().size();
            totalFinal += primosHilo;
            System.out.println("Hilo " + i + " total: " + primosHilo + " primos");
        }
        System.out.println("TOTAL FINAL: " + totalFinal + " números primos");

        scanner.close();
    }
}