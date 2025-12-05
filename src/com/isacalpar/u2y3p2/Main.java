package com.isacalpar.u2y3p2;
import static com.isacalpar.Amico.*;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;
import java.io.File;

public class Main {
    public static ArrayList<String> columnas = new ArrayList<>();
    public static double [][] datos;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int opcion = 0;

        do {
            System.out.printf("\n\tESTADISTICA NUMÉRICA\n");
            System.out.printf("\t====================\n");
            System.out.print("1. Leer datos de fichero.\n");
            System.out.print("2. Parámetros centrales.\n");
            System.out.print("3. Parámetros de dispersión.\n");
            System.out.print("4. Distribuciones\n");
            System.out.print("5. Influencias.\n");
            System.out.print("6. Salir\n");
            System.out.printf("\n\tEscoja opción(1-6): ");

            try {
                opcion = sc.nextInt();
            } catch (Exception e) {
                opcion = 0;
                sc.nextLine();
            }

            switch (opcion) {
                case 1:
                    sc.nextLine();
                    System.out.println("LEER DATOS");
                    System.out.println("==========");
                    System.out.print("Fichero (.csv): ");
                    String fichero = sc.nextLine();

                    System.out.print("Separador de campos: ");
                    String sepStr = sc.nextLine();
                    char separador = (sepStr.length() > 0) ? sepStr.charAt(0) : ';';

                    System.out.print("Números ingleses como 3.14? (S/N): ");
                    boolean numIngleses = sc.nextLine().trim().toUpperCase().startsWith("S");

                    System.out.print("Tiene cabecera? (S/N): ");
                    boolean hayCabecera = sc.nextLine().trim().toUpperCase().startsWith("S");

                    boolean exito = leerCSV(fichero, separador, numIngleses, hayCabecera);

                    if (exito) {
                        int filasLeidas = datos[0].length;
                        System.out.println("\n" + filasLeidas + " filas y " + columnas.size() + " columnas leidas.\n");
                        for (int i = 0; i < columnas.size(); i++) {
                            System.out.print(columnas.get(i) + ": [");
                            int tope = Math.min(5, filasLeidas);
                            for (int j = 0; j < tope; j++) {
                                System.out.print(datos[i][j]);
                                if (j < tope - 1) System.out.print(", ");
                            }
                            System.out.println("]");
                        }
                    }
                    System.out.println("\nPulse ENTER para continuar...");
                    sc.nextLine();
                    break;

                case 2:
                    sc.nextLine();
                    System.out.println("PARÁMETROS CENTRALES");
                    System.out.println("====================");
                    System.out.print("Columna (nombre o número): ");
                    String entrada = sc.nextLine();
                    int indiceCol = buscarColumna(entrada);

                    if (indiceCol == -1) {
                        System.out.println("No existe la columna \"" + entrada + "\"");
                    } else {
                        double[] datosLimpios = copiaSoloNumeros(datos[indiceCol]);
                        java.util.Arrays.sort(datosLimpios);

                        int totalDatos = datos[indiceCol].length;
                        int nulos = totalDatos - datosLimpios.length;

                        System.out.println("Valores presentes: " + datosLimpios.length +
                                " (" + (datosLimpios.length * 100.0 / totalDatos) + "%)");
                        System.out.println("Valores ausentes: " + nulos +
                                " (" + (nulos * 100.0 / totalDatos) + "%)");

                        System.out.printf("Mínimo:       %.3f\n", minimo(datosLimpios));
                        System.out.printf("Percentil 25: %.3f\n", percentil(datosLimpios, 25));
                        System.out.printf("Mediana:      %.3f\n", mediana(datosLimpios));
                        System.out.printf("Media:        %.3f\n", media(datosLimpios));
                        System.out.printf("Percentil 75: %.3f\n", percentil(datosLimpios, 75));
                        System.out.printf("Máximo:       %.3f\n", maximo(datosLimpios));
                    }
                    System.out.println("Pulse ENTER para continuar...");
                    sc.nextLine();
                    break;

                case 3:
                    sc.nextLine();
                    System.out.println("PARÁMETROS DE DISPERSIÓN");
                    System.out.println("========================");
                    System.out.print("Nombre o posición de la columna: ");
                    String entradaDisp = sc.nextLine();
                    int idxDisp = buscarColumna(entradaDisp);

                    if (idxDisp == -1) {
                        System.out.println("No existe la columna \"" + entradaDisp + "\"");
                    } else {
                        double[] datosDisp = copiaSoloNumeros(datos[idxDisp]);
                        java.util.Arrays.sort(datosDisp);

                        double var = varianza(datosDisp);
                        double dev = desviacionTipica(datosDisp);
                        double q1 = percentil(datosDisp, 25);
                        double q3 = percentil(datosDisp, 75);
                        double iqr = q3 - q1;
                        double limiteBajo = q1 - 1.5 * iqr;
                        double limiteAlto = q3 + 1.5 * iqr;

                        System.out.printf("Varianza:\n%.3f\n", var);
                        System.out.printf("Desviación típica:\n%.3f\n", dev);
                        System.out.println("Datos anómalos:");
                        System.out.printf("Q1:\n%.3f\n", q1);
                        System.out.printf("Q3:\n%.3f\n", q3);
                        System.out.printf("IQR:\n%.3f\n", iqr);

                        System.out.printf("Por debajo de %.3f = Q1 - 1.5 IQR: [", limiteBajo);
                        boolean primero = true;
                        for (double x : datosDisp) {
                            if (x < limiteBajo) {
                                if (!primero) System.out.print(", ");
                                System.out.print(x);
                                primero = false;
                            }
                        }
                        System.out.println("]");

                        System.out.printf("Por encima de %.3f = Q3 + 1.5 IQR: [", limiteAlto);
                        primero = true;
                        for (double x : datosDisp) {
                            if (x > limiteAlto) {
                                if (!primero) System.out.print(", ");
                                System.out.print(x);
                                primero = false;
                            }
                        }
                        System.out.println("]");
                    }
                    System.out.println("\nPulse ENTER para continuar...");
                    sc.nextLine();
                    break;

                case 4:
                    sc.nextLine();
                    System.out.println("DISTRIBUCIONES");
                    System.out.println("==============");
                    System.out.print("Nombre o posición de la columna: ");
                    String entradaDist = sc.nextLine();
                    int idxDist = buscarColumna(entradaDist);

                    if (idxDist == -1) {
                        System.out.println("Columna no encontrada.");
                        System.out.println("Pulse ENTER para continuar...");
                        sc.nextLine();
                    } else {
                        double[] datosDist = copiaSoloNumeros(datos[idxDist]);
                        java.util.Arrays.sort(datosDist);
                        double[] histo = calcularHistograma(datosDist);

                        bp();
                        dibujarHistograma(histo, 5, 2, "Histograma de " + columnas.get(idxDist));

                        double m = media(datosDist);
                        double s = desviacionTipica(datosDist);
                        double g1 = asimetriaHorizontal(datosDist, m, s);
                        double g2 = asimetriaVertical(datosDist, m, s);
                        double jb = jarqueBera(datosDist.length, g1, g2);

                        System.out.println();

                        String tipoG1 = (g1 > 0) ? "Cola a la derecha" : "Cola a la izquierda";
                        if (Math.abs(g1) < 0.01) tipoG1 = "Simétrica";
                        System.out.printf("Asimetría horizontal: %.4f (%s)\n", g1, tipoG1);

                        String tipoG2 = "Mesocúrtica";
                        if (g2 > 0) tipoG2 = "Leptocúrtica: Picos altos";
                        if (g2 < 0) tipoG2 = "Platicúrtica: Picos bajos";
                        System.out.printf("Asimetría vertical:   %.4f (%s)\n", g2, tipoG2);

                        boolean esNormal = (jb <= 5.991);
                        System.out.printf("JB = %.4f con un 95%% de seguridad %s tienen una distribución normal\n",
                                jb, (esNormal ? "SÍ" : "NO"));

                        System.out.println("\nPulse ENTER para continuar...");
                        sc.nextLine();
                        bp();
                    }
                    break;

                case 5:
                    sc.nextLine();
                    System.out.println("INFLUENCIAS");
                    System.out.println("===========");
                    int nCols = columnas.size();

                    double[][] matrizCorr = new double[nCols][nCols];
                    System.out.println("Calculando correlaciones...");

                    for (int i = 0; i < nCols; i++) {
                        for (int j = i; j < nCols; j++) {
                            if (i == j) {
                                matrizCorr[i][j] = 1.0;
                            } else {
                                double[] col1 = copiaSoloNumeros(datos[i]);
                                double[] col2 = copiaSoloNumeros(datos[j]);
                                double r = correlacion(col1, col2);
                                matrizCorr[i][j] = r;
                                matrizCorr[j][i] = r;
                            }
                        }
                    }

                    bp();
                    dibujarInfluencias(matrizCorr);

                    cursorXY(1, 20 + nCols);
                    System.out.println("\nPulse ENTER para continuar...");
                    sc.nextLine();
                    bp();
                    break;

                case 6:
                    System.out.println("Saliendo del programa...");
                    break;
            }
        } while (opcion != 6);
    }

    public static boolean leerCSV(String fichero, char sepCampos, boolean numIngleses, boolean hayCabecera){
        try {
            File f = new java.io.File(fichero);
            Scanner sc = new Scanner(f);
            if (numIngleses){
                sc.useLocale(Locale.ENGLISH);
            }else{
                sc.useLocale(Locale.FRENCH);
            }
            columnas.clear();
            String primeraLineaDeDatos = "";
            if (sc.hasNextLine()) {
                String linea = sc.nextLine();
                String[] trozos = linea.split(String.valueOf(sepCampos));

                if (hayCabecera) {
                    for (String t : trozos) {
                        columnas.add(t.trim());
                    }
                    if (sc.hasNextLine()) {
                        primeraLineaDeDatos = sc.nextLine();
                    }
                } else {
                    primeraLineaDeDatos = linea;
                    for (int i = 0; i < trozos.length; i++) {
                        columnas.add("x" + i);
                    }
                }
            }
            datos = new double[columnas.size()][100];
            int nFila = 0;

            if (!primeraLineaDeDatos.isEmpty()){
                procesarLinea(primeraLineaDeDatos, sepCampos, nFila);
                nFila ++;
            }
            while(sc.hasNextLine()) {
                if (nFila >= datos[0].length) {
                    ampliarMatriz();
                }
                String linea = sc.nextLine();
                procesarLinea(linea, sepCampos, nFila);
                nFila++;
            }
            recortarMatriz(nFila);
            eliminarColumnasVacias(nFila);
            sc.close();
            return true;
        }catch (Exception e){
            System.out.println("Error leyendo fichero: " + e.getMessage());
            return false;
        }
    }

    private static void ampliarMatriz(){
        for (int i = 0; i < datos.length; i++){
            datos[i] = java.util.Arrays.copyOf(datos[i], datos[i].length + 100);
        }
    }

    private static void recortarMatriz(int filasReales){
        for (int i = 0; i < datos.length; i++){
            datos[i] = java.util.Arrays.copyOf(datos[i], filasReales);
        }
    }

    private static void procesarLinea(String linea, char sep, int nFila){
        String[] valores = linea.split(String.valueOf(sep));
        for (int i = 0; i < columnas.size(); i++) {
            try {
                if (i < valores.length) {
                    datos[i][nFila] = Double.parseDouble(valores[i].trim());
                } else {
                    datos[i][nFila] = Double.NaN;
                }
            } catch (NumberFormatException e) {
                datos[i][nFila] = Double.NaN;
            }
        }
    }

    private static void eliminarColumnasVacias(int filasReales) {
        ArrayList<String> nombresValidos = new ArrayList<>();
        ArrayList<double[]> datosValidos = new ArrayList<>();
        for (int i = 0; i < datos.length; i++) {
            boolean esTodoBasura = true;
            for (int j = 0; j < filasReales; j++) {
                if (!Double.isNaN(datos[i][j])) {
                    esTodoBasura = false;
                    break;
                }
            }
            if (!esTodoBasura) {
                nombresValidos.add(columnas.get(i));
                datosValidos.add(datos[i]);
            }
        }
        columnas = nombresValidos;
        datos = datosValidos.toArray(new double[0][0]);
    }

    private static double[] copiaSoloNumeros(double[] columnaCompleta){
        int contador = 0;
        for(double valor : columnaCompleta){
            if (!Double.isNaN(valor)){
                contador++;
            }
        }
        double[] limpios = new double[contador];
        int indice = 0;
        for (double valor : columnaCompleta){
            if(!Double.isNaN(valor)){
                limpios[indice] = valor;
                indice ++;
            }
        }
        return limpios;
    }

    private static int buscarColumna(String entrada){
        try{
            int indice = Integer.parseInt(entrada);
            if(indice >= 0 && indice < columnas.size()){
                return indice;
            }
        }catch (NumberFormatException e){ }

        for (int i = 0; i < columnas.size(); i++){
            if(columnas.get(i).equalsIgnoreCase(entrada)){
                return i;
            }
        }
        return -1;
    }

    private static double media(double[] datos){
        double suma = 0;
        for(double valor : datos){
            suma += valor;
        }
        return suma / datos.length;
    }

    private static double minimo(double[] datosOrdenados){
        return datosOrdenados[0];
    }

    private static double maximo(double[] datosOrdenados){
        return datosOrdenados[datosOrdenados.length - 1];
    }

    private static double percentil(double [] datosOrdenados, int p){
        double posicion = datosOrdenados.length * p / 100.0;
        if(posicion == (int) posicion){
            int i = (int) posicion;
            if (i == 0) return datosOrdenados[0];
            return (datosOrdenados[i - 1] + datosOrdenados[i]) / 2.0;
        }else {
            int i = (int) posicion;
            return datosOrdenados[i];
        }
    }

    private static double mediana(double[] datosOrdenados){
        return percentil(datosOrdenados, 50);
    }

    private static double varianza(double[] datos) {
        double m = media(datos);
        double sumaDistancias = 0;
        for (double x : datos) {
            sumaDistancias += Math.pow(x - m, 2);
        }
        return sumaDistancias / datos.length;
    }

    private static double desviacionTipica(double[] datos) {
        return Math.sqrt(varianza(datos));
    }

    private static double[] calcularHistograma(double[] datosLimpios) {
        double min = minimo(datosLimpios);
        double max = maximo(datosLimpios);
        int N_CUBOS = 10;
        double tamaCubo = (max - min) / N_CUBOS;

        double[] porcentajes = new double[N_CUBOS];

        for (double dato : datosLimpios) {
            int indice = (int) ((dato - min) / tamaCubo);
            if (indice >= N_CUBOS) indice = N_CUBOS - 1;
            porcentajes[indice]++;
        }
        for (int i = 0; i < porcentajes.length; i++) {
            porcentajes[i] = (porcentajes[i] / datosLimpios.length) * 100;
        }
        return porcentajes;
    }

    private static double asimetriaHorizontal(double[] datos, double media, double desviacion) {
        double n = datos.length;
        double suma = 0;
        for (double x : datos) {
            suma += Math.pow((x - media) / desviacion, 3);
        }
        return (n / ((n - 1) * (n - 2))) * suma;
    }

    private static double asimetriaVertical(double[] datos, double media, double desviacion) {
        double n = datos.length;
        double suma = 0;
        for (double x : datos) {
            suma += Math.pow((x - media) / desviacion, 4);
        }
        double parte1 = (n * (n + 1)) / ((n - 1) * (n - 2) * (n - 3));
        double parte2 = (3 * Math.pow(n - 1, 2)) / ((n - 2) * (n - 3));
        return (parte1 * suma) - parte2;
    }

    private static double jarqueBera(double n, double g1, double g2) {
        return (n / 6.0) * (Math.pow(g1, 2) + (Math.pow(g2, 2) / 4.0));
    }

    private static double covarianza(double[] x, double[] y) {
        int n = Math.min(x.length, y.length);
        double mediaX = media(x);
        double mediaY = media(y);
        double suma = 0;
        for (int i = 0; i < n; i++) {
            suma += (x[i] - mediaX) * (y[i] - mediaY);
        }
        return suma / n;
    }

    private static double correlacion(double[] x, double[] y) {
        double cov = covarianza(x, y);
        double desvX = desviacionTipica(x);
        double desvY = desviacionTipica(y);
        if (desvX == 0 || desvY == 0) return 0;
        double r = cov / (desvX * desvY);
        return Math.abs(r);
    }

    private static void caja(int px, int py, int ancho, int alto) {
        fondo(BLANCO_CLARO);
        texto(NEGRO);

        for (int i = 0; i < alto; i++) {
            cursorXY(px, py + i);
            for (int j = 0; j < ancho; j++) System.out.print(" ");
        }

        cursorXY(px, py); System.out.print("\u250C");
        for(int i=0; i < ancho - 2; i++) System.out.print("\u2500");
        System.out.print("\u2510");

        for (int i = 1; i < alto - 1; i++) {
            cursorXY(px, py + i); System.out.print("\u2502");
            cursorXY(px + ancho - 1, py + i); System.out.print("\u2502");
        }

        cursorXY(px, py + alto - 1); System.out.print("\u2514");
        for(int i=0; i < ancho - 2; i++) System.out.print("\u2500");
        System.out.print("\u2518");

        normal();
    }

    private static void dibujarHistograma(double[] porcentajes, int posX, int posY, String titulo) {
        int ANCHO_GRAFICO = 50;
        int ALTO_GRAFICO = 20;
        int ALTO_BARRAS = ALTO_GRAFICO - 4;

        double maxPorcentaje = 0;
        for (double p : porcentajes) if (p > maxPorcentaje) maxPorcentaje = p;
        if (maxPorcentaje == 0) maxPorcentaje = 1;

        double escala = ALTO_BARRAS / maxPorcentaje;

        caja(posX, posY, ANCHO_GRAFICO, ALTO_GRAFICO);

        cursorXY(posX + 2, posY + 1);
        texto(ROJO); negrita(true);
        System.out.print(titulo);
        normal();

        int cursorX = posX + 2;
        int baseY = posY + ALTO_GRAFICO - 2;

        fondo(BLANCO_CLARO);

        for (double p : porcentajes) {
            int altura = (int) (p * escala);
            if (altura == 0 && p > 0) altura = 1;

            for (int i = 0; i < altura; i++) {
                cursorXY(cursorX, baseY - i);
                fondo(AZUL);
                System.out.print("   ");
            }
            cursorX += 4;
        }
        normal();
        cursorXY(1, posY + ALTO_GRAFICO + 2);
    }

    private static void dibujarInfluencias(double[][] matrizCorr) {
        int dim = matrizCorr.length;
        int startX = 10;
        int startY = 4;

        cursorXY(startX - 8, startY);
        System.out.print("ESCALA");
        for (int i = 0; i <= 10; i++) {
            double val = i / 10.0;
            int g_b = (int) (255 - (val * 255));
            cursorXY(startX - 8, startY + 1 + i);
            fondo(255, g_b, g_b);
            texto(NEGRO);
            System.out.printf(" %.1f ", val);
            normal();
        }

        cursorXY(startX, startY - 1);
        for (int i = 0; i < dim; i++) System.out.printf(" %d  ", i);

        for (int i = 0; i < dim; i++) {
            cursorXY(startX - 2, startY + i);
            System.out.print(i);

            for (int j = 0; j < dim; j++) {
                double r = matrizCorr[i][j];
                int gb = (int) (255 - (r * 255));
                cursorXY(startX + (j * 4), startY + i);
                fondo(255, gb, gb);
                System.out.print("   ");
            }
            normal();
        }

        int leyendaX = startX + (dim * 4) + 5;
        cursorXY(leyendaX, startY);
        System.out.print("Columnas:");
        for (int i = 0; i < columnas.size(); i++) {
            cursorXY(leyendaX, startY + 1 + i);
            System.out.print(i + " " + columnas.get(i));
        }
    }
}

