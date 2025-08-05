/**
 *
 * @author Panait Claudia-Alexandra
 */
import java.io.*;
import java.util.*;

public class Utilizator {
    /// Lista de beneficiari asociați acestui utilizator
    private List<Beneficiar> beneficiari;

    /// Indică dacă utilizatorul a completat toate datele necesare pentru profil
    private boolean profilComplet;

    /// Persoana asociată utilizatorului (email, parolă + date personale)
    private Persoana p;

    /// Constructor minimal necesar pentru ManagerUtilizatori si pentru inregistrarea utilizatorului
    public Utilizator(String email, String parola){
        p = new Persoana(email, parola);
        this.beneficiari = new ArrayList<>();
        this.profilComplet = false;
    }

    ///Constructor complet necesar pentru ManagerUtilizatori si lucurl cu fisierul cu fisiere
    public Utilizator(String nume, String prenume, String cnp, String serie, String numar, String judet, String localitate, String email, String parola) throws Exception {
        p = new Persoana(nume, prenume, cnp, serie, numar, judet, localitate);
        this.beneficiari = new ArrayList<>();
        this.profilComplet = false;

        /// Validează parola și aruncă o excepție dacă nu respectă cerințele de securitate
        try{
        if (!ValidatorParola.esteValida(parola)) 
            throw new Exception("Parola nu respectă cerințele de securitate");
        }catch(IOException e){ e.printStackTrace(); }

        /// Setează emailul și parola pentru persoană
        p.setEmail(email);
        p.setParola(parola);
        
    }
     public boolean autentificare(String email, String parola) {
        return p.getEmail().equals(email) && p.getParola().equals(parola);
    }
    @Override
    public String toString() {
        if (p.getNume() == null || p.getNume().isEmpty())
            /// Dacă datele personale lipsesc, serializează doar emailul și parola
            return String.join("|", p.getEmail(), p.getParola());
        else 
        {   /// Altfel, serializează toate datele personale
            return String.join("|",
                p.getNume(),
                p.getPrenume(),
                p.getCNP(),
                p.getSerie(),
                p.getNumar(),
                p.getJudet(),
                p.getLocalitate(),
                p.getEmail(),
                p.getParola()
            );
        }
    }
}
