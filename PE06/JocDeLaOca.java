import java.util.Scanner;

public class JocDeLaOca {

    // Array per guardar les oques
    static final int[] oques = { 5, 9, 14, 18, 23, 27, 32, 36, 41, 45, 50, 54, 59 };

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        boolean joc = true;
    

        // Demanem noms
        String[] noms = nomJugadors(sc);
        int jugadors = noms.length;

        // Array per guardar últimes tirades
        int[] resultats = new int[jugadors];

        // Array per guardar les posicions
        int[] posicions = new int[jugadors];

        // Array per guardar els torns de la presó
        int[] tornsPreso = new int[jugadors];

        // Array per guardar els torns de la fonda
        int[] tornsFonda = new int[jugadors];

        // Array per guardar si un jugador cau al pou i els torns d'aquest
        int[] tornsPou = new int[jugadors];

        // Decidim qui comença
        int torn = calcularPrimerTorn(noms);

        // Bucle principal del joc
        while (joc == true) {
        
        System.out.println("-----------------------------------------------------");
            System.out.println(" Torn del jugador " + noms[torn]);

            // Això detectarà si el jugador està a la posició 52 i li afegirà 2 torns (els
            // quals estarà a la presó).

            // Cada cop que passi un torn, el perdrà i es restarà al valor del "tornsPresó"

            // Quan sigui 0, no es complirà aquest if i, per tant, sortirà de la presó.

            if (tornsPreso[torn] > 0) {
                System.out.println(noms[torn] + " està a la presó. Perd torn ");
                tornsPreso[torn]--;
                torn = (torn + 1) % jugadors;
                continue; // Això fa que torni a l'inici del while
            }

            // Això farà un filtre el qual mirarà si està al pou i, o li restarà un torn del
            // pou (en cas de ser la primera) o el treurà del pou (si es el 2n torn)
            if (tornsPou[torn] > 0) {
                System.out.println(noms[torn] + " està al pou. Perd torn ");
                tornsPou[torn]--;

                if (tornsPou[torn] == 0) {
                    System.out.println(noms[torn] + " surt del pou ");
                }

                torn = (torn + 1) % jugadors;
                continue;
            }

            if (tornsFonda[torn] > 0) {
                System.out.println(noms[torn] + " està a la fonda. Perd torn");
                tornsFonda[torn]--;

                if (tornsFonda[torn] == 0) {
                    System.out.println(noms[torn] + " surt de la fonda ");
                }
                torn = (torn + 1) % jugadors;
                continue;

                
            }

            // Això el que fa és que si el jugador cau a una casella on ha de tornar a
            // tirar, rebrà un true i, si no ha de tornar a tirar, rebrà un false.
            boolean repeteix = metodeJoc(sc, joc, resultats, torn, posicions, tornsPreso, tornsPou, noms, tornsFonda);

            //Aquí el programa verifica si la posició és el 63 i, en cas de que sigui, converteix la variable "joc" a fals sortint així del bucle principal.
            if (posicions[torn] == 63) {
                joc = false;
                continue; //En aquest cas, el continue ens serveix per saltar-nos tot el codi restant (ja que no volem que es segueixi tirant)
            }

            if (!repeteix) {
                torn++;
                if (torn == jugadors) {
                    torn = 0;
                }
            }
        }

        sc.close();
    }

    // Mètode per demanar noms
    static String[] nomJugadors(Scanner sc) {

        int jugadors;
        do {
            System.out.print("Introdueix quants jugadors volen participar (2-4): ");
            jugadors = sc.nextInt();
        } while (jugadors < 2 || jugadors > 4);

        String[] noms = new String[jugadors];
        sc.nextLine();

        for (int i = 0; i < jugadors; i++) {
            System.out.print("Nom del jugador " + (i + 1) + ": ");
            noms[i] = sc.nextLine();
        }

        System.out.println("== JUGADORS REGISTRATS AMB ÈXIT ==");
        return noms;
    }

    // Mètode per calcular el primer torn
    static int calcularPrimerTorn(String[] noms) {

        int[] resultats = new int[noms.length];

        System.out.println(" Tirem els daus per decidir qui comença:");

        for (int i = 0; i < noms.length; i++) {
            int dau1 = (int) (Math.random() * 6) + 1;
            int dau2 = (int) (Math.random() * 6) + 1;
            resultats[i] = dau1 + dau2;

            System.out.println(noms[i] + " ha tret " + resultats[i]);
        }

        int torn = 0;
        int mesAlt = resultats[0];

        for (int i = 1; i < resultats.length; i++) {
            if (resultats[i] > mesAlt) {
                mesAlt = resultats[i];
                torn = i;
            }
        }

        System.out.println("Comença el jugador " + noms[torn]);
        return torn;
    }

    // MÈTODE PER JUGAR UN TORN
    static boolean metodeJoc(Scanner sc, boolean joc, int[] resultats, int torn, int[] posicions, int[] tornsPreso,
            int[] tornsPou, String[] noms, int[] tornsFonda) {

        System.out.print("Vols utilitzar 1 o 2 daus? ");
        int quantitatDaus = sc.nextInt();

        int dau1 = (int) (Math.random() * 6) + 1;
        int dau2 = 0;

        if (quantitatDaus == 2) {
            dau2 = (int) (Math.random() * 6) + 1;
        }

        int suma = dau1 + dau2;
        resultats[torn] = suma;

        // Moure el jugador
        posicions[torn] += suma;

        System.out.println("Has tret " + suma);
        System.out.println("Nova posició: " + posicions[torn]);

        // Comprovació oca
        if (esOca(posicions[torn])) {
            System.out.println("De oca a oca y tiro porque me toca!");
            posicions[torn] = seguentOca(posicions[torn]);
            System.out.println("Saltes a la casella " + posicions[torn]);
            return true;

        } else {
            switch (posicions[torn]) {
                case 6:
                    System.out.println("De puente a puente y tiro porque me lleva la corriente!");
                    posicions[torn] = 12;
                    return true;
                case 12:
                    System.out.println("De puente a puente y tiro porque me lleva la corriente!");
                    posicions[torn] = 6;
                    return true;
                case 52:
                    System.out.println("Has caigut a la presó! Perds 2 torns");
                    tornsPreso[torn] = 2; // Això son els torns que perds de presó els quals els aniran disminuïnt
                    return false;
                case 31:
                    System.out.println("Has caigut al pou!");

                    // Alliberem qualsevol jugador que estigui al pou abans
                    for (int i = 0; i < tornsPou.length; i++) {
                        if (i != torn && tornsPou[i] > 0) {
                            System.out.println(noms[i] + " surt del pou!");
                            tornsPou[i] = 0;
                        }
                    }

                    // Ara el jugador actual entra al pou
                    tornsPou[torn] = 2;
                    System.out.println("Quedes al pou durant 2 torns.");
                    return false;

                case 19:
                    System.out.println("Has caigut a la fonda!");
                    tornsFonda[torn] = 1;
                    return false;
                case 42:
                    System.out.println("Has caigut al laberint! Tornes a la casella 39");
                    posicions[torn] = 39;
                    return false;
                case 26:
                    // No se si he entès del tot l'explicació dels daus (jo de petit sempre hi he
                    // jugat de diferent manera)
                    // Jo sempre feia que quan caus als daus, vas a la seguent i tires un altre cop.
                    // Aquí ho he programat de tal manera que si caus als daus i treus o un 3 o un
                    // 6, avances a la seguent casella de daus
                    System.out.println("Has caigut als daus 3-6! De dado a dado y tiro porque me ha tocado");
                    int dauDados = (int) (Math.random() * 6) + 1;
                    System.out.println("Has tirat els daus i t'ha tocat un " + dauDados);
                    if (dauDados == 3 || dauDados == 6) {
                        System.out.println("Avances fins a la casella 53! ");
                        posicions[torn] = 53;
                    } else {
                        System.out.println("Has tret un " + dauDados + " per tant, et quedes a la casella 26.");
                    }
                    return false;
                case 53:
                    // Aquest igual, no se si ho he programat com demanaves, ja que jo jugo diferent
                    // :)
                    System.out.println("Has caigut als daus 4-5! De dado a dado y tiro porque me ha tocado");
                    dauDados = (int) (Math.random() * 6) + 1;
                    System.out.println("Has tirat els daus i t'ha tocat un " + dauDados);
                    if (dauDados == 4 || dauDados == 6) {
                        System.out.println("Retrocedeixes fins a la casella 26! ");
                        posicions[torn] = 26;
                    } else {
                        System.out.println("Has tret un " + dauDados + " per tant, et quedes a la casella 53.");
                    }
                    return false;

                case 58:
                    System.out.println("Has caigut a la mort! Torna a començar");
                    posicions[torn] = 0;
                    return false;
                case 63:
                    System.out.println("Has arribat al jardí de la oca! Has guanyat!");
                    return false;
                default:
                    // Aquí posarem la mecànica de rebotar (en cas que et passis de la casella
                    // final)
                    if (posicions[torn] > 63) {
                        int excedent = posicions[torn] - 63;
                        posicions[torn] = 63 - excedent;
                        System.out.println(
                                "Has superat la casella 63, per tant, rebotes a la casella " + posicions[torn]);
                        return false;
                    }
                    break;
            }
        }
        sc.nextLine();
        System.out.println("Prem ENTER per continuar...");
        sc.nextLine();
        return false;
    }

    static boolean esOca(int posicio) {
        for (int oca : oques) {
            if (posicio == oca) {
                return true;
            }
        }
        return false;
    }

    static int seguentOca(int posicio) {
        for (int i = 0; i < oques.length; i++) {
            int oca = oques[i];
            if (oca > posicio) {
                return oca;
            }
        }
        return posicio;
    }
}
