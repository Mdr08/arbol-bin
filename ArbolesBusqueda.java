import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Arbol 1 (letras)  -> la busqueda recorre IN ORDER
 * Arbol 2 (numeros) -> la busqueda recorre POST ORDER
 * Arbol 3 (letras)  -> la busqueda recorre PREORDER
 */
public class ArbolesBusqueda {

    // Nodo generico
    static class Nodo<T extends Comparable<T>> {
        T dato;
        Nodo<T> izq, der;

        Nodo(T dato) {
            this.dato = dato;
        }
    }

    // Arbol binario de busqueda generico
    static class ArbolBST<T extends Comparable<T>> {
        Nodo<T> raiz;

        // Insercion BST normal
        void insertar(T dato) {
            raiz = insertar(raiz, dato);
        }

        private Nodo<T> insertar(Nodo<T> nodo, T dato) {
            if (nodo == null) return new Nodo<>(dato);
            if (dato.compareTo(nodo.dato) < 0) nodo.izq = insertar(nodo.izq, dato);
            else if (dato.compareTo(nodo.dato) > 0) nodo.der = insertar(nodo.der, dato);
            return nodo;
        }

        // ------------------ BUSQUEDAS CON RECORRIDO ------------------

        // IN ORDER: izquierda, raiz, derecha
        boolean buscarInOrder(Nodo<T> nodo, T buscado, List<T> visitados) {
            if (nodo == null) return false;
            if (buscarInOrder(nodo.izq, buscado, visitados)) return true;
            visitados.add(nodo.dato);
            if (nodo.dato.compareTo(buscado) == 0) return true;
            return buscarInOrder(nodo.der, buscado, visitados);
        }

        // POST ORDER: izquierda, derecha, raiz
        boolean buscarPostOrder(Nodo<T> nodo, T buscado, List<T> visitados) {
            if (nodo == null) return false;
            if (buscarPostOrder(nodo.izq, buscado, visitados)) return true;
            if (buscarPostOrder(nodo.der, buscado, visitados)) return true;
            visitados.add(nodo.dato);
            return nodo.dato.compareTo(buscado) == 0;
        }

        // PREORDER: raiz, izquierda, derecha
        boolean buscarPreOrder(Nodo<T> nodo, T buscado, List<T> visitados) {
            if (nodo == null) return false;
            visitados.add(nodo.dato);
            if (nodo.dato.compareTo(buscado) == 0) return true;
            if (buscarPreOrder(nodo.izq, buscado, visitados)) return true;
            return buscarPreOrder(nodo.der, buscado, visitados);
        }

        // ------------------ RECORRIDOS COMPLETOS ------------------
        void inOrder(Nodo<T> n, List<T> r) {
            if (n == null) return;
            inOrder(n.izq, r);
            r.add(n.dato);
            inOrder(n.der, r);
        }

        void postOrder(Nodo<T> n, List<T> r) {
            if (n == null) return;
            postOrder(n.izq, r);
            postOrder(n.der, r);
            r.add(n.dato);
        }

        void preOrder(Nodo<T> n, List<T> r) {
            if (n == null) return;
            r.add(n.dato);
            preOrder(n.izq, r);
            preOrder(n.der, r);
        }

        // ------------------ DIBUJO DEL ARBOL ------------------

        private static final int ANCHO_CELDA = 4;

        int altura(Nodo<T> n) {
            if (n == null) return 0;
            return 1 + Math.max(altura(n.izq), altura(n.der));
        }

        int contar(Nodo<T> n) {
            if (n == null) return 0;
            return 1 + contar(n.izq) + contar(n.der);
        }

        void imprimirVertical() {
            if (raiz == null) return;
            int filas = altura(raiz) * 2 - 1;
            int columnas = contar(raiz) * ANCHO_CELDA + ANCHO_CELDA;
            char[][] lienzo = new char[filas][columnas];
            for (char[] f : lienzo) java.util.Arrays.fill(f, ' ');

            dibujar(raiz, 0, new int[]{0}, lienzo);

            for (char[] f : lienzo) {
                System.out.println(new String(f).replaceAll("\\s+$", ""));
            }
        }

        // Devuelve la columna donde quedo dibujado el nodo
        private int dibujar(Nodo<T> n, int fila, int[] contador, char[][] lienzo) {
            int colIzq = -1, colDer = -1;

            if (n.izq != null) colIzq = dibujar(n.izq, fila + 2, contador, lienzo);

            int col = contador[0]++ * ANCHO_CELDA;
            String texto = String.valueOf(n.dato);
            for (int i = 0; i < texto.length(); i++) lienzo[fila][col + i] = texto.charAt(i);

            if (n.der != null) colDer = dibujar(n.der, fila + 2, contador, lienzo);

            // Linea que une al nodo con sus hijos
            int f = fila + 1;
            if (colIzq >= 0) {
                lienzo[f][colIzq] = '.';
                for (int c = colIzq + 1; c < col; c++) lienzo[f][c] = '-';
            }
            if (colDer >= 0) {
                lienzo[f][colDer] = '.';
                for (int c = col + 1; c < colDer; c++) lienzo[f][c] = '-';
            }
            if (colIzq >= 0 || colDer >= 0) lienzo[f][col] = '+';

            return col;
        }
    }

    // Construccion de los arboles 

    static ArbolBST<Character> crearArbol1() {
        ArbolBST<Character> a = new ArbolBST<>();
        // Forma: raiz con 2 hijos; el izq tiene 2 hijos, el der solo hijo izq...
        for (char c : new char[]{'F', 'D', 'B', 'A', 'C', 'E', 'R', 'G'}) a.insertar(c);
        return a;
    }

    static ArbolBST<Integer> crearArbol2() {
        ArbolBST<Integer> a = new ArbolBST<>();
        int[] datos = {10, 5, 3, 1, 4, 7, 8, 15, 12, 11, 13, 18, 20};
        for (int d : datos) a.insertar(d);
        return a;
    }

    static ArbolBST<Character> crearArbol3() {
        ArbolBST<Character> a = new ArbolBST<>();
        for (char c : new char[]{'G', 'C', 'B', 'A', 'E', 'D', 'F', 'H', 'J', 'I', 'K'}) a.insertar(c);
        return a;
    }

    // Utilidades de impresion

    static <T extends Comparable<T>> void mostrarArbol(String titulo, ArbolBST<T> a, String orden) {
        List<T> in = new ArrayList<>(), post = new ArrayList<>(), pre = new ArrayList<>();
        a.inOrder(a.raiz, in);
        a.postOrder(a.raiz, post);
        a.preOrder(a.raiz, pre);

        System.out.println("\n=== " + titulo + " (busqueda en " + orden + ") ===");
        a.imprimirVertical();
        System.out.println("In order  : " + in);
        System.out.println("Post order: " + post);
        System.out.println("Preorder  : " + pre);
    }

    static <T extends Comparable<T>> void resultado(boolean ok, T buscado, List<T> visitados) {
        System.out.println("Nodos visitados: " + visitados);
        if (ok) System.out.println("Elemento " + buscado + " ENCONTRADO (visito " + visitados.size() + " nodos).");
        else System.out.println("Elemento " + buscado + " NO existe en el arbol.");
    }

    // Main
    
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        ArbolBST<Character> arbol1 = crearArbol1();
        ArbolBST<Integer> arbol2 = crearArbol2();
        ArbolBST<Character> arbol3 = crearArbol3();

        int opcion;
        do {
            System.out.println("\n========= ARBOLES BINARIOS DE BUSQUEDA =========");
            System.out.println("1. Arbol 1 (letras)  - busqueda IN ORDER");
            System.out.println("2. Arbol 2 (numeros) - busqueda POST ORDER");
            System.out.println("3. Arbol 3 (letras)  - busqueda PREORDER");
            System.out.println("0. Salir");
            System.out.print("Elige una opcion: ");
            String linea = sc.nextLine().trim();
            try {
                opcion = Integer.parseInt(linea);
            } catch (NumberFormatException e) {
                opcion = -1;
            }

            switch (opcion) {
                case 1: {
                    mostrarArbol("ARBOL 1", arbol1, "IN ORDER");
                    Character b = leerLetra(sc);
                    if (b == null) break;
                    List<Character> v = new ArrayList<>();
                    boolean ok = arbol1.buscarInOrder(arbol1.raiz, b, v);
                    resultado(ok, b, v);
                    break;
                }
                case 2: {
                    mostrarArbol("ARBOL 2", arbol2, "POST ORDER");
                    System.out.print("Numero a buscar: ");
                    try {
                        int b = Integer.parseInt(sc.nextLine().trim());
                        List<Integer> v = new ArrayList<>();
                        boolean ok = arbol2.buscarPostOrder(arbol2.raiz, b, v);
                        resultado(ok, b, v);
                    } catch (NumberFormatException e) {
                        System.out.println("Eso no es un numero valido.");
                    }
                    break;
                }
                case 3: {
                    mostrarArbol("ARBOL 3", arbol3, "PREORDER");
                    Character b = leerLetra(sc);
                    if (b == null) break;
                    List<Character> v = new ArrayList<>();
                    boolean ok = arbol3.buscarPreOrder(arbol3.raiz, b, v);
                    resultado(ok, b, v);
                    break;
                }
                case 0:
                    System.out.println("Hasta luego.");
                    break;
                default:
                    System.out.println("Opcion invalida.");
            }
        } while (opcion != 0);

        sc.close();
    }

    static Character leerLetra(Scanner sc) {
        System.out.print("Letra a buscar: ");
        String s = sc.nextLine().trim().toUpperCase();
        if (s.length() != 1 || !Character.isLetter(s.charAt(0))) {
            System.out.println("Escribe una sola letra.");
            return null;
        }
        return s.charAt(0);
    }
}