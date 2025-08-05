/**
 *
 * @author Panait Claudia-Alexandra
 */
import java.io.*;//pt lucru cu fisiere
//pt colectii
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ManagerListaAsteptare {
    private static ManagerListaAsteptare instance = new ManagerListaAsteptare();//gestioneaza toate listele de asteptare
    private Map<String, List<Beneficiar>> listeAsteptare;//cheia este centrul si valoarea este beneficiarul care astepta
    //constrcutor
    public ManagerListaAsteptare() {//initializeaza listeAsteptare cu un HashMap gol
        this.listeAsteptare = new HashMap<>();
    }
    public static ManagerListaAsteptare getInstance() {//Se folosește pentru a nu crea mai multe obiecte ManagerListaAsteptare
        //are acces la singura instanta creata la inceputul clasei
        return instance;
    }
    public void adaugaBeneficiar(String numeCentru, Beneficiar b) {
        listeAsteptare.putIfAbsent(numeCentru, new ArrayList<>());//daca centrul nu exista,il adauga intr-o lista goala
        listeAsteptare.get(numeCentru).add(b);//il adauga pe lista de asteptare la centru respectiv
    }

    public void stergeBeneficiar(String numeCentru, String cnp) {//sterge beneficiarul dupa cnp
        List<Beneficiar> lista = listeAsteptare.get(numeCentru);
        if (lista != null)//daca exista beneficiari
            lista.removeIf(b -> b.getPersoana().getCNP().equals(cnp));
    }
    public void incarcaDinFisier(String numeFisier) {
        listeAsteptare.clear();//curata lista curenta
        File f = new File(numeFisier);//incarca un fisier
        if (!f.exists()) return;//daca fisierul nu exista se opreste

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linie;
            while ((linie = br.readLine()) != null) {//pt fiecare linie din tabel
                String[] parti = linie.split(";");//; operator de separare
                if (parti.length >= 4) {//imparte linia
                    String nume = parti[0].trim();
                    String prenume = parti[1].trim();
                    String cnp = parti[2].trim();
                    String centru = parti[3].trim();

                    Beneficiar b = new Beneficiar(nume, prenume, cnp, null);//creaza benefuciarul si il adauga
                    adaugaBeneficiar(centru, b);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    //Returnează toate cheile din mapă (adică toate centrele care au o listă de așteptare)
    public List<String> getCentre() {
        return new ArrayList<>(listeAsteptare.keySet());
    }
    //verifica daca un cnp este il lista
    public boolean esteInLista(String numeCentru, String cnp) {
        List<Beneficiar> lista = listeAsteptare.get(numeCentru);//preia lista din numele centrului
        if (lista == null) return false;//daca lista este goala
        return lista.stream().anyMatch(b -> b.getPersoana().getCNP().equals(cnp));//daca cel putin unu corespunde
    }
    //Scrie în fișier toți beneficiarii din toate centrele, câte unul pe linie:
    public void salveazaInFisier(String numeFisier) {
        try (PrintWriter pw = new PrintWriter(numeFisier)) {
            for (String centru : listeAsteptare.keySet()) {
                for (Beneficiar b : listeAsteptare.get(centru)) {
                    pw.println(b.getPersoana().getNume() + ";" +
                            b.getPersoana().getPrenume() + ";" +
                            b.getPersoana().getCNP() + ";" +
                            centru);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
