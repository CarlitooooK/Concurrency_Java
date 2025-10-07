package com.mycompany.proyectopcyp;

import static com.mycompany.proyectopcyp.TipoSimulacion.PRODUCTOR_CONSUMIDOR;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ProyectoPCyP extends JFrame {

    private JPanel izquierdo;
    private PanelDibujo derecho;
    private List<Nodo> nodos = new ArrayList<>();
    private List<Conexion> conexiones = new ArrayList<>();
    private ManejoArchivos archivos;
    private ManejoMenus menu;
    private ManejoMouse mouse;
    private TipoSimulacion problemaActual = null;

    public ProyectoPCyP() {
        setSize(1700, 1700);
        setTitle("Proyecto Programación Concurrente y Paralela Otoño 2025");
        setLayout(null);
    
        archivos = new ManejoArchivos(this, nodos, conexiones);
        menu = new ManejoMenus(archivos, this);
    
        setJMenuBar(menu.getMenuBar());

        // Configuración del panel izquierdo para las simulaciones        
        izquierdo = new JPanel();
        izquierdo.setBackground(Color.WHITE);
        izquierdo.setBounds(0, 0, 840, 1700);
        izquierdo.setLayout(null); 
        add(izquierdo);
        
        // Configuración del panel derecho para el editor de grafos
        derecho = new PanelDibujo(nodos, conexiones);
        derecho.setBackground(Color.WHITE);
        derecho.setBounds(850, 0,850, 1700);
        add(derecho);
    
        mouse = new ManejoMouse(nodos, conexiones, derecho);
        derecho.addMouseListener(mouse);
        derecho.addMouseMotionListener(mouse);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                if (archivos.cerrarAplicacion()) {
                    System.exit(0);
                }
            }
        });
    }

    //Guarda el problema que se acaba de seleccionar. 
    public void setProblemaActual(TipoSimulacion tipo) {
        this.problemaActual = tipo;
    }

    //Inicia la versión con Mutex del problema que esté activo.    
    public void aplicarMutexAlProblemaActual() {
        if (problemaActual == null) {
            JOptionPane.showMessageDialog(this, "Primero selecciona un problema del menú 'Problemas'.");
            return;
        }

        if (!archivos.nuevoArchivo()) {
            return; 
        }
        refreshPanelDerecho();
    
        switch (problemaActual) {
            case PRODUCTOR_CONSUMIDOR -> iniciarSimulacion(TipoSimulacion.PRODUCTOR_CONSUMIDOR_MUTEX);
            case FILOSOFOS -> iniciarSimulacion(TipoSimulacion.FILOSOFOS_MUTEX);
            case BARBERO -> iniciarSimulacion(TipoSimulacion.BARBERO_MUTEX);
            case TACOS -> iniciarSimulacion(TipoSimulacion.TACOS_MUTEX);
            case LECTORES_ESCRITORES->iniciarSimulacion(TipoSimulacion.LECTORES_ESCRITORES_MUTEX);
     
        }
    }
    
    public void aplicarSemaforoAlProblemaActual() {
    if (problemaActual == null) {
        JOptionPane.showMessageDialog(this, "Primero selecciona un problema del menú 'Problemas'.");
        return;
    }

    if (!archivos.nuevoArchivo()) {
        return;
    }
    refreshPanelDerecho();

    switch (problemaActual) {
        case PRODUCTOR_CONSUMIDOR -> iniciarSimulacion(TipoSimulacion.PRODUCTOR_CONSUMIDOR_SEMAFORO);
        case FILOSOFOS -> iniciarSimulacion(TipoSimulacion.FILOSOFOS_SEMAFORO);
        case BARBERO -> iniciarSimulacion(TipoSimulacion.BARBERO_SEMAFORO);
        case TACOS -> iniciarSimulacion(TipoSimulacion.TACOS_SEMAFORO);
        case LECTORES_ESCRITORES -> iniciarSimulacion(TipoSimulacion.LECTORES_ESCRITORES_SEMAFORO);
    }
}

    
    

    //Se ejecuta la simulación correspondiente al tipo recibido.    
    public void iniciarSimulacion(TipoSimulacion tipo) {
        izquierdo.removeAll();
        izquierdo.setLayout(null); 

        JPanel panelDeSimulacion = null;

        switch (tipo) {
            case PRODUCTOR_CONSUMIDOR -> {
                Tanque tanquePC = new Tanque();
                final TanqueAgua panelAguaPC = new TanqueAgua(tanquePC, tipo);
                panelDeSimulacion = panelAguaPC;
                // Lanza hilos sin Mutex
                new Thread(() -> {
                    try { 
                        while (true) { 
                            tanquePC.llenarSinMutex(); 
                            panelAguaPC.repaint(); 
                            Thread.sleep(500+(long)(Math.random()*1000)); 
                        } 
                    }
                    catch (Exception e) { 
                        e.printStackTrace(); 
                    }
                }, "Productor-Inseguro").start();
                new Thread(() -> {
                    try { 
                        while (true) { 
                            tanquePC.vaciarSinMutex(); 
                            panelAguaPC.repaint(); 
                            Thread.sleep(500+(long)(Math.random()*1000)); 
                        } 
                    }
                    catch (Exception e) { 
                        e.printStackTrace(); 
                    }
                }, "Consumidor-Inseguro").start();
            }
            
            //Versión con Mutex
            case PRODUCTOR_CONSUMIDOR_MUTEX -> {
                Tanque tanqueMutex = new Tanque();
                TanqueAgua panelAguaMutex = new TanqueAgua(tanqueMutex, tipo);
                panelDeSimulacion = panelAguaMutex;
                new Thread(new Productor(tanqueMutex, panelAguaMutex), "Productor-Seguro").start();
                new Thread(new Consumidor(tanqueMutex, panelAguaMutex), "Consumidor-Seguro").start();
            }

            case FILOSOFOS, FILOSOFOS_MUTEX -> {
                final int NUM_FILOSOFOS = 5;
                List<Filosofo> listaFilosofos = new ArrayList<>();
                TenedorInterface[] tenedores = new TenedorInterface[NUM_FILOSOFOS];
                boolean esSeguro = (tipo==TipoSimulacion.FILOSOFOS_MUTEX);

                if (esSeguro) {
                    tenedores = new Tenedor[NUM_FILOSOFOS];
                    for (int i = 0; i < NUM_FILOSOFOS; i++) 
                        ((Tenedor[])tenedores)[i] = new Tenedor();
                } else {
                    tenedores = new TenedorSinMutex[NUM_FILOSOFOS];
                    for (int i = 0; i < NUM_FILOSOFOS; i++) 
                        ((TenedorSinMutex[])tenedores)[i] = new TenedorSinMutex();
                }
                
                PanelFilosofos panelFilosofos = new PanelFilosofos(listaFilosofos, tenedores, tipo);
                
                for (int i = 0; i < NUM_FILOSOFOS; i++) {
                    TenedorInterface izq, der;
                    if (tipo == TipoSimulacion.FILOSOFOS_MUTEX) {
                        izq = ((Tenedor[])tenedores)[i];
                        der = ((Tenedor[])tenedores)[(i + 1) % NUM_FILOSOFOS];
                    } else {
                        izq = ((TenedorSinMutex[])tenedores)[i];
                        der = ((TenedorSinMutex[])tenedores)[(i + 1) % NUM_FILOSOFOS];
                    }
                    Filosofo f = new Filosofo(i + 1, izq, der, panelFilosofos);
                    listaFilosofos.add(f);
                    new Thread(f, "Filósofo-" + (i + 1)).start();
                }
                panelDeSimulacion = panelFilosofos;
            }
            
            case BARBERO -> {
                
                final int NUM_SILLAS_INSEGURO = 4;
                final BarberiaSinMutex barberiaInsegura = new BarberiaSinMutex(NUM_SILLAS_INSEGURO);
                final PanelBarbero panelInseguro = new PanelBarbero(null, barberiaInsegura, tipo);
                panelDeSimulacion = panelInseguro;

                new Thread(() -> {
                    try {
                        while (!barberiaInsegura.hayClientesEsperando()) {
                            panelInseguro.setEstadoBarbero(EstadoBarberia.DURMIENDO);
                            panelInseguro.repaint();
                            Thread.sleep(100);
                        }

                        barberiaInsegura.atenderProximoCliente();

                        while (true) {
                            panelInseguro.setEstadoBarbero(EstadoBarberia.CORTANDO);
                            panelInseguro.repaint();
                            Thread.sleep(1000); 
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }, "Barbero-Atascado").start();

                new Thread(() -> {
                    try {
                        Thread.sleep(3000);
                        while (true) {
                            if (barberiaInsegura.haySillasLibres()) {
                                barberiaInsegura.clienteSeSienta();
                            }
                            panelInseguro.repaint();
                            Thread.sleep((long) (Math.random() * 1000));
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }, "Generador-Inseguro").start();
            }

            case BARBERO_MUTEX -> {
                
                final int NUM_SILLAS_SEGURO = 4;
                Barberia barberiaSegura = new Barberia(NUM_SILLAS_SEGURO);
                List<Cliente> listaClientes = Collections.synchronizedList(new ArrayList<>());
                PanelBarbero panelSeguro = new PanelBarbero(listaClientes, barberiaSegura, tipo);
                Barbero barberoObj = new Barbero(barberiaSegura, panelSeguro);
                panelSeguro.setBarbero(barberoObj);

                GeneradorCliente generador = new GeneradorCliente(barberiaSegura, listaClientes, panelSeguro);
                new Thread(barberoObj, "Barbero").start();
                new Thread(generador, "GeneradorDeClientes").start();

                panelDeSimulacion = panelSeguro;
            }
            
            case TACOS -> {
                
                Plancha plancha = new Plancha();
                List<Object> taqueros = new ArrayList<>();
                PanelTacos panelTacos = new PanelTacos(plancha, taqueros, tipo);
                
                Taquero taqueroTortilla = new Taquero(IngredienteTaco.TORTILLA, plancha, panelTacos);
                Taquero taqueroCarne = new Taquero(IngredienteTaco.CARNE, plancha, panelTacos);
                Taquero taqueroSalsa = new Taquero(IngredienteTaco.SALSA, plancha, panelTacos);
                taqueros.add(taqueroTortilla);
                taqueros.add(taqueroCarne);
                taqueros.add(taqueroSalsa);
                
                new Thread(new Ayudante(plancha, panelTacos), "Ayudante").start();
                new Thread(taqueroTortilla, "Taquero-TORTILLA").start();
                new Thread(taqueroCarne, "Taquero-CARNE").start();
                new Thread(taqueroSalsa, "Taquero-SALSA").start();
                
                panelDeSimulacion = panelTacos;
            }

            case TACOS_MUTEX -> {
                
                PlanchaSegura planchaSegura = new PlanchaSegura();
                List<Object> taquerosSeguros = new ArrayList<>();
                PanelTacos panelTacosSeguro = new PanelTacos(planchaSegura, taquerosSeguros, tipo);

                TaqueroSeguro t1 = new TaqueroSeguro(IngredienteTaco.TORTILLA, planchaSegura, panelTacosSeguro);
                TaqueroSeguro t2 = new TaqueroSeguro(IngredienteTaco.CARNE, planchaSegura, panelTacosSeguro);
                TaqueroSeguro t3 = new TaqueroSeguro(IngredienteTaco.SALSA, planchaSegura, panelTacosSeguro);
                taquerosSeguros.add(t1);
                taquerosSeguros.add(t2);
                taquerosSeguros.add(t3);

                new Thread(new AyudanteSeguro(planchaSegura, panelTacosSeguro), "Ayudante-Seguro").start();
                new Thread(t1, "Taquero-Seguro-TORTILLA").start();
                new Thread(t2, "Taquero-Seguro-CARNE").start();
                new Thread(t3, "Taquero-Seguro-SALSA").start();

                panelDeSimulacion = panelTacosSeguro;
            }
            
            case LECTORES_ESCRITORES, LECTORES_ESCRITORES_MUTEX -> {
                Pizarra pizarra = new Pizarra();            
                List<Lector> lectores = new ArrayList<>();
                List<Escritor> escritores = new ArrayList<>();
                boolean esSeguro = (tipo == TipoSimulacion.LECTORES_ESCRITORES_MUTEX);

                PanelLectoresEscritores panel = new PanelLectoresEscritores(pizarra, lectores, escritores, tipo);

                for (int i = 0; i < 3; i++) {
                    Lector l = new Lector(i + 1, pizarra, panel, esSeguro);
                    lectores.add(l);
                    new Thread(l, "Lector-" + (i + 1)).start();
                }

                for (int i = 0; i < 2; i++) {
                    Escritor e = new Escritor(i + 1, pizarra, panel, esSeguro);
                    escritores.add(e);
                    new Thread(e, "Escritor-" + (i + 1)).start();
                }

                panelDeSimulacion = panel;
            }
            case PRODUCTOR_CONSUMIDOR_SEMAFORO -> {
                TanqueSemaforo tanqueSem = new TanqueSemaforo();
                TanqueAgua panelAguaSem = new TanqueAgua(tanqueSem, tipo);
                panelDeSimulacion = panelAguaSem;

                new Thread(new ProductorSemaforo(tanqueSem, panelAguaSem), "Productor-Semaforo").start();
                new Thread(new ConsumidorSemaforo(tanqueSem, panelAguaSem), "Consumidor-Semaforo").start();
            }
            case FILOSOFOS_SEMAFORO -> {
                final int NUM_FILOSOFOS = 5;
                List<Filosofo> listaFilosofos = new ArrayList<>();

                // Creamos los tenedores con semáforos
                TenedorSemaforo[] tenedores = new TenedorSemaforo[NUM_FILOSOFOS];
                for (int i = 0; i < NUM_FILOSOFOS; i++) {
                    tenedores[i] = new TenedorSemaforo();
                }

                PanelFilosofos panelFilosofos = new PanelFilosofos(listaFilosofos, tenedores, tipo);

                for (int i = 0; i < NUM_FILOSOFOS; i++) {
                    TenedorInterface izq = tenedores[i];
                    TenedorInterface der = tenedores[(i + 1) % NUM_FILOSOFOS];
                    Filosofo f = new Filosofo(i + 1, izq, der, panelFilosofos);
                    listaFilosofos.add(f);
                    new Thread(f, "Filósofo-" + (i + 1)).start();
                }

                panelDeSimulacion = panelFilosofos;
            }
            case BARBERO_SEMAFORO -> {
                final int NUM_SILLAS = 4;
                BarberiaSemaforo barberiaSem = new BarberiaSemaforo(NUM_SILLAS);
                List<Cliente> listaClientesSem = java.util.Collections.synchronizedList(new java.util.ArrayList<>());
                PanelBarbero panelSem = new PanelBarbero(listaClientesSem, barberiaSem, tipo);

                BarberoSemaforo barberoSem = new BarberoSemaforo(barberiaSem, panelSem);
                panelSem.setBarbero(null); // No usamos la clase Barbero original
                panelSem.setEstadoBarbero(EstadoBarberia.DURMIENDO);

                GeneradorClienteSemaforo generadorSem = new GeneradorClienteSemaforo(barberiaSem, listaClientesSem, panelSem);

                new Thread(barberoSem, "Barbero-Semaforo").start();
                new Thread(generadorSem, "GeneradorCliente-Semaforo").start();

                panelDeSimulacion = panelSem;
            }




        }
        
        if (panelDeSimulacion != null) {
            panelDeSimulacion.setBounds(0, 0, 420, 700);
            izquierdo.add(panelDeSimulacion);
        }

        izquierdo.revalidate();
        izquierdo.repaint();
    }
    
    public void refreshPanelDerecho() {
        if (derecho != null) {
            derecho.repaint();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ProyectoPCyP fr = new ProyectoPCyP();
            fr.setVisible(true);
        });
    }
}