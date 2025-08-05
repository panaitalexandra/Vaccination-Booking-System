/**
 *
 * @author Panait Claudia-Alexandra
 */
import java.io.*;             /// Pentru lucrul cu fișiere
import java.util.*;           /// Pentru utilizarea ArrayList
import javax.swing.*;

public class ManagerUtilizatori {
    /// Listă care reține toți utilizatorii aplicației
    private ArrayList<Utilizator> users;

    /// Instanță statică pentru implementarea patternului Singleton
    private static ManagerUtilizatori instanta;

    /// Constructor privat – Singleton: se poate crea o singură instanță a acestei clase
    private ManagerUtilizatori(){
        users = new ArrayList<>();
        File f = new File("conturiUtilizatori.txt");

        /// Începem prin verificarea existenței fișierului
        if(f.exists()){
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {/// Dacă există, încărcăm utilizatorii în listă
                String line;
                String[] arr;
                        
                while ((line = br.readLine()) != null) {
                    arr = line.split("\\|");

                    try {
                        Utilizator user;
                        if (arr.length == 2) /// Corespunzător primului constructor
                            user = new Utilizator(arr[0], arr[1]);
                        else if (arr.length == 9) /// Corespunzător constructorului doi
                                    user = new Utilizator(arr[0], arr[1], arr[2], arr[3], 
                                    arr[4], arr[5], arr[6], arr[7], arr[8]);
                                else 
                                    continue; /// Linie corupta
                            users.add(user);/// Adăugăm utilizatorul în listă
                    }catch(Exception e){ e.printStackTrace(); }
                }
                br.close();
            }catch(IOException e){ e.printStackTrace(); }
        
        }
    }
    public Utilizator inregistreazaUtilizator(String email, String parola){
        if (!ValidatorEmail.esteValid(email)) {
            JOptionPane.showMessageDialog(null, "Email invalid!");
            return null;
        }
        if (!ValidatorParola.esteValida(parola)) {
            JOptionPane.showMessageDialog(null, """
                                                Parola trebuie să conțină cel puțin 8 caractere dintre care:
                                                - o majusculă
                                                - o minusculă
                                                - o cifra
                                                - un caracter special: #, $, * """);
            return null;
        }
        /// Dacă totul este valid, creăm utilizatorul
        var user = new Utilizator(email, parola);
        users.add(user); /// Îl adăugăm în ArrayList ul parametrizat dupa Utilizator
        salveaza(user);  /// Îl salvăm în fișierul "conturiUtilizato.txt" de mai jos
        return user;
    }

    /** Cautăm un utilizator după email și parolă (pentru autentificare)
    Se apeleaza metoda autentificare(email, parola) din clasa Utilizator ce returneaza true daca emailul si parola introduse corespund celor deja existente */

    public Utilizator getUtilizator(String email, String parola){
        for(Utilizator user: users)
            if(user.autentificare(email, parola)) /// Dacă se autentifică cu succes
                return user;
        return null;
    }

    /// Salvează un utilizator în fișierul conturiUtilizatori.txt
    public void salveaza(Utilizator userNou){
        try{
            var pw = new PrintWriter(new FileWriter("conturiUtilizatori.txt", true));
            pw.println(userNou.toString());/// Folosim metoda suprascrisă a utilizatorului
            pw.close();
        }catch(IOException e){ e.printStackTrace(); }
    }

    /// Metodă statică care oferă acces la instanța unică a clasei (Singleton)
    public static ManagerUtilizatori getInstance(){
        if(instanta == null)
            instanta = new ManagerUtilizatori();  /// Instanțiere la prima apelare
        return instanta;
    }
}