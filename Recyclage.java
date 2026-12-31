/** Une liste de 10 000 robots sur un écran qui en montre 9 : combien de lignes faut-il fabriquer ? */
import java.util.*;
public class Recyclage {
    static int crees, remplis;
    static class Ligne { int position = -1; Ligne() { crees++; } void remplir(int p) { position = p; remplis++; } }
    /** On fait défiler de la première à la dernière ligne. */
    static void defiler(int total, int visibles, boolean recycler) {
        crees = remplis = 0; Deque<Ligne> ecran = new ArrayDeque<>(), reserve = new ArrayDeque<>();
        for (int p = 0; p < total; p++) {
            if (ecran.size() > visibles) { Ligne sortie = ecran.pollFirst(); if (recycler) reserve.add(sortie); }     // elle quitte l'écran par le haut
            Ligne l = reserve.isEmpty() ? new Ligne() : reserve.poll();                                              // onCreateViewHolder, seulement si la réserve est vide
            l.remplir(p); ecran.addLast(l);                                                                         // onBindViewHolder
        }
    }
    public static void main(String[] a) {
        for (boolean r : new boolean[]{false, true}) { defiler(10000, 9, r); System.out.printf("%-14s lignes fabriquées %6d   remplissages %6d%n", r ? "avec recyclage" : "sans recyclage", crees, remplis); }
        // Le piège : une ligne recyclée garde l'état de la précédente
        Set<Integer> coches = Set.of(2); boolean[] caseCochee = new boolean[10]; List<Integer> faux = new ArrayList<>();
        for (int p = 0; p < 40; p++) { int vue = p % 10; if (coches.contains(p)) caseCochee[vue] = true; if (caseCochee[vue] && !coches.contains(p)) faux.add(p); }
        System.out.println("seul le robot 2 est coché ; si l'on oublie de décocher, on voit aussi cochés : " + faux);
    }
}
