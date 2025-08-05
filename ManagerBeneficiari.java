import java.util.*;
import java.io.*;
import javax.swing.*;
/**
 *
 * @author Panait Claudia-Alexandra
 */
public class ManagerBeneficiari {

    /// Lista de beneficiari ai utilizatorului curent
    /// Pattern Singleton per utilizator: fiecare utilizator are propria instanță ManagerBeneficiari gestionată
    private ArrayList<Beneficiar> beneficiari;

    private String fisier;

    /// Map ce reține instanțele ManagerBeneficiari pentru fiecare utilizator (Singleton per utilizator)
    private static Map<String, ManagerBeneficiari> instante = new HashMap<>();

    /// Constructor privat, se apelează doar din metoda getInstance()
    private ManagerBeneficiari(String userId) {
        beneficiari = new ArrayList<>();
        this.fisier = "beneficiari_" + userId + ".txt"; /// Fiecare utilizator are propriul fișier cu un set izolat de beneficiari
        incarcaDinFisier();
    }

    /// Metodă care încarcă beneficiarii din fișierul asociat utilizatorului
    private void incarcaDinFisier() {
        File f = new File(fisier);

        /// Dacă fișierul nu există, îl creăm
        if (!f.exists()) {
            try {
                f.createNewFile();
            } catch (IOException e) { e.printStackTrace();}
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linie;
            while ((linie = br.readLine()) != null) {
                String[] parts = linie.split("_");
                if (parts.length == 8) {
                    /// Citim linie cu linie și reconstruim obiectele Beneficiar
                    Beneficiar b = new Beneficiar(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7]);
                    beneficiari.add(b);
                }
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    public boolean adaugaBeneficiar(Beneficiar b) {
        beneficiari.add(b);
        salveaza(); /// Date persistente, salvare imediata
        return true;
    }
    public boolean poateAdaugaBeneficiar() {
        return beneficiari.size() < 10;
    }

    /// Salvează toți beneficiarii în fișierul asociat
    public void salveaza() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(fisier))) {
            for (Beneficiar b : beneficiari)
                pw.println(String.join("_",
                        b.getPersoana().getNume(),
                        b.getPersoana().getPrenume(),
                        b.getPersoana().getCNP(),
                        b.getPersoana().getCarteIdentitate().getSerie(),
                        b.getPersoana().getCarteIdentitate().getNumar(),
                        b.getPersoana().getCarteIdentitate().getJudet(),
                        b.getPersoana().getCarteIdentitate().getLocalitate(),
                        b.estePersoanaCuDizabilitati()
                ));
        } catch (IOException e) { e.printStackTrace(); }
    }

    /// Returnează lista de beneficiari a utilizatorului curent
    public ArrayList<Beneficiar> getLista() {
        return beneficiari;
    }

    /// Metodă statică ce returnează o instanță unică pentru fiecare utilizator (Singleton per utilizator)
    public static ManagerBeneficiari getInstance(String userId) {
        if (!instante.containsKey(userId)) {
            instante.put(userId, new ManagerBeneficiari(userId));
        }
        return instante.get(userId);
    }
}
