package primefinder;

import java.util.LinkedList;
import java.util.List;

public class PrimeFinderThread extends Thread {
    int a, b;
    private List<Integer> primes;
    private int awaitTime;
    private volatile int currentIndex;
    private volatile boolean terminadoCompletamente;
    private volatile boolean pausado;

    public PrimeFinderThread(int a, int b, int awaitTime) {
        super();
        this.primes = new LinkedList<>();
        this.a = a;
        this.b = b;
        this.awaitTime = awaitTime;
        this.currentIndex = a;
        this.terminadoCompletamente = false;
        this.pausado = false;
    }

    @Override
    public void run() {
        try {
            int contadorPrimos = 0;
            int i = a;

            while (i < b && !terminadoCompletamente) {
                long inicioTiempo = System.currentTimeMillis();
                long finTiempo = inicioTiempo + awaitTime;

                int primosEnEstaFase = 0;

                while (i < b && System.currentTimeMillis() < finTiempo && !terminadoCompletamente) {
                    currentIndex = i;
                    if (isPrime(i)) {
                        primes.add(i);
                        contadorPrimos++;
                        primosEnEstaFase++;
                        System.out.println(i);
                    }
                    i++;
                }

                System.out.println(Thread.currentThread().getName() + ": " + primosEnEstaFase + " primos");

                synchronized (this) {
                    while (pausado && !terminadoCompletamente) {
                        wait();
                    }
                }

                if (i >= b) {
                    terminadoCompletamente = true;
                    System.out.println(Thread.currentThread().getName() + ": COMPLETADO - " + contadorPrimos + " primos totales");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void reanudar() {
        synchronized (this) {
            pausado = false;
            notify();
        }
    }

    public void pausar() {
        pausado = true;
    }

    public boolean isTerminado() {
        return terminadoCompletamente;
    }

    public int getProgreso() {
        if (b == a) return 100;
        return (int)((currentIndex - a) * 100.0 / (b - a));
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    boolean isPrime(int n) {
        boolean ans;
        if (n > 2) {
            ans = n%2 != 0;
            for(int i = 3;ans && i*i <= n; i+=2 ) {
                ans = n % i != 0;
            }
        } else {
            ans = n == 2;
        }
        return ans;
    }

    public List<Integer> getPrimes() {
        return primes;
    }
}