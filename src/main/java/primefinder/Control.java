/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package primefinder;

import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;

public class Control extends Thread {
    private final static int NTHREADS = 3;
    private final static int MAXVALUE = 30000000;
    private final static int TMILISECONDS = 5000;

    private final int NDATA = MAXVALUE / NTHREADS;
    private PrimeFinderThread pft[];
    private AtomicInteger threadsEnBarrera;
    private volatile boolean esperandoEnter;
    private Scanner scanner;

    private Control() {
        super();
        this.pft = new PrimeFinderThread[NTHREADS];
        this.threadsEnBarrera = new AtomicInteger(0);
        this.esperandoEnter = false;
        this.scanner = new Scanner(System.in);

        int i;
        for(i = 0; i < NTHREADS - 1; i++) {
            pft[i] = new PrimeFinderThread(i*NDATA, (i+1)*NDATA);
        }
        pft[i] = new PrimeFinderThread(i*NDATA, MAXVALUE + 1);
    }

    public static Control newControl() {
        return new Control();
    }

    @Override
    public void run() {
        for(int i = 0; i < NTHREADS; i++) {
            final int idx = i;
            Thread wrapper = new Thread(() -> {
                while(!pft[idx].termino() && !Thread.currentThread().isInterrupted()) {
                    if(!pft[idx].isAlive()) {
                        pft[idx].start();
                    }

                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        break;
                    }

                    if(esperandoEnter) {
                        threadsEnBarrera.incrementAndGet();
                        while(esperandoEnter && !Thread.currentThread().isInterrupted()) {
                            Thread.sleep(100);
                        }
                        threadsEnBarrera.decrementAndGet();
                    }
                }
            });
            wrapper.start();
        }

        while(true) {
            try {
                Thread.sleep(TMILISECONDS);

                esperandoEnter = true;

                while(threadsEnBarrera.get() < NTHREADS) {
                    Thread.sleep(100);
                }

                System.out.println("Presiona Enter para continuar...");
                scanner.nextLine();

                esperandoEnter = false;

                Thread.sleep(1000);

            } catch (InterruptedException e) {
                break;
            }
        }

        scanner.close();
    }
}