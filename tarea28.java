import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.ConnectException;
import java.util.Random;
import java.util.Scanner;

public class tarea28 {

    private static final String HOST = "localhost";
    private static final int PUERTO = 6666;

    public static void main(String[] args) {

        Scanner teclado = new Scanner(System.in);

        System.out.println("1. Servidor");
        System.out.println("2. Cliente");
        System.out.print("Elige: ");
        int opcion = teclado.nextInt();

        if (opcion == 1) {
            servidor();
        } else if (opcion == 2) {
            cliente();
        }
    }

    // SERVIDOR
    public static void servidor() {

        Random random = new Random();
        int numeroSecreto = random.nextInt(100) + 1;
        int intentos = 0;

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {

            System.out.println("Servidor esperando cliente...");

            try (Socket cliente = servidor.accept();
                 BufferedReader in = new BufferedReader(
                         new InputStreamReader(cliente.getInputStream()));
                 PrintWriter out = new PrintWriter(cliente.getOutputStream(), true)) {

                System.out.println("Cliente conectado.");

                String linea;

                while ((linea = in.readLine()) != null) {

                    if (linea.trim().equalsIgnoreCase("ADIOS")) {
                        out.println("OK Hasta luego");
                        break;
                    }

                    try {
                        int numero = Integer.parseInt(linea.trim());
                        intentos++;

                        if (numero < 1 || numero > 100) {
                            out.println("ERR Comando no válido");
                        } else if (numero < numeroSecreto) {
                            out.println("MAYOR");
                        } else if (numero > numeroSecreto) {
                            out.println("MENOR");
                        } else {
                            out.println("ACIERTO en " + intentos + " intentos");
                            break;
                        }

                    } catch (NumberFormatException e) {
                        out.println("ERR Comando no válido");
                    }
                }

                System.out.println("Fin de la partida.");

            } catch (IOException e) {
                System.out.println("El cliente se ha desconectado.");
            }

        } catch (IOException e) {
            System.out.println("Error en el servidor.");
        }
    }

    // CLIENTE
    public static void cliente() {

        try (Socket socket = new Socket(HOST, PUERTO);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner teclado = new Scanner(System.in)) {

            System.out.println("Conectado.");
            System.out.println("Adivina el número del 1 al 100.");

            while (true) {

                System.out.print("Número o ADIOS: ");
                String linea = teclado.nextLine();

                out.println(linea);

                String respuesta = in.readLine();

                if (respuesta == null) {
                    System.out.println("El servidor ha cerrado la conexión.");
                    break;
                }

                System.out.println(respuesta);

                if (respuesta.startsWith("ACIERTO") ||
                        respuesta.startsWith("OK")) {
                    break;
                }
            }

        } catch (ConnectException e) {
            System.out.println("No hay ningún servidor escuchando.");
        } catch (IOException e) {
            System.out.println("Se ha perdido la conexión.");
        }
    }
}