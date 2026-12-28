package SistemaDeTransporte;

import java.io.*;
import java.util.*;

class Pasajero implements Serializable {
    String nombre, telefono, origen, destino, comentario;
    int subida, bajada;
    double precio;

    public Pasajero(String nombre, String telefono, int subida, int bajada, String origen, String destino, double precio, String comentario) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.subida = subida;
        this.bajada = bajada;
        this.origen = origen;
        this.destino = destino;
        this.precio = precio;
        this.comentario = comentario;
    }

    @Override
    public String toString() {
        String obs = comentario.isEmpty() ? "" : " | Nota: \"" + comentario + "\"";
        return nombre + " (" + telefono + ") | " + origen + " -> " + destino + " | Pagó: S/ " + precio + obs;
    }
}

class Viaje implements Serializable {
    String chofer, pin, fecha, hora;
    int capacidad;
    List<String> ruta;
    double[] preciosTramos;
    List<Pasajero> pasajeros = new ArrayList<>();
    List<String> reclamos = new ArrayList<>();

    public Viaje(String chofer, String pin, String fecha, String hora, int capacidad, List<String> ruta, double[] preciosTramos) {
        this.chofer = chofer;
        this.pin = pin;
        this.fecha = fecha;
        this.hora = hora;
        this.capacidad = capacidad;
        this.ruta = new ArrayList<>(ruta);
        this.preciosTramos = preciosTramos;
    }

    public int asientosLibres(int sub, int baj) {
        int maxOcupados = 0;
        for (int t = sub; t < baj; t++) {
            int ocupados = 0;
            for (Pasajero p : pasajeros) {
                if (p.subida <= t && p.bajada > t) ocupados++;
            }
            if (ocupados > maxOcupados) maxOcupados = ocupados;
        }
        return capacidad - maxOcupados;
    }

    public double calcularPrecio(int sub, int baj) {
        double suma = 0;
        for (int t = sub; t < baj; t++) {
            suma += preciosTramos[t];
        }
        return suma;
    }
}

public class sistemaTransport {
    static final String ARCHIVO = "datos_transporte.dat";
    static List<Viaje> viajes = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    static List<String> rutaIda = Arrays.asList("Pampas", "Reparticion", "Izcuchaca", "Huando", "Puente Palca", "Ayaccocha", "Huancavelica");
    static List<String> rutaVuelta = new ArrayList<>(rutaIda);

    public static void main(String[] args) {
        Collections.reverse(rutaVuelta);
        cargarDatos();

        int op;
        do {
            System.out.println("\n=== RUTA ANDINA - MOVILIDAD ===");
            System.out.println("1. Entrar como Pasajero");
            System.out.println("2. Entrar como Chofer");
            System.out.println("3. Salir");
            op = leerInt("Opción: ");

            switch (op) {
                case 1:
                    menuPasajero();
                    break;
                case 2:
                    menuChofer();
                    break;
                case 3:
                    System.out.println("Saliendo de Ruta Andina... ¡Hasta pronto!");
                    break;
                default:
                    System.out.println("[Error] Opción no válida.");
            }
        } while (op != 3);
    }

    // ---------------------------------------------------------
    // 1. MENÚ PASAJERO
    // ---------------------------------------------------------
    static void menuPasajero() {
        int op;
        do {
            System.out.println("\n--- MENÚ PASAJERO ---");
            System.out.println("1. Ver viajes, registrarme o enviar comentario/reclamo");
            System.out.println("2. Cancelar mi registro");
            System.out.println("3. Volver al menú principal");
            op = leerInt("Elija una opción: ");

            if (op == 1) {
                Viaje vPas = seleccionarViaje();
                if (vPas == null) continue;

                System.out.println("\nParaderos y tarifas por tramo:");
                for (int i = 0; i < vPas.ruta.size(); i++) {
                    String infoTramo = (i < vPas.preciosTramos.length) ? " (Tramo siguiente: S/ " + vPas.preciosTramos[i] + ")" : " (Fin de ruta)";
                    System.out.println((i + 1) + ". " + vPas.ruta.get(i) + infoTramo);
                }

                int sub = leerInt("Punto de SUBIDA: ") - 1;
                int baj = leerInt("Punto de BAJADA: ") - 1;

                if (sub < 0 || baj >= vPas.ruta.size() || sub >= baj) {
                    System.out.println("[Error] Tramo inválido.");
                    continue;
                }

                int libres = vPas.asientosLibres(sub, baj);
                double costo = vPas.calcularPrecio(sub, baj);
                System.out.println("\nResumen: " + vPas.ruta.get(sub) + " -> " + vPas.ruta.get(baj));
                System.out.println("Asientos libres: " + libres + " | Total a pagar: S/ " + costo);

                System.out.println("1. Registrarme en este viaje");
                System.out.println("2. Enviar comentario / petición al chofer");
                int accion = leerInt("Elija: ");

                if (accion == 1) {
                    if (libres <= 0) {
                        System.out.println("[Aviso] No hay asientos disponibles en ese tramo.");
                        continue;
                    }
                    String nom = leerTexto("Su nombre: ");
                    String tel = leerTexto("Su teléfono: ");
                    System.out.print("Comentario opcional para el chofer (Enter para omitir): ");
                    String nota = sc.nextLine().trim();

                    vPas.pasajeros.add(new Pasajero(nom, tel, sub, baj, vPas.ruta.get(sub), vPas.ruta.get(baj), costo, nota));
                    guardarDatos();
                    System.out.println("[¡Éxito!] Registro confirmado por S/ " + costo);
                } else if (accion == 2) {
                    String queja = leerTexto("Escriba su comentario o petición: ");
                    vPas.reclamos.add("[" + vPas.ruta.get(sub) + "->" + vPas.ruta.get(baj) + " | Cobraba S/ " + costo + "]: " + queja);
                    guardarDatos();
                    System.out.println("[OK] Su comentario fue enviado al chofer.");
                }
            } else if (op == 2) {
                Viaje vCanc = seleccionarViaje();
                if (vCanc == null) continue;
                String tel = leerTexto("Ingrese su teléfono registrado: ");
                if (vCanc.pasajeros.removeIf(p -> p.telefono.equals(tel))) {
                    guardarDatos();
                    System.out.println("[OK] Registro eliminado y asiento liberado.");
                } else {
                    System.out.println("[Error] Teléfono no encontrado.");
                }
            }
        } while (op != 3);
    }

    // ---------------------------------------------------------
    // 2. MENÚ CHOFER
    // ---------------------------------------------------------
    static void menuChofer() {
        int op;
        do {
            System.out.println("\n--- MENÚ CHOFER ---");
            System.out.println("1. Publicar viaje y fijar precios por tramo");
            System.out.println("2. Ver cuántos pasajeros tengo, reclamos y ajustar tarifas");
            System.out.println("3. Cancelar todo un viaje");
            System.out.println("4. Volver al menú principal");
            op = leerInt("Elija una opción: ");

            if (op == 1) {
                String chofer = leerTexto("Nombre del chofer: ");
                String pin = leerTexto("Cree un DNI/PIN de seguridad: ");
                String fecha = leerTexto("Fecha (Ej. 28/12/2026): ");
                String hora = leerTexto("Hora de salida: ");
                int cap = leerInt("Capacidad de asientos: ");
                while (cap <= 0) {
                    System.out.println("[Error] La capacidad debe ser mayor a 0.");
                    cap = leerInt("Capacidad de asientos: ");
                }
                int sent = leerInt("Sentido (1. Pampas -> Huancavelica | 2. Huancavelica -> Pampas): ");

                List<String> rutaElegida = (sent == 2) ? rutaVuelta : rutaIda;
                double[] precios = new double[rutaElegida.size() - 1];

                System.out.println("\n--- FIJAR PRECIO POR CADA TRAMO ---");
                for (int i = 0; i < precios.length; i++) {
                    precios[i] = leerDouble("Precio de " + rutaElegida.get(i) + " -> " + rutaElegida.get(i + 1) + " (S/): ");
                }

                viajes.add(new Viaje(chofer, pin, fecha, hora, cap, rutaElegida, precios));
                guardarDatos();
                System.out.println("[OK] Viaje y tarifario publicados correctamente.");

            } else if (op == 2) {
                Viaje vCond = seleccionarViaje();
                if (vCond == null) continue;
                if (!vCond.pin.equals(leerTexto("Ingrese su DNI/PIN: "))) {
                    System.out.println("[Error] DNI/PIN incorrecto.");
                    continue;
                }

                System.out.println("\n--- PASAJEROS DE " + vCond.chofer.toUpperCase() + " ---");
                System.out.println("Cantidad total de pasajeros registrados: " + vCond.pasajeros.size() + " (Capacidad: " + vCond.capacidad + ")");
                double total = 0;
                for (int i = 0; i < vCond.pasajeros.size(); i++) {
                    Pasajero p = vCond.pasajeros.get(i);
                    System.out.println((i + 1) + ". " + p);
                    total += p.precio;
                }
                if (vCond.pasajeros.isEmpty()) System.out.println("Sin pasajeros registrados aún.");
                System.out.println("Total recaudado: S/ " + total);

                if (!vCond.reclamos.isEmpty()) {
                    System.out.println("\n--- PETICIONES / RECLAMOS DE PASAJEROS ---");
                    for (String r : vCond.reclamos) System.out.println(" ! " + r);
                }

                System.out.println("\n¿Qué desea hacer con sus tarifas?");
                System.out.println("1. Bajar o modificar el precio de algún tramo");
                System.out.println("2. Mantener tarifas actuales y volver");
                int dec = leerInt("Elija: ");

                if (dec == 1) {
                    System.out.println("\nTarifario actual por tramo:");
                    for (int i = 0; i < vCond.preciosTramos.length; i++) {
                        System.out.println((i + 1) + ". " + vCond.ruta.get(i) + " -> " + vCond.ruta.get(i + 1) + ": S/ " + vCond.preciosTramos[i]);
                    }
                    int numTramo = leerInt("Elija el número del tramo a modificar: ") - 1;
                    if (numTramo >= 0 && numTramo < vCond.preciosTramos.length) {
                        vCond.preciosTramos[numTramo] = leerDouble("Nuevo precio para ese tramo (S/): ");
                        guardarDatos();
                        System.out.println("[OK] Tarifa actualizada para próximos pasajeros.");
                    } else {
                        System.out.println("[Error] Tramo inválido.");
                    }
                }

            } else if (op == 3) {
                Viaje vCanc = seleccionarViaje();
                if (vCanc == null) continue;
                if (vCanc.pin.equals(leerTexto("Ingrese DNI/PIN del chofer: "))) {
                    viajes.remove(vCanc);
                    guardarDatos();
                    System.out.println("[OK] Viaje cancelado.");
                } else {
                    System.out.println("[Error] DNI/PIN incorrecto.");
                }
            }
        } while (op != 4);
    }

    static Viaje seleccionarViaje() {
        if (viajes.isEmpty()) {
            System.out.println("[Aviso] No hay viajes registrados.");
            return null;
        }
        for (int i = 0; i < viajes.size(); i++) {
            Viaje v = viajes.get(i);
            double rutaCompleta = v.calcularPrecio(0, v.ruta.size() - 1);
            System.out.println((i + 1) + ". Chofer: " + v.chofer + " | " + v.ruta.get(0) + " -> " + v.ruta.get(v.ruta.size() - 1) +
                               " | " + v.fecha + " " + v.hora + " | Ruta completa: S/ " + rutaCompleta);
        }
        int idx = leerInt("Seleccione viaje: ") - 1;
        if (idx < 0 || idx >= viajes.size()) {
            System.out.println("[Error] Selección inválida.");
            return null;
        }
        return viajes.get(idx);
    }

    static int leerInt(String msg) {
        while (true) {
            System.out.print(msg);
            if (sc.hasNextInt()) { int n = sc.nextInt(); sc.nextLine(); return n; }
            System.out.println("[Error] Ingrese un número válido.");
            sc.nextLine();
        }
    }

    static double leerDouble(String msg) {
        while (true) {
            System.out.print(msg);
            if (sc.hasNextDouble()) {
                double n = sc.nextDouble();
                sc.nextLine();
                if (n >= 0) return n;
            } else {
                sc.nextLine();
            }
            System.out.println("[Error] Ingrese un monto válido (0 o mayor).");
        }
    }

    static String leerTexto(String msg) {
        while (true) {
            System.out.print(msg);
            String t = sc.nextLine().trim();
            if (!t.isEmpty()) return t;
            System.out.println("[Error] Campo obligatorio.");
        }
    }

    static void guardarDatos() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(ARCHIVO))) {
            out.writeObject(viajes);
        } catch (IOException e) { System.out.println("[Error al guardar: " + e.getMessage() + "]"); }
    }

    @SuppressWarnings("unchecked")
    static void cargarDatos() {
        File f = new File(ARCHIVO);
        if (!f.exists()) return;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            viajes = (List<Viaje>) in.readObject();
        } catch (Exception e) { viajes = new ArrayList<>(); }
    }
}