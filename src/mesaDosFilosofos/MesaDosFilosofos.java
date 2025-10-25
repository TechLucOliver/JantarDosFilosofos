package mesaDosFilosofos;

import java.util.Random;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class MesaDosFilosofos {
    
    private static final int NUM_FILOSOFOS = 5;

    private static Semaphore[] garfos = new Semaphore[NUM_FILOSOFOS];

    private static Semaphore limite = new Semaphore(NUM_FILOSOFOS - 1);
    
    private static Random random = new Random();
    
    private static boolean rodando = true;
    
    static class Filosofo extends Thread {
    	
        private int id;
        private int vezesComeu;
        private int vezesFilosofou;

        public Filosofo(int id) {
            this.id = id;
            this.vezesComeu = 0;
            this.vezesFilosofou = 0;
        }
        
        @Override
        public void run() {
            while (rodando) {
                try {
                    filosofando();
                    if(pegarGarfos()) {
                        comer();
                        liberarGarfos();
                    }
                    if (Filosofo.this.vezesComeu > 10) {
						rodando = false;
					}
                } catch (InterruptedException e) {
                	System.out.println("As threads foram interrompidas!");
                	                   
                }
            }
            exibeInformacoes();
        }
        
        private void exibeInformacoes() {
        	System.out.println("\nO filosofo "+ id +" filosofou "+ vezesFilosofou +" vezes. \nO filosofo "+ id +" comeu "+vezesComeu+" vezes.\n");
        }
        
        private void filosofando() throws InterruptedException {
        	int tempoFilosofando = random.nextInt(2000) + 1000;
            System.out.println("Filósofo " + id + " está filosofando.");
            Thread.sleep(tempoFilosofando);
            Filosofo.this.vezesFilosofou++;
        }
        
        private boolean pegarGarfos() throws InterruptedException {
        	limite.acquire();        

            garfos[id].acquire();
            System.out.println("Filósofo " + id + " pegou o garfo da esquerda (" + id + ").");
            
            boolean pegouDireita = garfos[(id + 1) % NUM_FILOSOFOS].tryAcquire(2000, TimeUnit.MILLISECONDS);
            if (pegouDireita) {
                System.out.println("Filósofo " + id + " pegou o garfo da direita (" + (id + 1) % NUM_FILOSOFOS + ").");
                return true;
            } else {
                garfos[id].release();
                
                System.out.println("Filósofo " + id + " não conseguiu pegar o garfo da direita (" +(id + 1) % NUM_FILOSOFOS+") e largou o garfo da esquerda (" + id + ").");

                limite.release();
                
                return false;
            }
        }

        private void comer() throws InterruptedException {
        	int tempoComendo = random.nextInt(2000) + 1000; 
        	System.out.println("Filósofo " + id + " está comendo.");
            Thread.sleep(tempoComendo);
            Filosofo.this.vezesComeu++;
        }

        private void liberarGarfos() {
        	garfos[id].release();

            System.out.println("Filósofo " + id + " liberou o garfo da esquerda (" + id + ").");           

            garfos[(id + 1) % NUM_FILOSOFOS].release();

            System.out.println("Filósofo " + id + " liberou o garfo da direita (" + (id + 1) % NUM_FILOSOFOS + ").");                   

            limite.release();
        }
    }

    public static void main(String[] args) {
        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            garfos[i] = new Semaphore(1);
        }
        
        Filosofo[] filosofos = new Filosofo[NUM_FILOSOFOS];

        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            filosofos[i] = new Filosofo(i);
            filosofos[i].start();
        }      
    }
}